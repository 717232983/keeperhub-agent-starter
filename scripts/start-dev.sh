#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
MAVEN="/Applications/开发/IntelliJ IDEA.app/Contents/plugins/maven/lib/maven3/bin/mvn"

if [ -f "$ROOT_DIR/.env" ]; then
  set -a
  # shellcheck disable=SC1091
  source "$ROOT_DIR/.env"
  set +a
fi

cd "$ROOT_DIR/frontend"
if [ ! -d node_modules ]; then
  npm install
fi

cd "$ROOT_DIR"
trap 'jobs -pr | xargs -r kill' EXIT

(cd backend && "$MAVEN" spring-boot:run) &
(cd frontend && npm run dev) &

echo "Backend:  http://127.0.0.1:8088"
echo "Frontend: http://127.0.0.1:5178"
wait
