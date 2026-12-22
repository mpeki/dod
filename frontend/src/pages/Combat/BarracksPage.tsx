import { Box, Button, Stack, Typography } from "@mui/material";
import { Link, useParams } from "react-router-dom";
import { useTranslation } from "react-i18next";
import placeholderImg from "../../img/combat.png";

const locations = ["city-guard", "infirmary", "training"];

export const BarracksPage = () => {
  const { t } = useTranslation("home");
  const { location } = useParams();
  const isLocation = location !== undefined && locations.includes(location);

  return (
    <Stack spacing={2}>
      <Typography variant="h5">{t(isLocation ? `barracks.${location}` : "barracks.title")}</Typography>
      <Button component={Link} to={isLocation ? "/combat/barracks" : "/combat"} sx={{ alignSelf: "flex-start" }}>
        {t(isLocation ? "barracks.back" : "barracks.combat")}
      </Button>
      <Typography>{t(isLocation ? "barracks.pending" : "barracks.description")}</Typography>
      {isLocation ? <Box component="img" src={placeholderImg} alt="" sx={{ width: "100%", maxWidth: 480 }} /> : (
        <Box sx={{ display: "grid", gap: 2, gridTemplateColumns: { xs: "1fr", sm: "repeat(3, 1fr)" } }}>
          {locations.map((destination) => (
            <Stack key={destination} component={Link} to={`/combat/barracks/${destination}`} sx={{ color: "inherit" }}>
              <Box component="img" src={placeholderImg} alt="" sx={{ width: "100%", aspectRatio: "1", objectFit: "cover" }} />
              <Typography sx={{ p: 1 }}>{t(`barracks.${destination}`)}</Typography>
            </Stack>
          ))}
        </Box>
      )}
    </Stack>
  );
};
