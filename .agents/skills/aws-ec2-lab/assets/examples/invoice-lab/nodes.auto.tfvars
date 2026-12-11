# Mapa de EC2 do laboratório invoice (decidido em 25/11/2026).
# Conta no plano Free: só t4g/t9g micro e small; Connect ganhou nó próprio.
# Os bancos ficam na sub-rede pública com IP público; SSH e 5432 só do IP do operador.
nodes = {
  server = {
    instance_type    = "t4g.small"
    subnet           = "public"
    private_ip       = "10.0.1.10"
    root_volume_size = 16
    k3s_role         = "server"
    access           = ["ssh", "http"]
  }
  postgres-primary = {
    instance_type    = "t4g.small"
    subnet           = "public"
    private_ip       = "10.0.1.14"
    root_volume_size = 20
    k3s_role         = "agent"
    access           = ["ssh", "postgres"]
  }
  postgres-replica = {
    instance_type    = "t4g.small"
    subnet           = "public"
    private_ip       = "10.0.1.15"
    root_volume_size = 20
    k3s_role         = "agent"
    access           = ["ssh", "postgres"]
  }
  api-write = {
    instance_type    = "t4g.small"
    subnet           = "private"
    private_ip       = "10.0.2.11"
    root_volume_size = 12
    k3s_role         = "agent"
    access           = []
  }
  worker = {
    instance_type    = "t4g.small"
    subnet           = "private"
    private_ip       = "10.0.2.12"
    root_volume_size = 16
    k3s_role         = "agent"
    access           = []
  }
  api-read = {
    instance_type    = "t4g.small"
    subnet           = "private"
    private_ip       = "10.0.2.13"
    root_volume_size = 12
    k3s_role         = "agent"
    access           = []
  }
  kafka = {
    instance_type    = "t4g.small"
    subnet           = "private"
    private_ip       = "10.0.2.16"
    root_volume_size = 20
    k3s_role         = "agent"
    access           = []
  }
  connect = {
    instance_type    = "t4g.small"
    subnet           = "private"
    private_ip       = "10.0.2.17"
    root_volume_size = 12
    k3s_role         = "agent"
    access           = []
  }
}
