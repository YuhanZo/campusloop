# Gateway: nginx with the routing config and the storefront files.
# Until task T5.8 the storefront is a placeholder page.
FROM docker.io/library/nginx:1.30-alpine
# The image renders /etc/nginx/templates/*.template into conf.d at startup; this variable makes it
# export NGINX_LOCAL_RESOLVERS (the container's DNS servers) for the resolver directive.
ENV NGINX_ENTRYPOINT_LOCAL_RESOLVERS=1
COPY nginx.conf /etc/nginx/templates/default.conf.template
COPY placeholder/ /usr/share/nginx/html/
