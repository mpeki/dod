import { BuyItem } from "../Items/BuyItem";
import { Alert, Box, Button, MenuItem, Stack, TextField, Typography } from "@mui/material";
import { useTranslation } from "react-i18next";
import { Link } from "react-router-dom";
import { useCallback, useContext, useEffect, useState } from "react";
import { isAxiosError } from "axios";
import CharacterContext from "../Character/CharacterContext";
import { PotionOffer, useAlchemistService } from "../../services/alchemist.service";
import alchemist from "../../img/the_alchemist.png";

export const AlchemistPage = () => {
  const { t } = useTranslation(["home", "items"]);
  const context = useContext(CharacterContext);
  const fetchAll = context?.fetchAllCharsHandler;
  const { getOffers, purchase } = useAlchemistService();
  const [offers, setOffers] = useState<PotionOffer[]>([]);
  const [buyer, setBuyer] = useState("");
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState("");
  const load = useCallback(async () => setOffers(await getOffers()), [getOffers]);
  useEffect(() => { void load().catch(() => setMessage("error")); }, [load]);
  useEffect(() => { void fetchAll?.(); }, [fetchAll]);
  const buy = async (offer: PotionOffer) => {
    setBusy(true);
    setMessage("");
    try {
      await purchase(buyer, offer.itemKey);
      setMessage("success");
      await Promise.all([load(), context?.fetchAllCharsHandler(), context?.fetchCharHandler(buyer)]);
    } catch (error) {
      const status = isAxiosError(error) ? error.response?.status : undefined;
      setMessage(status === 409 ? "conflict" : status === 422 ? "funds" : "error");
      await load().catch(() => undefined);
    } finally { setBusy(false); }
  };
  return (
    <Stack direction={{ xs: "column", md: "row" }}>
      <Box component="img" src={alchemist} alt=""
        sx={{ width: { xs: "100%", md: "25%" }, objectFit: "cover" }} />
      <Stack spacing={2} sx={{ flex: 1, minWidth: 0, p: 2 }}>
        <Typography variant="h5">{t("alchemist.title")}</Typography>
        <TextField select label={t("alchemist.buyer")} value={buyer} disabled={busy}
          onChange={event => setBuyer(event.target.value)}>
          {(context?.characters ?? []).filter(c => (c.state === "READY_TO_PLAY" || c.state === "INCAPACITATED")).map(c => (
            <MenuItem key={c.id} value={c.id}>{c.name}</MenuItem>
          ))}
        </TextField>
        {message && <Alert severity={message === "success" ? "success" : "warning"}>{t(`alchemist.${message}`)}</Alert>}
        {offers.map(offer => <Typography key={offer.itemKey}>
          {t(offer.itemKey, { ns: "items" })} · {offer.price} SP · {t("alchemist.stock", { count: offer.quantity })}
        </Typography>)}
        {context?.characters.find(c => c.id === buyer) && (
          <BuyItem key={buyer} itemType="POTION" character={context.characters.find(c => c.id === buyer)}
            availableItems={offers.filter(offer => offer.quantity > 0).map(offer => ({
              itemKey: offer.itemKey, id: offer.itemKey, itemType: "POTION", price: offer.price, bp: 0
            }))}
            busy={busy} onConfirm={() => undefined} t={() => t("alchemist.selectPotion")}
            purchaseLabel={t("alchemist.buy")}
            onPurchase={async item => {
              const offer = offers.find(offer => offer.itemKey === item.itemKey);
              if (offer) await buy(offer);
            }} />
        )}
        <Button component={Link} to="/city" sx={{ alignSelf: "flex-start" }}>{t("alchemist.back")}</Button>
      </Stack>
    </Stack>
  );
};
