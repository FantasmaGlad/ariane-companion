#!/usr/bin/env bash
set -euo pipefail

readonly JAR=621008afc4f5d59357fcf06ffa644dd5aade5e091bdc363742710445f73cdaf8
readonly SETTINGS=e76e8ccb3b50e48b81b6f1df09909d95dda3ce69c9e9166df2fcf4f237dd4cb5
folder=${1:-$(dirname "$(realpath "$0")")/../gradle/wrapper}

check() {
  if ! printf '%s  %s\n' "$2" "$folder/$1" | sha256sum --check --status -; then
    echo "ERROR $1 is not the reviewed file" >&2
    exit 1
  fi
}

check gradle-wrapper.jar "$JAR"
check gradle-wrapper.properties "$SETTINGS"
echo "OK $folder"
