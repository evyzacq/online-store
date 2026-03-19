# Performance Baselines

These are the baseline targets for the current local WSL Docker demo.

## Frontend

- target: `GET /`
- workload: 10 VUs for 30s
- error rate: `< 1%`
- p95 latency: `< 800ms`
- p99 latency: `< 1200ms`

## Gateway

- target: `GET /api/v1/products`
- workload: 20 VUs for 30s
- error rate: `< 1%`
- p95 latency: `< 250ms`
- p99 latency: `< 500ms`

## User Service

- target: register + login mix
- workload: 10 VUs for 30s
- error rate: `< 1%`
- p95 latency: `< 300ms`
- p99 latency: `< 500ms`

## Product Service

- target: list + detail + recommend mix
- workload: 20 VUs for 30s
- error rate: `< 1%`
- p95 latency: `< 250ms`
- p99 latency: `< 450ms`

## Order Service

- target: cart + create order + list order mix
- workload: 10 VUs for 30s
- error rate: `< 1%`
- p95 latency: `< 350ms`
- p99 latency: `< 650ms`

## Payment Service

- target: create + query + callback + refund mix
- workload: 10 VUs for 30s
- error rate: `< 1%`
- p95 latency: `< 300ms`
- p99 latency: `< 550ms`

## Notes

- These baselines are intentionally conservative and aligned with the current in-memory implementation.
- Any later change that breaks a module threshold should be treated as a regression until re-baselined explicitly.
