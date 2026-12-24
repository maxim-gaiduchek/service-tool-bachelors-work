# Packs the bundle built by CI (job frontend:check -> frontend/dist) - the frontend is built once, not again here.
# Locally: cd frontend && npm ci && npm run build && docker build -t frontend .
FROM nginx:1.30.7-alpine3.24

RUN rm -rf /etc/nginx/conf.d/*

COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY dist /usr/share/nginx/html

EXPOSE 80

# Used by `docker compose up --wait` on deploy (the server's compose has no healthcheck for the frontend).
HEALTHCHECK --interval=15s --timeout=5s --start-period=5s --retries=5 \
    CMD wget -q -O /dev/null http://127.0.0.1/ || exit 1

CMD ["nginx", "-g", "daemon off;"]
