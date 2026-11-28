
# Build from the "frontend" directory (parent of habitloop-ui and habitloop-web),
# because habitloop-web depends on the sibling habitloop-ui package:
#   cd frontend
#   docker build -f habitloop-web/Dockerfile -t habitloop-web .
# Ignore rules are in habitloop-web/Dockerfile.dockerignore.

# Stage 1: Build the Stencil component library
FROM node:22-alpine AS stencil-build

WORKDIR /app/habitloop-ui

COPY habitloop-ui/package*.json ./

RUN if [ -f package-lock.json ]; then npm ci; else npm install; fi

COPY habitloop-ui/ ./

RUN npm run build

RUN find /app/habitloop-ui/dist -type f | grep 'hl-button' || true
RUN find /app/habitloop-ui/loader -type f


# Stage 2: Build the SvelteKit application
FROM node:22-alpine AS frontend-build

WORKDIR /app

# Copy the already-built Stencil package.
COPY --from=stencil-build /app/habitloop-ui ./habitloop-ui

# Confirm that the Stencil loader was generated.
RUN ls -la /app/habitloop-ui/loader && test -f /app/habitloop-ui/loader/index.js

# Copy the SvelteKit project.
COPY habitloop-web/package*.json ./habitloop-web/

WORKDIR /app/habitloop-web

# Install the local habitloop-ui dependency.
RUN if [ -f package-lock.json ]; then npm ci; else npm install; fi

# Verify that the loader exists inside node_modules.
RUN npm ls habitloop-ui \
    && ls -la node_modules/habitloop-ui/loader \
    && test -f node_modules/habitloop-ui/loader/index.js

COPY habitloop-web/ ./

# Build the SvelteKit application using adapter-node.
RUN npm run build


# Stage 3: Run the application
FROM node:22-alpine AS runtime

WORKDIR /app

ENV NODE_ENV=production
ENV HOST=0.0.0.0
ENV PORT=3000

# Run as a non-root user.
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

COPY --from=frontend-build --chown=appuser:appgroup \
    /app/habitloop-web/build ./build

USER appuser

EXPOSE 3000

CMD ["node", "build"]
