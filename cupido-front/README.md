# Cupido Frontend

Frontend de Cupido construido con React, TypeScript, Vite y Tailwind CSS.

## Desarrollo

```bash
npm install
npm run dev
```

La aplicación estará disponible en `http://localhost:5173`. Las peticiones a
`/api` se redirigen al backend configurado en `VITE_DEV_API_TARGET`.

## Verificación

```bash
npm run lint
npm run format:check
npm run build
```

En producción se recomienda mantener `VITE_API_BASE_URL=/api/v1` para servir
frontend y backend bajo el mismo dominio.
