import { useCallback, useContext } from "react";
import { AxiosContext } from "./axios/AxiosContext";

export type ItemAction = "CONSUME" | "DROP";

export interface ItemActionRequest {
  itemName: string;
  action: ItemAction;
}

export interface ItemActionResult {
  itemName: string;
  remainingQuantity: number;
  restoredKp: number;
}

export function useItemActionService() {
  const api = useContext(AxiosContext);
  return useCallback(async (characterId: string, request: ItemActionRequest) => {
    const response = await api.post<ItemActionResult>(
      `/char/${encodeURIComponent(characterId)}/items/actions`, request
    );
    return response.data;
  }, [api]);
}
