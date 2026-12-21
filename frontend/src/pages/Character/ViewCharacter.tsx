import { useParams } from "react-router-dom";
import { useCallback, useContext, useEffect, useState } from "react";
import { Container, Tabs, Tab, Paper, Skeleton } from "@mui/material";
import { useChangeService } from "../../services/change.service";
import { Change, createChange } from "../../types/change";
import { useAuth } from "react-oidc-context";
import CharacterContext from "./CharacterContext";
import { ErrorMain } from "../Error/ErrorMain";

import { CharacterTab } from "./CharacterTab";
import { HealthItemsTab } from "./HealthItemsTab";
import { useTranslation } from "react-i18next";

export const ViewCharacter = () => {

  const [tab, setTab] = useState(0);
  const { t } = useTranslation("char");
  const auth = useAuth();

  const { doChange } = useChangeService();
  const { charId } = useParams();
  const charContext = useContext(CharacterContext);


  if (!charContext) {
    throw new Error("SkillContainer must be rendered within an ActivateCharContext.Provider");
  }

  const { fetchCharHandler, currentCharacter, errorCode } = charContext;

  useEffect(() => {
    fetchCharHandler(charId || "").then();
  }, [charId, fetchCharHandler]);

  const changeHandler = useCallback(async (changeKey: string, mod: any) => {
    const change: Change = createChange("CHARACTER_CHANGE_" + changeKey, "Changed " + changeKey + " to " + mod, changeKey, mod);
    doChange("" + charId, change).then();
  }, [charId, doChange]);

  if (currentCharacter == null || currentCharacter.id == null) {
    return (
      <Container maxWidth="lg" style={{ paddingTop: 25 }}>
        <Skeleton variant="rectangular" width="100%" height={100} />
      </Container>
    );
  } else if ( errorCode !== 0 ) {
    console.log('errorCode:', errorCode)
    return <ErrorMain errorCode={errorCode} />;
  } else {
    return (
      <Container maxWidth="lg" sx={{ pt: 3 }}>
        <Paper sx={{ p: 1 }}>
          <Tabs value={tab} onChange={(_, value) => setTab(value)} aria-label={t("sheet.label")}>
            <Tab id="character-tab" aria-controls="character-panel" label={t("sheet.character")} />
            <Tab id="health-tab" aria-controls="health-panel" label={t("sheet.healthItems")} />
          </Tabs>
          <div role="tabpanel" id="character-panel" aria-labelledby="character-tab" hidden={tab !== 0}>
            {tab === 0 && <CharacterTab character={currentCharacter} username={auth.user?.profile.name ?? ""} changeHandler={changeHandler} />}
          </div>
          <div role="tabpanel" id="health-panel" aria-labelledby="health-tab" hidden={tab !== 1}>
            {tab === 1 && <HealthItemsTab character={currentCharacter} />}
          </div>
        </Paper>
      </Container>
    );
  }
};
