import { useCallback, useContext } from "react";
import { AxiosContext } from "./axios/AxiosContext";

export type PotionKey = "gul.mennon" | "solvern.skaermhat";

export interface PotionOffer {
  itemKey: PotionKey;
  price: number;
  quantity: number;
}

export const useAlchemistService = () => {
  const api = useContext(AxiosContext);

  const getOffers = useCallback(async () => {
    const { data } = await api.get<PotionOffer[]>("/alchemist/offers");
    return data;
  }, [api]);

  // A 204 requires reloading offers and the buyer. A 409 requires refreshing stock.
  // Propagate failures so the shop never interprets a rejected trade as a sale.
  const purchase = useCallback(async (buyerId: string, itemKey: PotionKey) => {
    await api.post<void>("/alchemist/trades", { buyerId, itemKey });
  }, [api]);

  return { getOffers, purchase };
};
