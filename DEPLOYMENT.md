# Despliegue en AWS EC2 (Free Tier)

Guía paso a paso para desplegar el stack `db + backend + frontend` en una
instancia EC2 `t2.micro` o `t3.micro` (free tier elegible).

> **Tiempo estimado**: 30–45 minutos la primera vez.

---

## 1. Crear la instancia EC2

1. Entra a la [consola EC2](https://console.aws.amazon.com/ec2/) y elige una
   región cercana (ej. `us-east-1` Virginia o `sa-east-1` São Paulo).
2. Click **Launch instance**.
3. Configuración:

   | Campo | Valor |
   | ----- | ----- |
   | Name | `smartcity-prod` |
   | AMI  | **Ubuntu Server 24.04 LTS** (free tier eligible) |
   | Architecture | 64-bit (x86) |
   | Instance type | **t2.micro** o **t3.micro** (free tier) |
   | Key pair | Crea uno nuevo (`smartcity-key.pem`) y guárdalo |
   | Storage | 16 GB gp3 (suficiente para imágenes Docker) |

4. **Security Group** — crea uno nuevo `smartcity-sg` con estas reglas de entrada:

   | Tipo  | Protocolo | Puerto | Origen        | Para qué |
   | ----- | --------- | ------ | ------------- | -------- |
   | SSH   | TCP       | 22     | Mi IP         | Conectarte tú |
   | HTTP  | TCP       | 80     | 0.0.0.0/0     | El frontend Nginx |
   | (opcional) Custom TCP | TCP | 8080 | Mi IP | Backend directo (debug) |

   > ⚠️ **NO** abras el 5432 (Postgres) al mundo. Queda solo dentro de la red de Docker.

5. Click **Launch instance**. Espera a que el estado sea `Running`.
6. Copia la **Public IPv4 address** (ej. `54.123.45.67`) — la usarás todo el rato.

---

## 2. Conectar por SSH

Desde tu máquina local (PowerShell o WSL):

```bash
# Restringe permisos del .pem (solo Linux/macOS/WSL)
chmod 400 smartcity-key.pem

# Conecta
ssh -i smartcity-key.pem ubuntu@<TU_IP_PUBLICA>
```

En PowerShell de Windows:

```powershell
ssh -i .\smartcity-key.pem ubuntu@<TU_IP_PUBLICA>
```

> Si te pide aceptar el fingerprint, pon `yes`.

---

## 3. Preparar el servidor

Copia y pega todo este bloque en la sesión SSH (es idempotente):

```bash
# Actualizar sistema
sudo apt-get update && sudo apt-get upgrade -y

# Crear 2 GB de swap (la t2.micro solo tiene 1 GB de RAM y npm ci + Maven
# build pueden agotarla durante el primer 'docker compose up --build').
sudo fallocate -l 2G /swapfile
sudo chmod 600 /swapfile
sudo mkswap /swapfile
sudo swapon /swapfile
echo '/swapfile none swap sw 0 0' | sudo tee -a /etc/fstab
free -h    # debe mostrar 2.0G de swap

# Instalar Docker Engine + Compose plugin (oficial, no snap)
sudo apt-get install -y ca-certificates curl gnupg git
sudo install -m 0755 -d /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg | \
  sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg
sudo chmod a+r /etc/apt/keyrings/docker.gpg

echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] \
  https://download.docker.com/linux/ubuntu $(. /etc/os-release && echo $VERSION_CODENAME) stable" | \
  sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

sudo apt-get update
sudo apt-get install -y docker-ce docker-ce-cli containerd.io \
                        docker-buildx-plugin docker-compose-plugin

# Permitir al usuario actual usar Docker sin sudo
sudo usermod -aG docker $USER

# IMPORTANTE: cierra y vuelve a abrir el SSH para que el grupo docker
# tome efecto. O ejecuta `newgrp docker` para no reconectar.
```

Verifica:

```bash
exit                                # cierra el SSH
ssh -i smartcity-key.pem ubuntu@<TU_IP_PUBLICA>   # reconecta
docker --version
docker compose version
```

---

## 4. Clonar el repo y configurar `.env`

```bash
git clone https://github.com/Mariana44-max/smart-city-parking.git
cd smart-city-parking

# Generar un JWT_SECRET fuerte (64 chars hex)
JWT_SECRET=$(openssl rand -hex 32)
echo "Generado JWT_SECRET=$JWT_SECRET (cópialo si quieres guardarlo)"

# Generar un ADMIN_PASSWORD fuerte
ADMIN_PASSWORD=$(openssl rand -base64 18)
echo "Generado ADMIN_PASSWORD=$ADMIN_PASSWORD"

# Crear .env de producción (los valores anteriores ya están en variables del shell)
cat > .env <<EOF
POSTGRES_DB=smartcity
POSTGRES_USER=smartcity
POSTGRES_PASSWORD=$(openssl rand -base64 18)
JWT_SECRET=$JWT_SECRET
JWT_EXPIRATION_MS=86400000
ADMIN_EMAIL=admin@smartcity.com
ADMIN_PASSWORD=$ADMIN_PASSWORD
ADMIN_NAME=Administrator
FRONTEND_PORT=80
EOF

# Verifica (sin imprimir el archivo en la pantalla del jefe)
ls -la .env
```

> **Anota `ADMIN_PASSWORD` en un lugar seguro** — lo necesitarás para
> loguearte en la app como admin.

---

## 5. Levantar el stack

```bash
docker compose up -d --build
```

> La primera vez tarda **5–10 minutos** porque baja imágenes (Node, Maven,
> Postgres, Nginx) y compila Maven + Angular. En la t2.micro la swap evita
> que el OOM killer mate el proceso.

Verifica que los 3 servicios queden `Up`:

```bash
docker compose ps
docker compose logs --tail=30 backend     # debe terminar con "Started ParkingApplication"
```

---

## 6. Probar el despliegue

Desde tu máquina (no del servidor):

```bash
# Frontend
curl -I http://<TU_IP_PUBLICA>

# Login admin (usa el ADMIN_PASSWORD que generaste)
curl -X POST http://<TU_IP_PUBLICA>/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"admin@smartcity.com","password":"<TU_ADMIN_PASSWORD>"}'
```

Y abre **http://\<TU_IP_PUBLICA\>** en el browser. Deberías ver la SPA de Angular.

---

## 7. Operaciones del día a día

```bash
# Ver logs en tiempo real
docker compose logs -f backend
docker compose logs -f frontend

# Reiniciar un servicio
docker compose restart backend

# Apagar todo
docker compose down

# Apagar y borrar BD (¡cuidado, borra usuarios y reservas!)
docker compose down -v

# Actualizar a la última versión del repo
git pull origin main
docker compose up -d --build

# Si ajustas .env, reinicia para que lo tome
docker compose up -d --force-recreate backend
```

---

## 8. Hardening recomendado (opcional pero importante)

### a) HTTPS gratis con Caddy (alternativa simple a Let's Encrypt + Nginx)

Si tienes un dominio (ej. `smartcity.tudominio.com` apuntando a la IP de EC2),
puedes reemplazar el `frontend` por **Caddy** que obtiene cert TLS automático:

1. Cambia el puerto `80:80` a `80:80` y agrega `443:443` en `docker-compose.yml`
   y en el Security Group abre el 443.
2. Usa una imagen `caddy:alpine` con un `Caddyfile` que sirva los estáticos
   y haga reverse proxy a `backend:8080`.

(Si quieres que lo dejemos listo, abre un issue y lo implementamos.)

### b) Cambiar email del admin

Editar `.env` (cambiar `ADMIN_EMAIL`) y `docker compose up -d --force-recreate backend`.
El seeder no borra el viejo, solo crea/promueve el nuevo. Borra el viejo manualmente:

```bash
docker compose exec db psql -U smartcity -d smartcity \
  -c "DELETE FROM users WHERE email='admin@smartcity.com';"
```

### c) Backups de Postgres

```bash
# Backup
docker compose exec db pg_dump -U smartcity smartcity > backup_$(date +%F).sql

# Restore
cat backup_2026-05-05.sql | docker compose exec -T db psql -U smartcity -d smartcity
```

---

## 9. Troubleshooting

| Síntoma | Causa típica | Fix |
| ------- | ------------ | --- |
| `docker compose up --build` muere con `Killed` durante `npm ci` | OOM | Verifica que la swap está activa: `swapon --show`. Reintenta. |
| Backend reinicia en loop con `password authentication failed for user "smartcity"` | El volumen Postgres se inicializó con otra password antes | `docker compose down -v && docker compose up -d` (borra data) |
| `502 Bad Gateway` al pegarle a `/api/...` | El backend no terminó de arrancar | Espera 30s, mira `docker compose logs backend` |
| El browser no carga `http://<IP>` | Security Group bloquea el 80 | Verifica reglas de entrada en la consola AWS |
| `bind: address already in use` :80 | Algo más usa el puerto | `sudo lsof -i :80` y mata el proceso, o cambia `FRONTEND_PORT` |

---

## 10. Costos

Con **free tier** y `t2.micro`:
- **750 horas/mes gratis durante 12 meses** (suficiente para tener la instancia 24/7)
- **30 GB EBS gratis** (usamos ~16 GB)
- **15 GB de transferencia saliente gratis/mes**

Después del primer año o si usas más recursos, una `t3.micro` cuesta
~**\$7 USD/mes**. Para evitar sorpresas, configura una **alerta de billing**
en AWS (`Billing → Budgets → Create budget` con umbral de \$1).
