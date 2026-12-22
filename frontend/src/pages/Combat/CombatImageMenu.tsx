import ImageList from "@mui/material/ImageList";
import ImageListItem from "@mui/material/ImageListItem";
import ImageListItemBar from "@mui/material/ImageListItemBar";
import IconButton from "@mui/material/IconButton";
import KeyboardDoubleArrowRightIcon from "@mui/icons-material/KeyboardDoubleArrowRight";
import LockOutlinedIcon from "@mui/icons-material/LockOutlined";
import placeholderImg from "../../img/combat.png";
import duelImg from "../../img/combat_duel.png";
import arenaImg from "../../img/combat_arena.png";
import warImg from "../../img/combat_war.png";
import { Link } from "react-router-dom";
import { useAuth } from "react-oidc-context";
import Tooltip from "@mui/material/Tooltip";
import { useTranslation } from "react-i18next";

export const CombatImageMenu = () => {
  const auth = useAuth();
  const { t } = useTranslation("home");

  const itemData = [
    { img: placeholderImg, title: t("barracks.title"), description: t("barracks.description"), page: "/combat/barracks" },
    {
      img: duelImg,
      title: t("combatOptions.duels.title"),
      description: t("combatOptions.duels.description"),
      page: "/combat/duels"
    },
    {
      img: arenaImg,
      title: t("combatOptions.arena.title"),
      description: t("combatOptions.arena.description"),
      page: "/home"
    },
    {
      img: warImg,
      title: t("combatOptions.war.title"),
      description: t("combatOptions.war.description"),
      page: "/home"
    }
  ];

  return (
    <ImageList sx={{ width: "100%", gridTemplateColumns: { xs: "1fr !important", sm: "repeat(2, 1fr) !important", lg: "repeat(4, 1fr) !important" } }} gap={5}>
      {itemData.map((item) => (
        <ImageListItem key={item.page + item.title}>
          <img src={item.img} srcSet={item.img} alt={item.title} loading="lazy" />
          <Link to={item.page}>
            <ImageListItemBar
              title={item.title}
              subtitle={item.description}
              actionIcon={
                <IconButton sx={{ color: "rgba(255, 255, 255, 0.54)" }} aria-label={`info about ${item.title}`}>
                  {auth.isAuthenticated ? <KeyboardDoubleArrowRightIcon /> :
                    <Tooltip title="Login"><LockOutlinedIcon /></Tooltip>}
                </IconButton>
              }
            />
          </Link>
        </ImageListItem>
      ))}
    </ImageList>
  );
};
