export const environment = {
  production: true,
  // In production the SPA is served by Nginx, which reverse-proxies
  // /api/* to the Spring Boot backend container. Using a relative URL
  // means the same image works on any host (localhost, EC2, etc.) and
  // avoids CORS entirely.
  apiUrl: '/api',
};
