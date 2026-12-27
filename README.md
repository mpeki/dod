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

`./gradlew :backend:test -DrunTestTags=integration` runs the backend integration
suite. Its Docker flow uses Testcontainers to assign host ports, so an existing
development stack can keep running.

`gradle test jacocoTestCoverageVerification --info` Running test coverage locally, and view the report [here](./backend/build/reports/jacoco/test/html/index.html). 

Run the local suites from the repository root with the Gradle wrapper.

| Command | What it runs |
| --- | --- |
| `./dod.sh test api` | Backend tests |
| `./dod.sh test ui` | Selenium browser tests against images built from the current checkout |
| `./dod.sh test all` | Backend and Selenium tests |

Selenium requires Docker Compose v2 and starts and stops its own test stack.
Stop any running development stack that uses the same host ports before starting it.
Reports are under `backend/build/reports/tests/test/` and
`selenium-tests/build/reports/tests/test/`.

## Local SonarCloud report

Run `./gradlew sonarReport` to download the latest main-branch results without
building or submitting code. Open **`build/reports/sonar/index.html`** in a browser.
The HTML works offline and includes the quality gate, coverage, duplication,
issue counts and up to 10,000 open issues with rules and source locations.

- Export a pull request with `./gradlew sonarReport -Dsonar.pullrequest.key=753`.
- Export an analyzed branch with `./gradlew sonarReport -Dsonar.branch.name=develop`.
- For a fresh analysis, run `./gradlew sonarLocalReport -Dsonar.branch.name=develop`
  from the matching branch. This runs backend tests and JaCoCo, submits the
  checkout to SonarCloud and waits for processing before exporting. Use a branch
  supported by your SonarCloud plan. Omitting the branch can update main.

Both tasks use Python 3 (standard library) and require access to sonarcloud.io.
No local SonarQube installation is required. GitHub Actions supplies its own
secret. For a fresh scan, use a [SonarCloud token](https://sonarcloud.io/account/security)
with **Execute Analysis** on `mpeki_dod` in organization `mpeki`. Exporting private
results requires **Browse** access. Set `SONAR_TOKEN` in the shell or IDE running
Gradle, or set `systemProp.sonar.token` in your personal `~/.gradle/gradle.properties`.
Keep tokens out of the repository. If SonarCloud rejects a configured token,
check its expiry, project permissions and organization key.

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

Run `./dod.sh down` to stop and remove the Docker containers and network before
switching modes. Images and database volumes are preserved. If you used
`./dod.sh run local`, stop the API and UI in their terminal tabs with Ctrl+C.

Run `./dod.sh down --purge-all` to also delete the Compose project's volumes,
including the MySQL data for the game and Keycloak. This also removes any
images using Compose-generated names. Tagged images, external volumes and
networks, and files mounted from the host are kept.

The old commands `run dev` and `run test` remain aliases for `run local` and
`run docker`. Neither command runs tests.

## Starting professions

Choose an optional profession when creating a character. Hunter starts with Hunting,
Tracking, General Survival, and Sneak. Warrior starts with Karate, Tactics, and First Aid.
The game divides the starting Base Skill Points by the number of profession skills
and buys the highest affordable starting value for each. Rounding, skill caps,
and any skills the character already knows can leave points for manual spending.
Edit the profession catalog through Liquibase.

# Releases
See the [CHANGELOG](CHANGELOG.md).

## Semantic Release

Use the pnpm version pinned in `package.json` at the repository root.
Install release tools with `pnpm install --frozen-lockfile --ignore-scripts`.
Run `pnpm audit` to check the release dependencies.
The root pnpm override excludes the unused npm publishing plugin and its bundled npm CLI.
Revisit the override before enabling npm publication. The frontend keeps its own npm lockfile and uses `npm ci`.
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

