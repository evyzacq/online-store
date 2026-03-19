# Deployment Guide

This document describes the baseline deployment approach for the wedding dress
ecommerce demo.

## 1. Deployment Modes

### Local WSL Demo

Use this mode for:

- feature validation
- integration debugging
- baseline performance testing

Stack:

- frontend container with Nginx
- Nacos container
- gateway container
- user, product, order, payment containers

### Later Cloud Deployment

Use the same module split, but move toward:

- managed database and cache
- managed message queue
- container registry
- Kubernetes or another orchestrator
- externalized secrets and config center

The current Docker layout is intentionally a stepping stone toward that model.

## 2. Prerequisites

For local WSL deployment, install:

- Docker Engine with Compose
- JDK 17
- Maven 3.9+
- Node.js 20+ and npm 10+ if you also want to run frontend tests outside Docker

## 3. Environment Configuration

1. Copy the environment template:

```bash
cp .env.example .env
```

2. Adjust ports or JVM settings if needed.

Key variables:

- `FRONTEND_PORT`
- `NACOS_PORT`
- `NACOS_SERVER_ADDR`
- `GATEWAY_PORT`
- `USER_SERVICE_PORT`
- `PRODUCT_SERVICE_PORT`
- `ORDER_SERVICE_PORT`
- `PAYMENT_SERVICE_PORT`
- `SPRING_PROFILES_ACTIVE`

## 4. Local Demo Startup

From the repository root:

```bash
docker compose up --build
```

Expected endpoints:

- frontend: `http://localhost:${FRONTEND_PORT}`
- gateway: `http://localhost:${GATEWAY_PORT}`
- user service: `http://localhost:${USER_SERVICE_PORT}`
- product service: `http://localhost:${PRODUCT_SERVICE_PORT}`
- order service: `http://localhost:${ORDER_SERVICE_PORT}`
- payment service: `http://localhost:${PAYMENT_SERVICE_PORT}`
- Nacos: `http://localhost:${NACOS_PORT}`

## 5. Validation Checklist

After startup:

1. Open the frontend and confirm the home page renders
2. Browse products
3. Open a product detail page
4. Add an item to cart
5. Submit a checkout flow
6. Hit the backend tests:

```bash
mvn -f backend/pom.xml test
```

7. Run frontend tests:

```bash
cd frontend
npm test
```

8. Run performance baselines from `perf/`

## 6. Performance Baseline Execution

Example:

```bash
docker run --rm --network host -v "$(pwd)/perf:/perf" grafana/k6 run /perf/k6/gateway.js
```

Treat any threshold break in `perf/baselines.md` as a regression unless you
explicitly re-baseline the module.

## 7. Suggested Cloud Evolution

When the project matures, move in this order:

1. replace in-memory state with MySQL and Redis
2. introduce external config and secrets
3. publish service images to a registry
4. deploy with Kubernetes manifests or Helm
5. add managed observability and alerting
6. gate deployments with unit, integration, and performance checks
