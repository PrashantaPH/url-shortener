# ---- Build stage ----
# Build the static assets with Node.
FROM node:20-alpine AS build
WORKDIR /app

# Install dependencies first (cached unless package files change).
COPY package*.json ./
RUN npm ci

# Copy sources and produce the production build in /app/dist.
COPY . .
RUN npm run build

# ---- Runtime stage ----
# Serve the static build with nginx.
FROM nginx:1.27-alpine AS runtime

# Custom config: serves the SPA and proxies /api to the backend.
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
