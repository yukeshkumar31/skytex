#!/usr/bin/env bash
set -euo pipefail

IMAGE_NAME="${IMAGE_NAME:-skytex-api:latest}"
CONTAINER_NAME="${CONTAINER_NAME:-skytex-api}"
NETWORK_NAME="${NETWORK_NAME:-skytex-net}"

podman machine start 2>/dev/null || true

podman build -t "$IMAGE_NAME" "$(dirname "$0")"

podman network exists "$NETWORK_NAME" 2>/dev/null || podman network create "$NETWORK_NAME"

podman rm -f "$CONTAINER_NAME" 2>/dev/null || true

podman run -d \
  --name "$CONTAINER_NAME" \
  --network "$NETWORK_NAME" \
  -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=local \
  "$IMAGE_NAME"

echo "Skytex API running at http://localhost:8080"
echo "Test: curl -s http://localhost:8080/api/rolls/ROLL-001"
