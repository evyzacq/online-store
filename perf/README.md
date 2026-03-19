# Performance Tests

This directory stores the baseline performance tests for the local demo.

## Tooling

The baseline uses `k6` because it is easy to run locally and inside Docker.

If `k6` is installed locally:

```bash
k6 run perf/k6/frontend.js
k6 run perf/k6/gateway.js
k6 run perf/k6/user.js
k6 run perf/k6/product.js
k6 run perf/k6/order.js
k6 run perf/k6/payment.js
```

If you prefer Docker in WSL:

```bash
docker run --rm --network host -v "$(pwd)/perf:/perf" grafana/k6 run /perf/k6/frontend.js
docker run --rm --network host -v "$(pwd)/perf:/perf" grafana/k6 run /perf/k6/gateway.js
docker run --rm --network host -v "$(pwd)/perf:/perf" grafana/k6 run /perf/k6/user.js
docker run --rm --network host -v "$(pwd)/perf:/perf" grafana/k6 run /perf/k6/product.js
docker run --rm --network host -v "$(pwd)/perf:/perf" grafana/k6 run /perf/k6/order.js
docker run --rm --network host -v "$(pwd)/perf:/perf" grafana/k6 run /perf/k6/payment.js
```

## Preconditions

Before running performance tests:

1. Start the local stack with `docker compose up --build`
2. Wait until frontend, gateway, and all services are healthy enough to answer requests
3. Run the desired `k6` script

## Baseline Philosophy

These thresholds are for the current in-memory demo version, not for a future
production-grade release. They are intended to:

- catch obvious regressions
- make each module performance expectation explicit
- serve as the first stable baseline for future optimization

See [`baselines.md`](C:\Users\david\Documents\New project\perf\baselines.md) for the target values.
