# Cupido: despliegue de producción sin Docker

## Requisitos

- Ubuntu/Debian con Java 21, Node.js 22, Maven Wrapper, PostgreSQL y Nginx.
- Un dominio apuntando al servidor.
- Credenciales de PostgreSQL y OAuth de Google.
- Secretos JWT generados aleatoriamente; nunca usar los valores del ejemplo.

## Estructura del servidor

```text
/var/www/cupido/
├── cupido-api/
└── cupido-front/
/etc/cupido/cupido.env
/etc/systemd/system/cupido-api.service
/etc/nginx/sites-available/cupido.love
```

El servicio corre como usuario de sistema `cupido`, no como root.

## Instalación inicial

```bash
sudo useradd --system --home /var/www/cupido --shell /usr/sbin/nologin cupido || true
sudo mkdir -p /var/www/cupido /etc/cupido
sudo git clone https://github.com/bcssystems/cupido.love.git /var/www/cupido
sudo chown -R cupido:cupido /var/www/cupido
sudo cp ops/systemd/cupido-api.service /etc/systemd/system/
sudo cp ops/nginx/cupido.love.conf /etc/nginx/sites-available/cupido.love
sudo ln -s /etc/nginx/sites-available/cupido.love /etc/nginx/sites-enabled/cupido.love
sudo chmod 600 /etc/cupido/cupido.env
openssl rand -base64 48
```

Completa `/etc/cupido/cupido.env` basándote en `.env.production.example`. Nunca
guardes ese archivo dentro del repositorio. `CORS_ORIGINS` y `FRONTEND_URL` deben
usar el origen HTTPS exacto, sin una barra final.

## TLS con Certbot

```bash
sudo nginx -t
sudo systemctl reload nginx
sudo certbot --nginx -d cupido.corazonmio.love
```

Certbot agregará la redirección HTTPS. Verifica que `X-Forwarded-Proto` se
conserve para que OAuth y las cookies seguras funcionen correctamente.

## Primer arranque

```bash
cd /var/www/cupido
cd cupido-api
./mvnw -DskipTests package
cd ../cupido-front
npm ci
npm run build
sudo systemctl daemon-reload
sudo systemctl enable --now cupido-api
sudo nginx -t && sudo systemctl reload nginx
curl https://cupido.corazonmio.love/api/v1/health
```

La respuesta esperada contiene `"status":"UP"`.

## Actualizaciones

Desde `/var/www/cupido`:

```bash
sudo bash /var/www/cupido/ops/deploy-bare-metal.sh
```

El script actualiza el código, compila ambos proyectos, valida Nginx, reinicia
Spring Boot y espera el health check antes de recargar Nginx.

## PostgreSQL y backups

- Mantén PostgreSQL como servicio del sistema o en un proveedor administrado.
- Ejecuta backups cifrados y prueba restauraciones periódicamente.
- Flyway ejecuta las migraciones al iniciar la API.
- Antes de migraciones importantes, crea un backup y prepara rollback.
- No expongas PostgreSQL ni el puerto 8081 a Internet.

## CI

GitHub Actions ejecuta lint, formato y build del frontend, además de las pruebas
Maven del backend contra PostgreSQL de servicio. Los secretos de producción no
se almacenan en el repositorio.

## Checklist de release

- [ ] `/etc/cupido/cupido.env` completo con secretos fuertes y permisos `600`.
- [ ] `CORS_ORIGINS` limitado al dominio real.
- [ ] OAuth de Google configurado con callback HTTPS.
- [ ] Redirect URI exacta: `https://cupido.corazonmio.love/login/oauth2/code/google`.
- [ ] DNS y TLS verificados.
- [ ] Backup inicial de PostgreSQL creado.
- [ ] `/api/v1/health` responde `UP`.
- [ ] Servicio `cupido-api` habilitado en systemd.
- [ ] Login, logout, refresh y CSRF verificados.
- [ ] Flujo de campaña y matching verificado.
- [ ] Logs revisados sin tokens ni respuestas privadas.
- [ ] Plan de rollback documentado.
