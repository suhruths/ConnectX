#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")/.."
if [ ! -f target/connectx-1.0.0-shaded.jar ]; then
  echo "Build first: mvn package"
  exit 1
fi
exec java -jar target/connectx-1.0.0-shaded.jar "${1:-127.0.0.1}" "${2:-5056}"
