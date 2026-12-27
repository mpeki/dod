import { Dialog, DialogContent, DialogTitle, Button } from "@mui/material";
import { useMemo } from "react";
import { useTranslation } from "react-i18next";
import type { Item } from "../../types/item";
import { BuyItem } from "./BuyItem";

interface Props {
  catalogue: Item[];
  onClose: () => void;
}

// Mount after loading the catalogue. Keep special shops and unknown types out by default.
export function OtherItemsDialog({ catalogue, onClose }: Props) {
  const { t } = useTranslation("items");
  const availableItems = useMemo(() => catalogue.filter(item =>
    item.itemType === "CONTAINER" || item.itemType === "EQUIPMENT"
  ), [catalogue]);

  return (
    <Dialog open onClose={onClose} aria-labelledby="other-items-title" fullWidth>
      <DialogTitle id="other-items-title">{t("buy.EQUIPMENT.title")}</DialogTitle>
      <DialogContent>
        {availableItems.length ? (
          <BuyItem itemType="EQUIPMENT" availableItems={availableItems} onConfirm={onClose} t={t} />
        ) : (
          <>
            <p>{t("buy.EQUIPMENT.empty")}</p>
            <Button onClick={onClose}>{t("form.cancel.button")}</Button>
          </>
        )}
      </DialogContent>
    </Dialog>
  );
}
