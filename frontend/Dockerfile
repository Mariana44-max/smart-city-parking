# --- Stage 1: build the Angular app ---
FROM node:20-alpine AS build
WORKDIR /workspace

# Install dependencies first (better layer caching)
COPY package.json package-lock.json ./
RUN npm ci

# Build the production bundle
COPY . .
RUN npm run build -- --configuration=production

# --- Stage 2: serve static files with Nginx ---
FROM nginx:1.27-alpine

# Replace default config with our SPA + reverse-proxy config
RUN rm /etc/nginx/conf.d/default.conf
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Angular 21 emits the bundle under dist/<project>/browser
COPY --from=build /workspace/dist/frontend/browser /usr/share/nginx/html

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
