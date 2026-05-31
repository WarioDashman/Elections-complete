FROM node:alpine
COPY ./dist ./dist
ENTRYPOINT npx http-server -p ${PORT} ./dist