import React, { useEffect } from "react";
import { Navigate, Outlet, Route, Routes, useLocation } from "react-router-dom";
import "./App.css";
import { ThemeProvider } from "styled-components";
import { useTheme } from "./Theme/useTheme";
import { GlobalStyles } from "./App.styled";
import { Backdrop, Box, Container, LinearProgress, Paper } from "@mui/material";
import { AppTabs } from "./components/routing/AppTabs";
import { Home } from "./pages/Home";
import { CharacterOverview } from "./pages/Character/CharacterOverview";
import { ViewCharacter } from "./pages/Character/ViewCharacter";
import { ViewItems } from "./pages/Items/ViewItems";
import { ViewSkill } from "./pages/Skill/ViewSkill";
import { TheCity } from "./pages/City/TheCity";
import { useLoadAppDataWithRetry } from "./services/axios/useLoadAppDataWithRetry";
import { AboutSettings } from "./pages/Settings/AboutSettings";
import { CharacterContextProvider } from "./pages/Character/CharacterContextProvider";
import { TheWilderness } from "./pages/Wilderness/TheWilderness";
import { DuelsPage } from "./pages/Combat/DuelsPage";
import { AlchemistPage } from "./pages/City/AlchemistPage";
import { BarracksPage } from "./pages/Combat/BarracksPage";
import { TheCombat } from "./pages/Combat/TheCombat";
import LanguageSwitcher from "./components/LanguageSwitcher";
import { PrintCharacter } from "./pages/Character/print/PrintCharacter";
import PrintButtonWithModal from "./components/print/PrintButtonWithModal";
import { DeleteCharacterButton } from "./components/Character/DeleteCharacterButton";
import { useAuth } from "react-oidc-context";

function AuthenticatedRoutes() {
  const auth = useAuth();
  if (auth.isLoading) return null;
  return auth.isAuthenticated ? <Outlet /> : <Navigate to="/home" replace />;
}

function App() {

  const auth = useAuth();
  const { currentTheme } = useTheme();
  const {
    loading: loadingData,
    error: dataLoadingError
  } = useLoadAppDataWithRetry([{ "skills": "/skill" }, { "items": "/items" }, { "races": "/race" }]);

  const location = useLocation();

  const styles = {
    mainContainer: {
      width: "100%",
      maxWidth: 1200
    }
  };

  useEffect(() => {
    if(!auth.isAuthenticated){
      auth.signinSilent().then().catch(error => {
        if (error.message === 'login_required') {

        }
      });
    }
  }, []);


  return (
    <CharacterContextProvider>
      {currentTheme && (
        <ThemeProvider theme={currentTheme}>
          <Backdrop
            sx={{ color: "#fff", zIndex: (theme) => theme.zIndex.drawer - 1 }}
            open={loadingData}
          >
            <Box sx={{ position: "fixed", top: 0, left: 0, right: 0 }}>
              <LinearProgress />
            </Box>
          </Backdrop>
          <GlobalStyles />
          <Box sx={{ p: (location.pathname === "/combat/duels" || location.pathname.startsWith("/characters/")) ? { xs: 1, sm: 3, lg: 12 } : 12 }}>
            <AppTabs />
            <Container style={styles.mainContainer} disableGutters>
              <Paper elevation={20}>
                <Routes>
                  <Route index element={<Home />} />
                  <Route path="/home" element={<Home />} />
                  <Route element={<AuthenticatedRoutes />}>
                    <Route path="/characters" element={<CharacterOverview />} />
                    <Route path="/city" element={<TheCity />} />
                    <Route path="/city/alchemist" element={<AlchemistPage />} />
                    <Route path="/items" element={<ViewItems />} />
                    <Route path="/skill/:skillKey" element={<ViewSkill />} />
                    <Route path="/characters/:charId" element={<ViewCharacter />} />
                    <Route path="/wilderness" element={<TheWilderness />} />
                    <Route path="/combat/barracks" element={<BarracksPage />} />
                    <Route path="/combat/barracks/:location" element={<BarracksPage />} />
                    <Route path="/combat" element={<TheCombat />} />
                    <Route path="/combat/duels" element={<DuelsPage />} />
                  </Route>
                  <Route path="/settings" element={<AboutSettings />} />
                </Routes>
                <Box sx={{ display: "flex", justifyContent: "flex-end" }}>
                  {
                    (() => {
                      if (auth.isAuthenticated && location.pathname.startsWith("/characters/")) {
                        return (
                          <>
                            <DeleteCharacterButton inGutter={true} />
                            <PrintButtonWithModal component={<PrintCharacter />} />
                          </>
                        );
                      }
                    })()
                  }
                  <LanguageSwitcher />
                </Box>
              </Paper>
            </Container>
          </Box>
        </ThemeProvider>
      )}
    </CharacterContextProvider>
  );
}

export default App;
