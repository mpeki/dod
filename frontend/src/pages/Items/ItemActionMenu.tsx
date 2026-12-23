import MenuIcon from "@mui/icons-material/Menu";
import { IconButton, Menu, MenuItem } from "@mui/material";
import { useId, useState } from "react";
import { useTranslation } from "react-i18next";
import type { ItemActionRequest } from "../../services/itemAction.service";

interface Props {
  itemName: string;
  itemKey: string;
  label: string;
  busy?: boolean;
  onSelect?: (request: ItemActionRequest) => void;
}

export function ItemActionMenu({ itemName, itemKey, label, busy, onSelect }: Props) {
  const { t } = useTranslation("items");
  const [anchor, setAnchor] = useState<HTMLButtonElement | null>(null);
  const id = useId();
  const select = (action: ItemActionRequest["action"]) => {
    setAnchor(null);
    onSelect?.({ itemName, action });
  };

  return (
    <>
      <IconButton size="small" aria-label={t("actions.menu", { item: label })}
        aria-haspopup="menu" aria-expanded={!!anchor} aria-controls={anchor ? id : undefined}
        sx={{
          border: 0, boxShadow: "none", borderRadius: 1, p: 0.5,
          "&:hover": { border: 0, boxShadow: "none" },
          "&.Mui-focusVisible": { outline: "2px solid currentColor", outlineOffset: 1 }
        }}
        disabled={busy} onClick={event => setAnchor(event.currentTarget)}>
        <MenuIcon fontSize="small" />
      </IconButton>
      <Menu anchorEl={anchor} open={!!anchor} onClose={() => setAnchor(null)}
        slotProps={{ list: { id, "aria-label": label } }}>
        {itemKey === "gul.mennon" && (
          <MenuItem disabled={!onSelect || busy} onClick={() => select("CONSUME")}>
            {t("actions.consume")}
          </MenuItem>
        )}
        <MenuItem disabled={!onSelect || busy} onClick={() => select("DROP")}>{t("actions.drop")}</MenuItem>
        <MenuItem disabled>{t("actions.give")}</MenuItem>
      </Menu>
    </>
  );
}
