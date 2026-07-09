#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
MAVEN="/Applications/开发/IntelliJ IDEA.app/Contents/plugins/maven/lib/maven3/bin/mvn"

(cd "$ROOT_DIR/backend" && "$MAVEN" test)
(cd "$ROOT_DIR/frontend" && npm run build)
