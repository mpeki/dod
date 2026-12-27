import { createInstance } from "i18next";
import da from "../../../public/locales/da/items.json";
import en from "../../../public/locales/en/items.json";
import { itemTranslationKeys } from "./itemTranslation";

it.each([
  ["MELEE_WEAPON", "two.handed.sword", "Tohåndssværd", "Two-handed sword"],
  ["MELEE_WEAPON", "jimmy", "Koben", "Crowbar"],
  ["PROJECTILE_WEAPON", "heavy.crossbow", "Tung armbrøst", "Heavy crossbow"],
  ["THROWING_WEAPON", "throwing.axe", "Kasteøkse", "Throwing axe"],
])("translates %s %s in both languages", async (itemType, itemKey, danish, english) => {
  const i18n = createInstance();
  await i18n.init({ lng: "da", resources: { en: { items: en }, da: { items: da } } });
  const keys = itemTranslationKeys({ itemType, itemKey, price: 0, bp: 0 });
  expect(i18n.t(keys)).toBe(danish);
  expect(i18n.t(keys, { lng: "en" })).toBe(english);
});
