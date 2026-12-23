#!/usr/bin/env bash
set -euo pipefail

log=$(mktemp)
trap 'rm -f "$log"' EXIT

for attempt in 1 2 3; do
  echo "Resolving Gradle plugins (attempt $attempt of 3)"
  if ./gradlew --no-daemon --console=plain help --info >"$log" 2>&1; then
    cat "$log"
    exit 0
  else
    status=$?
  fi
  cat "$log"

  # Match the failure report only. Informational download messages can also
  # appear ahead of an unrelated build-script error.
  if (( attempt == 3 )) || ! awk '
    /^\* What went wrong:/ { report = 1; next }
    /^\* Try:/ { report = 0 }
    report && /could not resolve plugin artifact|Could not resolve all (files|artifacts|dependencies)|Could not (GET|HEAD|download|resolve) / { resolution = 1 }
    END { exit !resolution }
  ' "$log"; then
    exit "$status"
  fi
  delay=$((attempt * 10))
  echo "Gradle dependency resolution failed. Retrying in $delay seconds."
  sleep "$delay"
done
