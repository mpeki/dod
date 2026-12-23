import { CharacterItem } from "../../types/item";

// Match the carried-weight formula: zero or missing overrides use catalogue weight.
export function inventoryWeight(item: CharacterItem): number {
  const unitWeight = item.currentWeight ? item.currentWeight : (item.item.weight ?? 0);
  return Number((unitWeight * (item.quantity ?? 1)).toFixed(6));
}
