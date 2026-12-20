#!/bin/sh
# Downloads the published Tablestone Android library into app/libs/ (it isn't checked in).
set -e
VERSION="${1:-0.3.0}"
mkdir -p "$(dirname "$0")/../app/libs"
curl -fsSL -o "$(dirname "$0")/../app/libs/tablestone.aar" "https://tablestone.fluxionlabs.org/downloads/$VERSION/tablestone.aar"
echo "tablestone.aar $VERSION -> app/libs/"
