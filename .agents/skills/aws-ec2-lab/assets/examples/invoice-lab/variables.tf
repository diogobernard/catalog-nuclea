variable "aws_region" {
  type    = string
  default = "us-east-2"
}

variable "availability_zone" {
  description = "Zona de disponibilidade na regiao escolhida"
  type        = string
}

variable "project_tag" {
  description = "Valor da tag Project aplicada a todos os recursos"
  type        = string
  default     = "invoice-lab"
}

variable "my_ip_cidr" {
  description = "IPv4 publico do operador, com mascara /32"
  type        = string
  validation {
    condition     = can(cidrhost(var.my_ip_cidr, 0)) && endswith(var.my_ip_cidr, "/32") && !strcontains(var.my_ip_cidr, ":")
    error_message = "Informe um IPv4 no formato X.X.X.X/32."
  }
}

variable "ssh_public_key_path" {
  description = "Caminho para a chave publica SSH"
  type        = string
}

variable "ami_id" {
  description = "AMI Amazon Linux 2023 ARM64 na regiao escolhida"
  type        = string
}

variable "vpc_cidr" {
  type    = string
  default = "10.0.0.0/16"
}

variable "public_subnet_cidr" {
  type    = string
  default = "10.0.1.0/24"
}

variable "private_subnet_cidr" {
  type    = string
  default = "10.0.2.0/24"
}

variable "nodes" {
  description = <<-EOT
    Mapa de EC2 do laboratorio. A chave vira o nome do no e a label funcao no K3s.
    subnet: public ou private. Nos publicos recebem IP publico; nos privados saem pelo NAT.
    access: lista de acessos do operador (ssh, http, postgres) liberados somente para my_ip_cidr.
  EOT
  type = map(object({
    instance_type    = string
    subnet           = string
    private_ip       = string
    root_volume_size = number
    k3s_role         = string
    access           = list(string)
  }))
  validation {
    condition     = alltrue([for n in values(var.nodes) : contains(["public", "private"], n.subnet)])
    error_message = "subnet deve ser public ou private."
  }
  validation {
    condition     = length([for n in values(var.nodes) : n if n.k3s_role == "server"]) == 1
    error_message = "Exatamente um no deve ter k3s_role = server."
  }
  validation {
    condition     = alltrue(flatten([for n in values(var.nodes) : [for a in n.access : contains(["ssh", "http", "postgres"], a)]]))
    error_message = "access aceita apenas ssh, http e postgres."
  }
  validation {
    condition     = alltrue([for n in values(var.nodes) : length(n.access) == 0 || n.subnet == "public"])
    error_message = "Acesso direto do operador exige no na sub-rede publica."
  }
}
