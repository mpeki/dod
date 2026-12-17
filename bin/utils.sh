#!/usr/bin/env bash

utils_help() {
  cat <<'HELP'
Usage: ./dod.sh <command> [options] [subcommand]

  run local     Run MySQL and Keycloak in Docker, and the API and UI locally.
  run docker    Run the entire application in Docker.
  run help      Show startup options.
  down          Remove the Docker stack and keep its volumes.
  down --purge-all
                Also delete the stack's volumes, including the database.
  build help    Show build options.
  test api      Run the backend tests.
  test ui       Build the local images and run the Selenium tests.
  test all      Run both test suites.
HELP
}

utils_selectOp() {
  case "${@:$OPTIND:1}" in
  build)
    ./"${SCRIPTS_DIR}"/build-commands.sh "${@:2}"
    ;;
  gradle)
    ./"${SCRIPTS_DIR}"/gradle.sh "${@:2}"
    ;;
  run)
    ./"${SCRIPTS_DIR}"/run-commands.sh "${@:2}"
    ;;
  down)
    if (( $# > 2 )) || [[ $# == 2 && $2 != --purge-all ]]; then
      printf 'Usage: ./dod.sh down [--purge-all]\n' >&2
      return 2
    fi
    if [[ ${2:-} == --purge-all ]]; then
      docker_compose --profile test down --remove-orphans --volumes --rmi local
    else
      docker_compose --profile test down --remove-orphans
    fi
    ;;
  test)
    ./"${SCRIPTS_DIR}"/test-commands.sh "${@:2}"
    ;;
  update-scripts)
    ./."${SERVICE_NAME}"/update-scripts.sh "${@:2}"
    ;;
  deploy)
    ./."${SERVICE_NAME}"/deploy.sh "${@:2}"
    ;;
  release)
    ./."${SERVICE_NAME}"/release.sh "${@:2}"
    ;;
  lint)
    ./."${SERVICE_NAME}"/lint.sh "${@:2}"
    ;;
  aws)
    ./."${SERVICE_NAME}"/aws.sh "${@:2}"
    ;;
  fix)
    ./."${SERVICE_NAME}"/fix.sh "${@:2}"
    ;;
  *)
    help
    ;;
  esac
}

setLocalGradle() {
  printf "using a local Gradle installation\n\n"
  gradle --version
  AUTO_DETECT_GRADLE=false
  MAIN_CMD=gradle
}

setWrapperGradle() {
  printf "using Gradle Wrapper\n\n"
  ./gradlew --version
  AUTO_DETECT_GRADLE=false
  MAIN_CMD=./gradlew
}

imageName() {

  COMPONENT_GROUP=$(projectProp component.group)
  IMAGE_NAME=
  if [[ -n ${COMPONENT_GROUP} ]]; then
    IMAGE_NAME="${COMPONENT_GROUP}-${SERVICE_NAME}"
  else
    IMAGE_NAME="${SERVICE_NAME}"
  fi
  printf "%s" "${IMAGE_NAME}"
}
export -f imageName

releaseProp() {
  if [[ -f release.properties ]]; then
    grep "^\\s*${1}=" release.properties | cut -d'=' -f2
  else
    printf "\nCould not find release.properties, exiting!\n"
    exit 1
  fi

}
export -f releaseProp

projectProp() {
  if [[ ! -f ./target/project.properties ]]; then
    ./."${SERVICE_NAME}"/build.sh -c "-B pl.project13.maven:git-commit-id-plugin:revision \
                                                properties:write-project-properties" -Q
    PROJECT_VERSION=$(mvn help:evaluate -Dexpression=project.version -q -DforceStdout)
    echo "project.version=${PROJECT_VERSION}" >>./target/project.properties
  fi
  RESULT=$(grep "^\\s*${1}=" target/project.properties | cut -d'=' -f2)
  printf "%s" "${RESULT:-${2:-}}"
}
export -f projectProp

currentBranch() {
  if [[ -z ${BRANCH_NAME:=} ]]; then
    printf "%s" "$(git symbolic-ref --short -q HEAD)"
  else
    printf "%s" ${BRANCH_NAME}
  fi
}
export -f currentBranch

pushd() {
  command pushd "$@" >/dev/null
}
export -f pushd

popd() {
  command popd "$@" >/dev/null
}
export -f popd

docker_compose() {
  if [[ $(type "docker" &> /dev/null && docker compose version) ]]; then
    docker compose -f infra/docker-compose.yml "${@}"
  elif [[ $(type "docker-compose") ]]; then
    echo "Found Docker compose v1 - v2 must be used!"
    exit 1
  else
    echo "You must install Docker Compose v2 to use this script!"
    exit 1
  fi
}
export -f docker_compose
