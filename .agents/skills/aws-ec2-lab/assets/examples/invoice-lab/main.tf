terraform {
  required_version = ">= 1.6.0"
  required_providers {
    aws = { source = "hashicorp/aws", version = "~> 6.23" }
  }
}

provider "aws" {
  region = var.aws_region
  default_tags { tags = { Project = var.project_tag, ManagedBy = "terraform" } }
}

locals {
  name           = var.project_tag
  server_key     = one([for k, n in var.nodes : k if n.k3s_role == "server"])
  public_nodes   = { for k, n in var.nodes : k => n if n.subnet == "public" }
  operator_ports = { ssh = 22, http = 80, postgres = 5432 }
}

resource "aws_vpc" "lab" {
  cidr_block           = var.vpc_cidr
  enable_dns_support   = true
  enable_dns_hostnames = true
  tags                 = { Name = local.name }
}

resource "aws_subnet" "public" {
  vpc_id                  = aws_vpc.lab.id
  cidr_block              = var.public_subnet_cidr
  availability_zone       = var.availability_zone
  map_public_ip_on_launch = false
  tags                    = { Name = "${local.name}-public" }
}

resource "aws_subnet" "private" {
  vpc_id                  = aws_vpc.lab.id
  cidr_block              = var.private_subnet_cidr
  availability_zone       = var.availability_zone
  map_public_ip_on_launch = false
  tags                    = { Name = "${local.name}-private" }
}

resource "aws_internet_gateway" "lab" {
  vpc_id = aws_vpc.lab.id
  tags   = { Name = "${local.name}-igw" }
}

resource "aws_route_table" "public" {
  vpc_id = aws_vpc.lab.id
  route {
    cidr_block = "0.0.0.0/0"
    gateway_id = aws_internet_gateway.lab.id
  }
  tags = { Name = "${local.name}-public" }
}

resource "aws_route_table_association" "public" {
  subnet_id      = aws_subnet.public.id
  route_table_id = aws_route_table.public.id
}

resource "aws_eip" "nat" {
  domain     = "vpc"
  depends_on = [aws_internet_gateway.lab]
  tags       = { Name = "${local.name}-nat" }
}

resource "aws_nat_gateway" "lab" {
  allocation_id = aws_eip.nat.id
  subnet_id     = aws_subnet.public.id
  depends_on    = [aws_internet_gateway.lab, aws_route_table_association.public]
  tags          = { Name = "${local.name}-nat" }
}

resource "aws_route_table" "private" {
  vpc_id = aws_vpc.lab.id
  route {
    cidr_block     = "0.0.0.0/0"
    nat_gateway_id = aws_nat_gateway.lab.id
  }
  tags = { Name = "${local.name}-private" }
}

resource "aws_route_table_association" "private" {
  subnet_id      = aws_subnet.private.id
  route_table_id = aws_route_table.private.id
}

resource "aws_key_pair" "lab" {
  key_name_prefix = "${local.name}-"
  public_key      = file(pathexpand(var.ssh_public_key_path))
}

resource "aws_security_group" "cluster" {
  name_prefix = "${local.name}-cluster-"
  description = "K3s internode traffic"
  vpc_id      = aws_vpc.lab.id
  ingress {
    description = "K3s API"
    from_port   = 6443
    to_port     = 6443
    protocol    = "tcp"
    self        = true
  }
  ingress {
    description = "Flannel VXLAN"
    from_port   = 8472
    to_port     = 8472
    protocol    = "udp"
    self        = true
  }
  ingress {
    description = "Kubelet metrics"
    from_port   = 10250
    to_port     = 10250
    protocol    = "tcp"
    self        = true
  }
  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }
  tags = { Name = "${local.name}-cluster" }
}

resource "aws_security_group" "operator" {
  for_each    = local.operator_ports
  name_prefix = "${local.name}-operator-${each.key}-"
  description = "Operator ${each.key} access"
  vpc_id      = aws_vpc.lab.id
  ingress {
    description = "${each.key} from operator"
    from_port   = each.value
    to_port     = each.value
    protocol    = "tcp"
    cidr_blocks = [var.my_ip_cidr]
  }
  tags = { Name = "${local.name}-operator-${each.key}" }
}

resource "aws_security_group" "ssh_from_server" {
  name_prefix = "${local.name}-ssh-from-server-"
  description = "SSH through the K3s server"
  vpc_id      = aws_vpc.lab.id
  ingress {
    description     = "SSH through server"
    from_port       = 22
    to_port         = 22
    protocol        = "tcp"
    security_groups = [aws_security_group.operator["ssh"].id]
  }
  tags = { Name = "${local.name}-ssh-from-server" }
}

resource "aws_instance" "node" {
  for_each                    = var.nodes
  ami                         = var.ami_id
  instance_type               = each.value.instance_type
  subnet_id                   = each.value.subnet == "public" ? aws_subnet.public.id : aws_subnet.private.id
  private_ip                  = each.value.private_ip
  associate_public_ip_address = each.value.subnet == "public"
  key_name                    = aws_key_pair.lab.key_name
  vpc_security_group_ids = concat(
    [aws_security_group.cluster.id],
    [for a in each.value.access : aws_security_group.operator[a].id],
    each.value.subnet == "private" ? [aws_security_group.ssh_from_server.id] : [],
  )
  credit_specification { cpu_credits = "standard" }
  root_block_device {
    volume_type           = "gp3"
    volume_size           = each.value.root_volume_size
    encrypted             = true
    delete_on_termination = true
  }
  metadata_options {
    http_endpoint = "enabled"
    http_tokens   = "required"
  }
  depends_on = [aws_route_table_association.private, aws_nat_gateway.lab]
  tags       = { Name = "${local.name}-${each.key}", Role = each.key }
}
