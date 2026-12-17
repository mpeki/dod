# AGENTS.md - Spring Boot Service "Acme Orders"

This file tells ChatGPT Codex **how to behave like a disciplined teammate** in this repository.

---

## 1 Project snapshot
| Item                 | Value                                                    |
|----------------------|----------------------------------------------------------|
| Java version         | 21 (Temurin)                                             |
| Build tool           | Gradle Wrapper (`./gradlew`)                             |
| Spring Boot          | 3.5.x                                                    |
| Database             | MySql 8 (local via Testcontainers)                       |

---

## 2 Directory rules
| Path / glob                | What Codex may do                                |
|----------------------------|--------------------------------------------------|
| `java/**/data/**`          | Edit/create DTOs                               |
| `java/**/domain/**`        | Edit/create business logic, add new tests         |
| `java/**/system/**`        | Edit/create application config/security        |


You may edit or create code and configuration files in this module.

**Obtain explicit approval from the user before changing any existing test.**
This includes editing, renaming, disabling, or deleting a test, and changing its setup or assertions.
If a change is needed, explain why and ask for approval before editing. You may add new tests without approval.

Changes always need to be submitted as a PR, which will be reviewed by a human before merging.

## PRs must meet the following criteria:
* Correct target branch
  * `develop` for new features, `main` for urgent fixes (security, etc.)
* Javadoc, Readme and relevant comments
  * Changes should be documented in the code and/or in the Readme.
* Appropriate use of logging
  * No `System.out.println` statements
* Appropriate test coverage
  * Test coverage must not drop below 80% (run `./gradlew test` to check)

---

<!--
## 3 Code style & conventions
1. **Formatter** - use [Spring Java-Format] (run with `./mvnw spring-javaformat:apply`).
2. **Null-safety** - apply `@NonNull`/`@Nullable` annotations from `jakarta.annotation`.
3. **Logging** - use `org.slf4j.Logger` via Lombok's `@Slf4j`; no `System.out.println`.
4. **Exceptions** - prefer custom subclasses of `ApiException` (in `orders-api`).
5. **Testing**
    * Unit -> JUnit 5 + AssertJ + Mockito.
    * Integration -> Spring Boot Test + Testcontainers.
    * Coverage must stay **>= 80 %** (`./mvnw verify -Pcoverage`).
-->

---

## 4 How to build / test / run
These commands are run from the root of the repository, using the Gradle Wrapper (`./gradlew`) or docker compose.
| Purpose  | Command                                                   |
|----------|-----------------------------------------------------------|
| Run a targeted test class | `./gradlew :b:test --tests '*AutoCombatServiceTest'` |
| Clean build & run fast regression tests | `./gradlew clean :b:test` |
| Clean build & run integration tests | `./gradlew clean :b:test -DrunTestTags="integration"` |
| Launch app locally            | `docker compose up` |

Targeted tests that cover the affected behavior are sufficient to verify a change.
You may run the full suite when broader verification is useful.
Report which tests you ran and any failures. If your changes caused a failure,
fix or revert those changes. The approval requirement for existing tests still applies.

---

## 5 Commit & PR policy
* **Conventional Commits** with scopes (`feat(api): ...`, `fix(domain): ...`).
* Squash-merge only; PR title becomes commit message.
* Each PR must pass **all** GitHub Actions checks (`build`, `coverage`, `e2e`).

Codex should include a "**Checklist**" comment in the PR body:

```markdown
- [ ] All unit/integration tests pass
- [ ] Coverage >= 80 %
```
