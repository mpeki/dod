# DoD frontend dependency upgrade plan

Scope is the npm project in `frontend/`. Keep the root semantic-release dependencies separate. Use one reviewable PR per stage and split major version changes into separate commits. Commit the lockfile with each dependency change.

## Implementation results

- The original frontend had 104 audit findings, 14 in the production dependency tree. The full audit now reports zero findings after updating the Jest tooling's transitive `glob` and `minimatch` versions.
- The original Docker build passed and four of the five Jest suites failed. The repaired suite passes all 13 tests. Lint, TypeScript, the Vite production build and the NGINX image build pass. ESLint still reports warnings for existing code, and Vite reports a large JS chunk.
- Node 24.24.0, Vite 8, React 19, Material UI 9, Data Grid 9 and styled-components 6 are in use. TypeScript remains on 5.9 because the current ts-jest peer range excludes TypeScript 6 and later.
- OIDC remains on the compatible 2.x pair. DoD serves its local and Selenium UI at `http://ui`. OIDC 3 needs a secure browser context for its PKCE implementation. Serve the UI over HTTPS before adopting the OIDC 3 major. See the [OIDC migration guide](https://github.com/authts/oidc-client-ts/blob/main/docs/migration.md).

## 1. Establish a baseline and fix urgent security issues

- [x] Run a clean install, `npm outdated`, and the full and production audits. The original direct production findings included Axios, Lodash, React Router, i18next and its HTTP backend.
- [x] Record the baseline Jest and Docker build results. Four suites failed before the upgrade and the original Docker build passed.
- [x] Pin Node 24.24.0 in the Docker builder and in `.node-version`. Use the same version in CI and declare the Node/npm ranges in package.json.
- [x] Update the affected browser dependencies and apply compatible transitive fixes. The production audit is clean.
- [x] Apply patched releases for the remaining development advisories. The npm overrides cover `glob` and `minimatch` in Jest's file matching and coverage tools. Remove the overrides once those upstream packages resolve patched versions themselves.

## 2. Make frontend checks reproducible

- [x] Declare Jest 30, the jsdom environment, test setup, and compatible ts-jest and Jest types. Repair the existing tests with approval. All 13 tests now pass.
- [x] Move test packages and type declarations to devDependencies. Remove unused Joy UI, Base UI, masonry-layout, install, and the unused MUI styling engine adapter.
- [x] Add lint and type check scripts. Wire clean install, lint, type check, Jest, and the Docker production build into CI. Update AGENTS.md and README.md.

## 3. Replace Create React App

- [x] Build with Vite. Verify the migration on React 18.3.1 before updating React. Keep the port, build directory, and NGINX image layout.
- [x] Move the HTML entry point and read the development `REACT_APP_*` values through Vite. In production, load `env/environment.json` before starting AuthProvider. The Vite-specific environment access lives in the app entry point, so the Jest suite can continue using its CommonJS transform.
- [x] Replace the CRA ESLint setup, remove the seven obsolete npm overrides, and recheck the audit.
- [x] Smoke test Vite startup using the `ui` host, direct requests to a nested route, the development API URL, and a Danish translation asset.
- [x] Build the final NGINX image and check that it serves the SPA for a nested path, plus the runtime configuration and Danish translation files.
- [x] Fix the API startup blocker found by Selenium. With approval, move the Spring Boot RestClient starter to the backend implementation classpath so `KeycloakLogoutHandler` can obtain `RestClient.Builder` at runtime.
- [x] Rebuild the API image with RestClient support. The clean backend test and image build completed successfully.
- [x] Replace the generated MUI logout selector with a stable authentication tab ID and its accessible name. Wait for the Keycloak confirmation and for the signed-out state after returning to the UI.
- [x] Make the Selenium API wait for healthy database and Keycloak services. A cold start exposed a race during issuer discovery. Confirmed the health dependency conditions in the merged Compose configuration.
- [x] Get a clean Selenium run with the updated logout check and browser smoke test. All six tests passed with no skips, and suite teardown completed.
- [x] Verify Keycloak login and authenticated API calls in the served Docker image. Selenium registered and signed in a user, then completed all five character flows.
- [x] Verify logout through the application and Keycloak confirmation. The first rerun passed all five character flows and teardown confirmed the browser returned signed out.

## 4. Upgrade TypeScript and application libraries

- [x] Upgrade TypeScript to 5.9 and align Node 24 types and bundler module resolution. The installed ts-jest peer range excludes TypeScript 6 and later.
- [x] Update oidc-client-ts to 2.5.0 and resolve the compatible react-oidc-context 2.4.0.
- [ ] Follow-up requiring HTTPS. Configure the browser-facing UI, API and Keycloak URLs and register the HTTPS redirect and logout URLs in Keycloak. Then upgrade both OIDC packages to 3.x and verify login, callback, authenticated API requests, token renewal and logout. The current HTTP Compose setup still requires OIDC 2.x.
- [x] Upgrade the i18next packages together and migrate to React Router 7.
- [x] Preserve language changes and authenticated routes on refresh. Use the saved i18next preference and route using browser URLs, with an authentication check for protected routes.
- [x] Verify language switching, authenticated navigation and reloads in Chrome. Selenium retained Danish when opening the items URL directly and retained the authenticated character route after refresh.

## 5. Upgrade the UI libraries and React

- [x] Upgrade Material UI through 6 and 7 to 9, and MUI X through 7 and 8 to 9. Migrate Grid sizing, system props, removed icon names and component slots.
- [x] Upgrade styled-components to 6 and update its theme typing. Theme and pagination unit tests pass.
- [x] Upgrade Testing Library and migrate printing to the react-to-print 3 hook.
- [x] Upgrade React, React DOM, and both type packages to 19. Lint, type check, Jest, and build pass.
- [x] Verify the Masonry character sheet and populated Data Grid, and check for uncaught browser errors. Selenium verified the generated print document contains the character name. The test intercepted the call to Chrome's native print dialog.

## Acceptance and rollback

Run the frontend checks from stage 2 and build the image with `./dod.sh build ui` from the repository root after each stage. For runtime changes, run the Selenium workflow against the rebuilt UI using `./gradlew :selenium-tests:test -DseleniumRunMode=hub` with its service images available. Check the flows listed above that Selenium does not cover. Compare audit results with the baseline. Revert the affected stage and its lockfile together if a regression blocks release.

## Migration references

- [React guidance on replacing Create React App](https://react.dev/blog/2025/02/14/sunsetting-create-react-app)
- [Vite TypeScript support](https://vite.dev/guide/features.html#typescript)
- [Material UI v5 to v6](https://mui.com/material-ui/migration/upgrade-to-v6/)
- [React 19 upgrade guide](https://react.dev/blog/2024/04/25/react-19-upgrade-guide)
