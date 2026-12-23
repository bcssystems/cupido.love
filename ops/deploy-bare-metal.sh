#!/usr/bin/env bash
set -Eeuo pipefail

APP_DIR="${APP_DIR:-/var/www/cupido}"
API_DIR="$APP_DIR/cupido-api"
FRONT_DIR="$APP_DIR/cupido-front"
SERVICE="${SERVICE:-cupido-api}"

cd "$APP_DIR"
git pull --ff-only
cd "$API_DIR"
./mvnw -q -DskipTests package
cd "$FRONT_DIR"
npm ci
npm run lint
npm run format:check
npm run build

sudo nginx -t
sudo systemctl restart "$SERVICE"

for attempt in {1..20}; do
  if curl --fail --silent --show-error http://127.0.0.1:8081/api/v1/health >/dev/null; then
    sudo systemctl reload nginx
    echo "Cupido desplegado correctamente."
    exit 0
  fi
  sleep 3
done

echo "La API no respondió después del despliegue." >&2
sudo systemctl --no-pager --full status "$SERVICE" || true
exit 1
