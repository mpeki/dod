import { Box, Button, Divider, Stack, TextField, Typography } from "@mui/material";
import { ChangeEvent, useEffect, useMemo, useState } from "react";
import { useTranslation } from "react-i18next";
import { PaymentItem } from "../../types/item";

interface IProps {
  paymentHandler: (payment: PaymentItem, quantity: number) => void;
  handleClose: () => void;
  itemName: string;
  goldOwned: number;
  silverOwned: number;
  copperOwned: number;
  silverPrice: number;
  quantity: number;
}

type Currency = "gold" | "silver" | "copper";
type CurrencyAmounts = Record<Currency, number>;

const currencies: Currency[] = ["gold", "silver", "copper"];

function suggestPayment(totalPrice: number, owned: CurrencyAmounts): CurrencyAmounts {
  const empty: CurrencyAmounts = { gold: 0, silver: 0, copper: 0 };
  const availableInSilver = owned.gold * 10 + owned.silver + Math.floor(owned.copper / 10);
  if (totalPrice <= 0 || availableInSilver < totalPrice) {
    return empty;
  }

  let remaining = totalPrice;
  const suggested: CurrencyAmounts = { ...empty };

  suggested.gold = Math.min(owned.gold, Math.floor(remaining / 10));
  remaining -= suggested.gold * 10;

  suggested.silver = Math.min(owned.silver, Math.floor(remaining));
  remaining -= suggested.silver;

  suggested.copper = Math.min(owned.copper, Math.ceil(remaining * 10));
  remaining -= Math.floor(suggested.copper / 10);

  if (remaining > 0 && suggested.gold < owned.gold) {
    suggested.gold += 1;
  } else if (remaining > 0 && suggested.silver < owned.silver) {
    suggested.silver += 1;
  }

  return suggested;
}

export const Payment = ({ handleClose, paymentHandler, itemName, goldOwned, silverOwned, copperOwned, silverPrice, quantity }: IProps) => {
  const { t } = useTranslation("items");
  const owned: CurrencyAmounts = { gold: goldOwned, silver: silverOwned, copper: copperOwned };
  const totalPrice = silverPrice * quantity;
  const [amounts, setAmounts] = useState<CurrencyAmounts>(() => suggestPayment(totalPrice, owned));

  useEffect(() => {
    setAmounts(suggestPayment(totalPrice, owned));
  }, [itemName, totalPrice, goldOwned, silverOwned, copperOwned]);

  const paidInSilver = amounts.gold * 10 + amounts.silver + Math.floor(amounts.copper / 10);
  const paymentDue = Math.max(0, totalPrice - paidInSilver);
  const paymentItem: PaymentItem = useMemo(() => ({ ...amounts }), [amounts]);
  const canBuy = itemName !== "none" && totalPrice > 0 && paymentDue === 0;

  const handleAmountChange = (event: ChangeEvent<HTMLInputElement | HTMLTextAreaElement>, currency: Currency) => {
    const rawAmount = event.target.value;
    const amount = rawAmount === "" ? 0 : Number.parseInt(rawAmount, 10);
    setAmounts(current => ({
      ...current,
      [currency]: Math.max(0, Math.min(Number.isNaN(amount) ? 0 : amount, owned[currency]))
    }));
  };

  return (
    <Stack spacing={2} sx={{ p: 2, pr: 4, width: "100%", boxSizing: "border-box" }}>
      <Typography variant="h6">
        {t("form.total.payment.text", { price: totalPrice })}
      </Typography>

      <Box>
        <Typography variant="subtitle1" sx={{ mb: 1, fontWeight: 600 }}>
          {t("form.layout.currencyHeading")}
        </Typography>
        <Divider />
      </Box>
      <Stack spacing={1}>
        {currencies.filter(currency => owned[currency] > 0).map(currency => (
          <Box
            key={currency}
            sx={{
              display: "grid",
              gridTemplateColumns: { xs: "1fr 1fr", sm: "minmax(70px, .7fr) minmax(90px, .8fr) 120px minmax(120px, 1fr)" },
              alignItems: "center",
              columnGap: 2,
              rowGap: 1
            }}
          >
            <Typography>{t(currency)}</Typography>
            <Typography color="text.secondary">
              {t("form.layout.owned", { amount: owned[currency] })}
            </Typography>
            <TextField
              label={t("form.layout.use")}
              type="number"
              value={amounts[currency]}
              slotProps={{
                inputLabel: { shrink: true },
                htmlInput: { min: 0, max: owned[currency], step: 1 }
              }}
              onChange={event => handleAmountChange(event, currency)}
            />
            <Typography sx={{ gridColumn: { xs: "1 / -1", sm: "auto" } }} color="text.secondary">
              {t("form.layout.remaining", { amount: owned[currency] - amounts[currency] })}
            </Typography>
          </Box>
        ))}
      </Stack>

      <Divider />
      <Stack direction={{ xs: "column", sm: "row" }} spacing={1}
             sx={{ alignItems: { sm: "center" }, justifyContent: "space-between" }}>
        <Typography sx={{ color: paymentDue > 0 ? "error.main" : "success.main", fontWeight: 600 }}>
          {t("form.payment.missing", { paymentMissing: paymentDue })}
        </Typography>
        <Stack direction="row" spacing={1}>
          <Button variant="contained" color="success" disabled={!canBuy}
                  onClick={() => paymentHandler(paymentItem, quantity)}>
            {t("form.buy.button")}
          </Button>
          <Button color="secondary" onClick={handleClose}>{t("form.cancel.button")}</Button>
        </Stack>
      </Stack>
    </Stack>
  );
};
