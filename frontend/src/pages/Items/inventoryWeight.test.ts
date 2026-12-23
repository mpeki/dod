import { CharacterItem } from "../../types/item";
import { inventoryWeight } from "./inventoryWeight";

test.each([
  [3, 0, 0.1, 0.3],
  [4, 0.2, 0.1, 0.8],
  [0, 0, 0.1, 0],
  [1, undefined, 2, 2],
  [2, undefined, undefined, 0],
])("inventory stack weight for quantity %s, override %s and catalogue weight %s", (quantity, currentWeight, weight, expected) => {
  const entry = { quantity, currentWeight, item: { weight } } as CharacterItem;
  expect(inventoryWeight(entry)).toBe(expected);
});
