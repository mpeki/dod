import type { Item } from "../../types/item";

// The API distinguishes projectile and throwing weapons. Older items use RANGED_WEAPON.
export function isWeaponOrShield({ itemType }: Item) {
  return ["MELEE_WEAPON", "PROJECTILE_WEAPON", "THROWING_WEAPON", "RANGED_WEAPON", "SHIELD"].includes(itemType);
}

export function itemTranslationKeys(item: Item) {
  const { itemKey, itemType } = item;
  const fallback = `items:${itemKey}`;
  if (isWeaponOrShield(item)) return [`items:melee_weapon.${itemKey}`, fallback];
  if (itemType === "ARMOR") return [`items:armor.${itemKey}`, fallback];
  return [fallback];
}
