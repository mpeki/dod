# AGENTS.md – DoD Game Repository

---
Currently a detailed AGENTS.md file only exist for the backend module.

## 1 Project snapshot
| Item                 | Value                                               |
|----------------------|-----------------------------------------------------|
| Build tool           | Gradle Wrapper (`./gradlew`)                        |
| Primary modules      | `backend`, `frontend`, `security`, `selenium-tests` |

---

## GitHub workflow

An issue refers to a GitHub issue in `mpeki/dod`.

- Unless otherwise stated, start feature branches from `develop` and name them `<ISSUE_NO>-<ISSUE_TITLE>`, using a lowercase, hyphenated title.
- Format issue commits as `feat(DOD-<ISSUE_NO>): <change description>`.
- Post implementation plans on their corresponding GitHub issues.
