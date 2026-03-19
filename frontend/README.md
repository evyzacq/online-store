# Frontend

React + TypeScript + Vite storefront for the wedding dress MVP.

## Test

```bash
npm test
```

The baseline tests live in `src/tests/` and currently cover:

- product filtering and recommendation logic
- cart store merge behavior and summary calculation
- auth mock flows for login, register, and token refresh
- shell layout rendering through the router

## Docker

```bash
docker build -t wedding-dress-frontend .
docker run --rm -p 8088:80 wedding-dress-frontend
```

The container uses `nginx` with SPA fallback, which is suitable for a local WSL demo.
