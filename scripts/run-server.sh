#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")/.."
if [ ! -f target/connectx-1.0.0-shaded.jar ]; then
  echo "Build first: mvn package"
  exit 1
fi
exec java -jar target/connectx-1.0.0-shaded.jar server "${1:-5056}" "${2:-127.0.0.1}"
