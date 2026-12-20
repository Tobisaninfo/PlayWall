FROM node:26-alpine AS build
WORKDIR /repo

COPY website/package.json website/package-lock.json website/
RUN cd website && npm ci

COPY doc/ doc/
COPY CHANGELOG.md CHANGELOG_de.md ./
COPY website/ website/

WORKDIR /repo/website
RUN npm run generate

FROM cgr.dev/chainguard/nginx:latest
COPY --from=build /repo/website/.output/public /usr/share/nginx/html
COPY website/nginx.conf /etc/nginx/conf.d/nginx.default.conf
EXPOSE 8080
