import KeyboardDoubleArrowRightIcon from "@mui/icons-material/KeyboardDoubleArrowRight";
import { Box, Button, ImageList, ImageListItem, ImageListItemBar, Stack, Typography } from "@mui/material";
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
        <ImageList sx={{ width: "100%", gridTemplateColumns: { xs: "1fr !important", sm: "repeat(3, 1fr) !important" } }} cols={3} gap={5}>
          {locations.map((destination) => (
            <ImageListItem key={destination}>
              <img src={placeholderImg} alt={t(`barracks.${destination}`)} loading="lazy" />
              <Link to={`/combat/barracks/${destination}`}>
                <ImageListItemBar
                  title={t(`barracks.${destination}`)}
                  actionIcon={<KeyboardDoubleArrowRightIcon sx={{ color: "rgba(255, 255, 255, 0.54)", m: 1 }} />}
                />
              </Link>
            </ImageListItem>
          ))}
        </ImageList>
      )}
    </Stack>
  );
};
