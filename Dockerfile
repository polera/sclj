FROM ghcr.io/gohugoio/hugo:v0.157.0 AS build
USER root
WORKDIR /site
COPY site/ ./
RUN hugo --destination public --gc --minify --panicOnWarning

FROM nginx:1.27-alpine
COPY site/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /site/public /usr/share/nginx/html
EXPOSE 80
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 CMD wget -q -O /dev/null http://127.0.0.1/ || exit 1
