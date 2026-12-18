import type { Item } from "../../types/item";

// Both weapon tables and the shop share the melee_weapon catalogue.
export function itemTranslationKeys({ itemType, itemKey }: Item) {
  switch (itemType) {
    case "MELEE_WEAPON":
    case "RANGED_WEAPON":
    case "SHIELD":
      return [`items:melee_weapon.${itemKey}`, `items:${itemKey}`];
    case "ARMOR":
      return [`items:armor.${itemKey}`, `items:${itemKey}`];
    default:
      return [`items:${itemKey}`];
  }
}
