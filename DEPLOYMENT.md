# Cupido: despliegue de producción

## Requisitos

- Docker y Docker Compose.
- Un dominio con TLS terminado delante de `web`.
- Credenciales de PostgreSQL y OAuth de Google.
- Secretos JWT generados aleatoriamente; nunca usar los valores del ejemplo.

## Configuración

```bash
cp .env.production.example .env
openssl rand -base64 48
```

Completa `.env` con valores reales. `CORS_ORIGINS` y `FRONTEND_URL` deben usar el
origen HTTPS exacto, sin una barra final. El archivo `.env` está excluido de Git.

## Arranque

```bash
docker compose -f docker-compose.prod.yml up -d --build
docker compose -f docker-compose.prod.yml ps
curl https://cupido.love/api/v1/health
```

La respuesta esperada del health check contiene `"status":"UP"`. Nginx sirve el
frontend, enruta `/api/` hacia Spring Boot y conserva las rutas OAuth.

## TLS y proxy externo

El contenedor `web` escucha HTTP en el puerto configurado. En producción debe
estar detrás de un proxy TLS (Caddy, Nginx, Traefik o el balanceador del
proveedor). El proxy debe reenviar `Host`, `X-Forwarded-For` y
`X-Forwarded-Proto: https`.

No expongas directamente el contenedor `api` ni PostgreSQL a Internet.

## Base de datos y backups

- Ejecuta backups PostgreSQL cifrados y prueba restauraciones periódicamente.
- Conserva los volúmenes fuera del ciclo de reemplazo de contenedores.
- Flyway ejecuta las migraciones al iniciar la API.
- Antes de migraciones importantes, crea un backup y prepara rollback.

## CI

GitHub Actions ejecuta lint, formato y build del frontend, además de las pruebas
Maven del backend contra PostgreSQL de servicio. Los secretos de producción no
se almacenan en el repositorio.

## Checklist de release

- [ ] `.env` completo con secretos fuertes.
- [ ] `CORS_ORIGINS` limitado al dominio real.
- [ ] OAuth de Google configurado con callback HTTPS.
- [ ] DNS y TLS verificados.
- [ ] Backup inicial de PostgreSQL creado.
- [ ] `/api/v1/health` responde `UP`.
- [ ] Login, logout, refresh y CSRF verificados.
- [ ] Flujo de campaña y matching verificado.
- [ ] Logs revisados sin tokens ni respuestas privadas.
- [ ] Plan de rollback documentado.
