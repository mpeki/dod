import { createInstance } from "i18next";
import en from "../../../public/locales/en/items.json";
import da from "../../../public/locales/da/items.json";
import { itemTranslationKeys } from "./itemTranslation";

it.each([
  ["en", "MELEE_WEAPON", "hammer", "Hammer"],
  ["da", "RANGED_WEAPON", "small.bow", "Lille bue"],
  ["en", "MELEE_WEAPON", "unknown", "unknown"],
])("renders the %s name of %s %s", async (lng, itemType, itemKey, expected) => {
  const i18n = createInstance();
  await i18n.init({ lng, resources: { en: { items: en }, da: { items: da } } });
  const keys = itemTranslationKeys({ itemType, itemKey, bp: 0, price: 0 });
  expect(i18n.t(keys)).toBe(expected);
});
