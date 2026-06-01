FROM node:20-alpine
WORKDIR /app
COPY ./dist ./dist
RUN npm install -g http-server
EXPOSE 5173
CMD ["sh", "-c", "http-server -p ${PORT:-5173} ./dist"]
