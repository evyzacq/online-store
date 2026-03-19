# Wedding Dress Ecommerce

Local MVP for a wedding dress ecommerce platform.

## Architecture Baseline

This repository follows the Java + React architecture defined in
`architecture.md`.

- Frontend: React 18 + TypeScript + Vite
- Backend: Java 17 + Spring Boot 3.2 + Spring Cloud style multi-module project
- Services: gateway, user, product, order, payment

The `wedding-dress-*` Go documents are reference material only.

## Environment Files

The Docker demo now uses environment-based configuration.

1. Copy the template:

```bash
cp .env.example .env
```

2. Adjust ports, Nacos address, or JVM options as needed.

See [`docs/deployment.md`](C:\Users\david\Documents\New project\docs\deployment.md) for the full deployment flow.

## Repository Layout

```text
.
|-- frontend/                  # React storefront demo
|-- backend/                   # Java multi-module backend
|-- architecture.md            # System architecture
|-- backend-design.md          # Backend design reference
|-- frontend-design.md         # Frontend design reference
`-- development-plan.md        # Delivery plan
```

## Current MVP Scope

1. user register, login, profile, and address management
2. product list, detail, category, and recommendation
3. cart, order creation, order list, and order cancel
4. payment creation, callback, status, and refund mock flow
5. a browsable frontend storefront and checkout demo

All business data is currently in-memory so this version can act as a local
baseline before real persistence is added.

## Tests

Keep the tests in each module as the regression floor for future changes.

Frontend:

```bash
cd frontend
npm test
```

Backend:

```bash
mvn -f backend/pom.xml test
```

Single backend module:

```bash
mvn -f backend/pom.xml -pl user-service -am test
```

## Performance Baselines

Performance baselines now live under `perf/`.

- runnable scripts: `perf/k6/*.js`
- threshold documentation: `perf/baselines.md`
- machine-readable baseline file: `perf/baselines.json`

Example:

```bash
docker run --rm --network host -v "$(pwd)/perf:/perf" grafana/k6 run /perf/k6/product.js
```

## Docker Demo For WSL

The repository includes Dockerfiles for:

- `frontend`
- `backend/gateway-service`
- `backend/user-service`
- `backend/product-service`
- `backend/order-service`
- `backend/payment-service`

Run the local demo in WSL with:

```bash
docker compose up --build
```

For the local Docker demo, services use the `docker` profile and communicate via
container DNS names. Nacos is still started for future extension, but the demo
does not depend on successful service registration timing.

Expected local endpoints:

- `http://localhost:8088` frontend demo
- `http://localhost:8080` gateway
- `http://localhost:8081` user service
- `http://localhost:8082` product service
- `http://localhost:8083` order service
- `http://localhost:8084` payment service
- `http://localhost:8848` Nacos

## Manual Local Startup In WSL

If you do not want Docker, use the helper scripts:

```bash
chmod +x scripts/start-local.sh scripts/stop-local.sh
./scripts/start-local.sh
```

Stop all local processes:

```bash
./scripts/stop-local.sh
```

Logs are written to `.logs/` and PIDs are stored in `.pids/`.

## Local Tooling Status

This Codex environment does not currently expose these commands:

- `node`
- `npm`
- `java`
- `mvn`

Because of that, the code, tests, and Docker setup were reviewed statically but
not executed end-to-end from this session.

## Recommended Next Step

Once your local machine has Node.js, npm, JDK 17, Maven, and Docker available,
run:

```bash
mvn -f backend/pom.xml test
cd frontend && npm test
docker compose up --build
```
