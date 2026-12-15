# Gateway: nginx serving the built storefront and routing /api/* to the services.
# Built from the repository root (compose sets context: .), because it needs frontend/ and gateway/.

# Stage 1: build the React storefront.
FROM docker.io/library/node:22-alpine AS storefront
WORKDIR /app
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY frontend/ ./
RUN npm run build

# Stage 2: nginx with the routing config and the static files.
FROM docker.io/library/nginx:1.30-alpine
# The image renders /etc/nginx/templates/*.template into conf.d at startup; this variable makes it
# export NGINX_LOCAL_RESOLVERS (the container's DNS servers) for the resolver directive.
ENV NGINX_ENTRYPOINT_LOCAL_RESOLVERS=1
COPY gateway/nginx.conf /etc/nginx/templates/default.conf.template
COPY --from=storefront /app/dist/ /usr/share/nginx/html/
