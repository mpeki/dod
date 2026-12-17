import { Stack, Typography } from "@mui/material";
import { useTranslation } from "react-i18next";
import { CombatImageMenu } from "./CombatImageMenu";

export const TheCombat = () => {
  const { t } = useTranslation("home");

  return (
    <Stack direction="column">
      <Typography sx={{ p: 2 }} variant="h5" gutterBottom>
        {t("homeImgMenu.combat.title")}
      </Typography>
      <Typography sx={{ p: 2 }} variant="body2" gutterBottom>
        {t("combatOptions.description")}
      </Typography>
      <CombatImageMenu />
    </Stack>
  );
};
