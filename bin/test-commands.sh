#!/usr/bin/env bash
set -euo pipefail

test_help() {
  cat <<'HELP'
Usage: ./dod.sh test <api|ui|all>

  api   Run the backend tests.
  ui    Build the API, UI and Keycloak images and run Selenium in Docker.
  all   Run the backend and Selenium suites, even if the first fails.
HELP
}

run_api_tests() {
  ./gradlew :backend:test
}

run_ui_tests() {
  ./gradlew :backend:jibDockerBuild :security:keycloak:theme:makeJar || return
  docker compose -f infra/docker-compose.yml build ui security || return
  ./gradlew -DseleniumRunMode=hub :selenium-tests:test --rerun
}

if (( $# != 1 )); then
  test_help >&2
  exit 2
fi

case "$1" in
  api)
    run_api_tests
    ;;
  ui)
    run_ui_tests
    ;;
  all)
    api_status=0
    ui_status=0
    run_api_tests || api_status=$?
    run_ui_tests || ui_status=$?
    if (( api_status != 0 )); then
      exit "$api_status"
    fi
    exit "$ui_status"
    ;;
  help|-h|--help)
    test_help
    ;;
  *)
    test_help >&2
    exit 2
    ;;
esac
