# DoD
Electrifying the Swedish Roleplaying game: Drager &amp; Dæmoner

## Badges!?
We don't need no stinking badges: https://www.youtube.com/watch?v=VqomZQMZQCQ but here you go:

[![Main CI](https://github.com/mpeki/dod/actions/workflows/build.yml/badge.svg)](https://github.com/mpeki/dod/actions/workflows/build.yml)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=mpeki_dod&metric=coverage)](https://sonarcloud.io/project/overview?id=mpeki_dod)
[![Known Vulnerabilities](https://snyk.io/test/github/mpeki/dod/badge.svg)](https://snyk.io/test/github/mpeki/dod/badge.svg)
[![semantic-release](https://img.shields.io/badge/%20%20%F0%9F%93%A6%F0%9F%9A%80-semantic--release-e10079.svg)](https://github.com/semantic-release/semantic-release)


# GitHub
[Issue Tracking](https://github.com/users/mpeki/projects/3) and [Wiki](https://github.com/mpeki/dod/wiki).

# Build & Test
Gradle is building, verifying and publishing the project.

Building the project from the commandline: 

`gradle build` - this will also run tests.

`gradle clean :backend:test` - To run e.g. backend tests alone.

`gradlew :b:test -DincludeTests="integration` - Include integration tests.

`gradle test jacocoTestCoverageVerification --info` Running test coverage locally, and view the report [here](./backend/build/reports/jacoco/test/html/index.html). 

## IntelliJ
When running tests via IntelliJ remember that the `test` profile should be active, this is achieved by setting the 
environment variable: `SPRING_PROFILES_ACTIVE=test`  

## Docker & Docker Compose
[Jib](https://github.com/GoogleContainerTools/jib) and the 
[Jib gradle plugin](https://github.com/GoogleContainerTools/jib/tree/master/jib-gradle-plugin) is used to containerize 
the project app.

### Running the app
Run these commands from the repository root with Docker Compose v2 installed.
For browser access, make sure `ui`, `api` and `security` resolve to your machine
(for example, add `127.0.0.1 ui api security` to `/etc/hosts`).

| Command | Where the services run | Open |
| --- | --- | --- |
| `./dod.sh run docker` | All four services run in Docker | http://ui |
| `./dod.sh run local` | MySQL and Keycloak run in Docker. Spring Boot and React run on the host | http://ui:3000 |

**Docker mode** uses existing images. To build from this checkout, run
`./gradlew :backend:jibDockerBuild :security:keycloak:theme:makeJar` followed by
`./dod.sh run docker --build`. Add `-d` after `docker` to run in the background.

**Local mode** requires Java 25, Node.js, npm, curl and GNOME Terminal.
Run `npm ci` in `frontend/` before the first launch. The script waits for both
containers to be healthy before launching the API with the Spring `dev` profile
and the React dev server. The API, UI and database/Keycloak logs open in
separate tabs in the same GNOME Terminal window. When a command exits, its
tab stays open at a shell prompt. Local mode uses the Gradle wrapper by default. Use
`./dod.sh run -l local` for a locally installed Gradle.

Stop local processes in their terminal tabs with Ctrl+C. Run:
```bash
docker compose -f infra/docker-compose.yml down
```
to stop the containers
before switching modes. Both modes use the same development database, which
Liquibase resets on startup by default.

The old commands `run dev` and `run test` remain aliases for `run local` and
`run docker`. Neither command runs tests.

# Releases
See the [CHANGELOG](CHANGELOG.md).

## Semantic Release
Currently using the [semantic-release project](https://semantic-release.gitbook.io/semantic-release/) to manage versions, 
since the project is being build with Gradle, the https://www.npmjs.com/package/gradle-semantic-release-plugin has been 
applied.

## Liquibase
To reset the initial schema creation yaml (01-create-schema.yaml) run: `gradle liquibaseDiffChangeLog`

### Generating Tsids For Test Data

See: https://github.com/vladmihalcea/hypersistence-tsid

To generate any number of tsids check: dk.dodgame.util.DoDTsidGenerator

## References
* Project structure: https://github.com/KengoTODA/gradle-boilerplate and https://github.com/spotbugs/spotbugs-gradle-plugin
* Junit 5 Parameterized tests: https://www.baeldung.com/parameterized-tests-junit-5

## Project Dependencies
* [Spring Boot](https://spring.io/projects/spring-boot)
* [Lombok](https://projectlombok.org/)
* [Gradle](https://gradle.org/)
* [Jib](https://github.com/GoogleContainerTools/jib)
* [Semantic Release](https://semantic-release.gitbook.io/semantic-release/)
  * [A Semantic Release plugin for Gradle](https://www.npmjs.com/package/gradle-semantic-release-plugin)

