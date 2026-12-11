output "server_name" { value = local.server_key }
output "server_public_ip" { value = aws_instance.node[local.server_key].public_ip }
output "server_private_ip" { value = aws_instance.node[local.server_key].private_ip }
output "public_ips" { value = { for k, n in aws_instance.node : k => n.public_ip if var.nodes[k].subnet == "public" } }
output "private_ips" { value = { for k, n in aws_instance.node : k => n.private_ip } }
output "instance_ids" { value = { for k, n in aws_instance.node : k => n.id } }
output "nat_public_ip" { value = aws_eip.nat.public_ip }
