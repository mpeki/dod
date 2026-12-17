import React, { Suspense } from "react";
import ReactDOM from "react-dom/client";
import { AuthProvider } from "react-oidc-context";
import { AxiosProvider } from "./services/axios/AxiosProvider";
import { config, registerConfig } from "./services/config.service";
import "./index.css";
import App from "./App";
import { SnackbarProvider } from "notistack";
import "./i18n";
import { AppRouter } from "./components/routing/AppRouter";


function Loading() {
  return <h2>🌀 Loading...</h2>;
}

const developmentConfig = import.meta.env.DEV ? {
  contextPath: import.meta.env.REACT_APP_CONTEXT_PATH || "",
  gameApiUri: import.meta.env.REACT_APP_GAME_API_URI || "",
  authRedirectUri: import.meta.env.REACT_APP_AUTH_REDIRECT_URI || "",
  authority: import.meta.env.REACT_APP_AUTHORITY || "",
} : undefined;

registerConfig(developmentConfig).then(() => {
  const root = ReactDOM.createRoot(
    document.getElementById("root") as HTMLElement
  );

  const oidcConfig = {
    authority: `${config.authority}`,
    client_id: "dodgame-api",
    redirect_uri: `${config.authRedirectUri}`,
    post_logout_redirect_uri: `${config.authRedirectUri}`,
    onSigninCallback: () => {
      const url = new URL(window.location.href);
      for (const parameter of ["code", "state", "session_state", "iss"]) {
        url.searchParams.delete(parameter);
      }
      window.history.replaceState(window.history.state, "", url);
    },
    response_type: "code",
    grant_type: "authorization_code"
  };

  root.render(
    // <React.StrictMode>
    <SnackbarProvider dense maxSnack={5} anchorOrigin={{ vertical: "top", horizontal: "center" }}>
      <Suspense fallback={<Loading />}>
        <AuthProvider {...oidcConfig}>
          <AxiosProvider>
            <AppRouter>
              <App />
            </AppRouter>
          </AxiosProvider>
        </AuthProvider>
      </Suspense>
    </SnackbarProvider>

    // </React.StrictMode>
  );
});
