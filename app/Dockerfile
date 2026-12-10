# syntax=docker/dockerfile:1

# --- Build-Stage: Angular-App für Produktion bauen ------------------------------
FROM node:24-alpine AS build
WORKDIR /workspace

# Zuerst nur die Paketdateien kopieren, damit "npm ci" gecacht wird
COPY package.json package-lock.json ./
RUN --mount=type=cache,target=/root/.npm \
    npm ci --no-audit --no-fund

COPY . .
# Tests laufen bereits in der CI und werden hier übersprungen
RUN npx ng build --configuration production

# --- Runtime-Stage: statische Dateien mit nginx (ohne root) ausliefern ----------
FROM nginxinc/nginx-unprivileged:stable-alpine

# Adresse der API, an die /api/** weitergeleitet wird (z. B. Service-Name in Docker Compose)
ENV API_URL=http://api:8080
# DNS-Resolver aus /etc/resolv.conf übernehmen -> nginx startet auch, wenn die API (noch) nicht erreichbar ist
ENV NGINX_ENTRYPOINT_LOCAL_RESOLVERS=1

# Das nginx-Image ersetzt beim Start ${API_URL} usw. im Template (envsubst)
COPY nginx/default.conf.template /etc/nginx/templates/default.conf.template
COPY --from=build /workspace/dist/first-app/browser/ /usr/share/nginx/html/

EXPOSE 8080
