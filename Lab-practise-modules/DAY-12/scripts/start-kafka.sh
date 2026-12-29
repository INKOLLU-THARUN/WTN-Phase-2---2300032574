#!/usr/bin/env sh
set -e
cd "$(dirname "$0")/.."
docker compose up -d kafka kafka-init kafka-ui
