# DoD frontend

The DoD frontend is a React SPA built with Vite and served by NGINX. Use the Node version in `.node-version` and npm 11.

Run these commands from `frontend/`.

| Command | Purpose |
| --- | --- |
| `npm ci` | Install the locked dependencies |
| `npm start` | Start Vite on port 3000 |
| `npm run lint` | Check React Hooks rules |
| `npm run typecheck` | Check TypeScript |
| `npm test -- --ci --runInBand` | Run the Jest suite |
| `npm run build` | Create the production bundle in `build/` |
| `docker build -t dod-ui .` | Build the NGINX image |

Development configuration uses the `REACT_APP_*` entries in `.env` and its local overrides. The production app loads `env/environment.json` before starting Keycloak authentication. Set `PUBLIC_URL` at build time if the app is served under a URL prefix, and keep the router context path and Keycloak redirect URI aligned with that prefix.
