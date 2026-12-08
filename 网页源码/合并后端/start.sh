#!/usr/bin/env bash
cd "$(dirname "$0")"
export ADMIN_PASSWORD=${ADMIN_PASSWORD:-12345678}
export PORT=${PORT:-8080}
node server.js
