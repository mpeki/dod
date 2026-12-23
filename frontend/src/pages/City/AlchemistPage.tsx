import { Box, Button, Stack, Typography } from "@mui/material";
import { useTranslation } from "react-i18next";
import { Link } from "react-router-dom";
import alchemist from "../../img/the_alchemist.png";

export const AlchemistPage = () => {
  const { t } = useTranslation("home");

  return (
    <Stack direction={{ xs: "column", md: "row" }}>
      <Stack spacing={2} sx={{ flex: 1, minWidth: 0, p: 2 }}>
        <Typography variant="h5">{t("alchemist.title")}</Typography>
        {/* #750: connect the buyer, offers and payment controls once trade rules are available. */}
        <Typography>{t("alchemist.closed")}</Typography>
        <Button component={Link} to="/city" sx={{ alignSelf: "flex-start" }}>
          {t("alchemist.back")}
        </Button>
      </Stack>
      <Box component="img" src={alchemist} alt=""
           sx={{ width: { xs: "100%", md: "25%" }, objectFit: "cover" }} />
    </Stack>
  );
};
