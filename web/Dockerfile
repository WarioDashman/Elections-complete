# ── Stage 1: Build ───────────────────────────────────────────────────────────
FROM node:20-alpine AS build
WORKDIR /app

# Install dependencies first (cache layer)
COPY package*.json ./
RUN npm ci

# Receive VITE_API_URL as a build arg so Vite can embed it in the bundle.
# On Render: set VITE_API_URL as an Environment Variable — Render passes it
# automatically as a Docker build arg for web services.
ARG VITE_API_URL
ENV VITE_API_URL=${VITE_API_URL}

# Copy source and build for production
COPY . .
RUN npm run build-production

# ── Stage 2: Serve ───────────────────────────────────────────────────────────
FROM node:20-alpine
WORKDIR /app
COPY --from=build /app/dist ./dist
RUN npm install -g http-server
EXPOSE 8080
CMD ["sh", "-c", "http-server -p ${PORT:-8080} ./dist"]
