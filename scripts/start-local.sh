#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
PID_DIR="$ROOT_DIR/.pids"
LOG_DIR="$ROOT_DIR/.logs"

mkdir -p "$PID_DIR" "$LOG_DIR"

require_cmd() {
  if ! command -v "$1" >/dev/null 2>&1; then
    echo "Missing required command: $1" >&2
    exit 1
  fi
}

require_cmd mvn
require_cmd npm

start_process() {
  local name="$1"
  local workdir="$2"
  local command="$3"
  local pid_file="$PID_DIR/$name.pid"
  local log_file="$LOG_DIR/$name.log"

  if [[ -f "$pid_file" ]] && kill -0 "$(cat "$pid_file")" 2>/dev/null; then
    echo "$name is already running with PID $(cat "$pid_file")"
    return
  fi

  echo "Starting $name..."
  (
    cd "$workdir"
    nohup bash -lc "$command" >"$log_file" 2>&1 &
    echo $! >"$pid_file"
  )
  echo "$name started. Log: $log_file"
}

BACKEND_DIR="$ROOT_DIR/backend"
FRONTEND_DIR="$ROOT_DIR/frontend"

COMMON_ARGS='--spring.profiles.active=default --NACOS_DISCOVERY_ENABLED=false'

start_process \
  "user-service" \
  "$BACKEND_DIR" \
  "mvn -pl user-service -am spring-boot:run -Dspring-boot.run.arguments=\"$COMMON_ARGS --SERVER_PORT=8081\""

start_process \
  "product-service" \
  "$BACKEND_DIR" \
  "mvn -pl product-service -am spring-boot:run -Dspring-boot.run.arguments=\"$COMMON_ARGS --SERVER_PORT=8082\""

start_process \
  "order-service" \
  "$BACKEND_DIR" \
  "mvn -pl order-service -am spring-boot:run -Dspring-boot.run.arguments=\"$COMMON_ARGS --SERVER_PORT=8083\""

start_process \
  "payment-service" \
  "$BACKEND_DIR" \
  "mvn -pl payment-service -am spring-boot:run -Dspring-boot.run.arguments=\"$COMMON_ARGS --SERVER_PORT=8084\""

start_process \
  "gateway-service" \
  "$BACKEND_DIR" \
  "mvn -pl gateway-service -am spring-boot:run -Dspring-boot.run.arguments=\"$COMMON_ARGS --SERVER_PORT=8080 --USER_SERVICE_URI=http://127.0.0.1:8081 --PRODUCT_SERVICE_URI=http://127.0.0.1:8082 --ORDER_SERVICE_URI=http://127.0.0.1:8083 --PAYMENT_SERVICE_URI=http://127.0.0.1:8084 --USER_HEALTH_URI=http://127.0.0.1:8081\""

start_process \
  "frontend" \
  "$FRONTEND_DIR" \
  "npm install && npm run dev -- --host 0.0.0.0 --port 5173"

cat <<'EOF'

Local services are starting.

Expected URLs:
- Frontend: http://localhost:5173
- Gateway: http://localhost:8080
- User Service: http://localhost:8081
- Product Service: http://localhost:8082
- Order Service: http://localhost:8083
- Payment Service: http://localhost:8084

Use scripts/stop-local.sh to stop all local processes.
EOF
