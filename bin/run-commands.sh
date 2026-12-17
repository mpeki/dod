#!/usr/bin/env bash
set -euo pipefail

source ./bin/utils.sh

run_help() {
  cat <<'HELP'
Usage: ./dod.sh run [-w|-l] local
       ./dod.sh run docker [docker compose up options]

  local    Run MySQL and Keycloak in Docker, then start Spring Boot
           and React in GNOME Terminal tabs. Open http://ui:3000.
  docker   Run the whole application in Docker. Open http://ui.
           Use docker -d to run in the background.

  -w       Use the Gradle wrapper (default).
  -l       Use the locally installed Gradle.

The old names dev and test still work as aliases for local and docker.
Neither mode runs the test suite.
HELP
}

open_run_tab() {
  local title=$1 directory=$2
  shift 2
  gnome-terminal --tab --title="$title" --working-directory="$directory" -- \
    /bin/bash -c '
      trap ":" INT
      "$@" || printf "\n%s exited with status %d.\n" "$0" "$?" >&2
      exec /bin/bash -i
    ' "$title" "$@"
}

run_local() {
  local gradle_cmd=$1 log_title="DB & Security Logs"
  local tool
  for tool in docker gnome-terminal curl npm "$gradle_cmd"; do
    if ! command -v "$tool" >/dev/null; then
      echo "Missing command for local mode: $tool" >&2
      return 1
    fi
  done

  echo "Waiting for MySQL and Keycloak..."
  docker_compose up -d --wait --wait-timeout 300 db security

  if ! curl -fsS --max-time 5 http://localhost:8090/dodgame/api/health >/dev/null 2>&1; then
    echo "Launching Spring Boot with the dev profile..."
    open_run_tab "API" "$PWD" "$gradle_cmd" :backend:bootRun -x test --args=--spring.profiles.active=dev
  fi
  if ! curl -fsS --max-time 5 http://localhost:3000/ >/dev/null 2>&1; then
    echo "Launching React at http://ui:3000..."
    open_run_tab "UI" "$PWD/frontend" npm start
  fi
  if ! command -v xdotool >/dev/null || ! xdotool search --name "$log_title" >/dev/null 2>&1; then
    open_run_tab "$log_title" "$PWD" docker compose -f infra/docker-compose.yml logs -f db security
  fi
}

gradle_cmd=./gradlew
while getopts "lw" option; do
  case "$option" in
    l) gradle_cmd=gradle ;;
    w) gradle_cmd=./gradlew ;;
    *) run_help >&2; exit 2 ;;
  esac
done
shift "$((OPTIND - 1))"

case "${1:-help}" in
  local|dev)
    if (( $# != 1 )); then run_help >&2; exit 2; fi
    run_local "$gradle_cmd"
    ;;
  docker|test)
    shift
    docker_compose up "$@"
    ;;
  help) run_help ;;
  *) run_help >&2; exit 2 ;;
esac
