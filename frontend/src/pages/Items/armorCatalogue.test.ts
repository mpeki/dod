import { createInstance } from "i18next";
import da from "../../../public/locales/da/items.json";
import en from "../../../public/locales/en/items.json";
import { itemTranslationKeys } from "./itemTranslation";

it.each([
  ["iron.chain.helm", "ringbrynjehue", "Mail coif"],
  ["linnen.cuirass", "Harnisk (linned)", "Linen torso armor"],
  ["iron.double.chain.leg_brace", "Benskinner (dobbelt ringbrynje)", "Double chain mail greaves"],
  ["iron.roman.cuirass_chest", "Romersk bændelkyras", "Roman banded cuirass"],
])("translates armor %s in both languages", async (itemKey, danish, english) => {
  const i18n = createInstance();
  await i18n.init({ lng: "da", resources: { en: { items: en }, da: { items: da } } });

  const keys = itemTranslationKeys({ itemType: "ARMOR", itemKey, price: 0, bp: 0 });

  expect(i18n.t(keys)).toBe(danish);
  expect(i18n.t(keys, { lng: "en" })).toBe(english);
});
