#!/usr/bin/env bash
set -euo pipefail

scripts=$(dirname "$(realpath "$0")")
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT

refused() {
  local name=$1 file=$2 expression=$3 output
  rm -rf "$work/wrapper"
  cp -r "$scripts/../gradle/wrapper" "$work/wrapper"
  sed -i "$expression" "$work/wrapper/$file"
  if output=$("$scripts/check-wrapper.sh" "$work/wrapper" 2>&1) || [ "$output" != "ERROR $file is not the reviewed file" ]; then
    echo "ERROR $name: $output"
    exit 1
  fi
  echo "OK $name"
}

"$scripts/check-wrapper.sh"
refused "a changed program" gradle-wrapper.jar '1s/^/x/'
refused "another digest" gradle-wrapper.properties 's/^distributionSha256Sum=.*/distributionSha256Sum=0/'
refused "a second address after the first" gradle-wrapper.properties 's|^distributionUrl=.*|&\ndistributionUrl=https\\://example.org/x.zip|'
