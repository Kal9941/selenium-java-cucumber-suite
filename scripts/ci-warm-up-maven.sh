#!/usr/bin/env bash
# Installs the Maven of the wrapper before the CI job needs it: the pinned URL first, then a mirror.
# The mirror is safe because mvnw checks the same distributionSha256Sum for both.
set -euo pipefail
cd "$(dirname "$0")/.."

MIRROR="${MAVEN_MIRROR:-https://maven-central.storage-download.googleapis.com/maven2}"
DISTS="${MAVEN_USER_HOME:-$HOME/.m2}/wrapper/dists"
url="$(sed -n 's/^distributionUrl=//p' .mvn/wrapper/maven-wrapper.properties | tr -d '[:space:]')"
name="$(basename "$url" -bin.zip)"

# Same hash as mvnw's hash_string: it names the install folder after the download URL.
home_of() {
  local text="$1" hash=0 code i
  for ((i = 0; i < ${#text}; i++)); do
    printf -v code %d "'${text:i:1}"
    hash=$(((hash * 31 + code) % 4294967296))
  done
  printf '%s/%s/%x' "$DISTS" "$name" "$hash"
}

# Verbose, because mvnw runs wget with --quiet and hides the HTTP status of a refused download.
install_maven() {
  local source="$1" try
  for try in 1 2; do
    echo "Maven from $source, try $try"
    MVNW_VERBOSE=true ./mvnw -B -ntp -v && return 0
    sleep 5
  done
  return 1
}

install_maven "the pinned URL" && exit 0

echo "::warning::Maven download refused by $url; using the mirror $MIRROR"
export MVNW_REPOURL="$MIRROR"
install_maven "the mirror"
unset MVNW_REPOURL

# Move it to the folder of the pinned URL: later ./mvnw calls and the CI cache look only there.
mv "$(home_of "$MIRROR/org/apache/maven/${url#*/org/apache/maven/}")" "$(home_of "$url")"
./mvnw -B -ntp -v
