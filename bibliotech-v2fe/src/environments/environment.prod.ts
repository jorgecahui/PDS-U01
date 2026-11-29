// Entorno de producción: misma origen que el frontend.
// Nginx (o Caddy) reenvía /api/* al backend desplegado.
export const environment = {
  production: true,
  apiUrl: '/api'
};
