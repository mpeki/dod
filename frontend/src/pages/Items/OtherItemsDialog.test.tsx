import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { BuyItem } from "./BuyItem";
import { OtherItemsDialog } from "./OtherItemsDialog";

jest.mock("react-i18next", () => ({ useTranslation: () => ({ t: (key: string) => key }) }));
jest.mock("./BuyItem", () => ({ BuyItem: jest.fn(() => null) }));

const item = (itemType: string) => ({ itemType, itemKey: itemType.toLowerCase(), price: 1, bp: 0 });

beforeEach(() => jest.clearAllMocks());

test("passes only general goods to BuyItem and keeps its standard payment flow", () => {
  const goods = ["CONTAINER", "EQUIPMENT"].map(item);
  const excluded = ["MELEE_WEAPON", "THROWING_WEAPON", "PROJECTILE_WEAPON", "RANGED_WEAPON",
    "SHIELD", "ARMOR", "COIN", "POTION", "PROJECTILE", "UNKNOWN"].map(item);
  const onClose = jest.fn();
  render(<OtherItemsDialog catalogue={[...excluded, ...goods]} onClose={onClose} />);
  const props = jest.mocked(BuyItem).mock.calls[0][0];
  expect(props.availableItems).toEqual(goods);
  expect(props.onPurchase).toBeUndefined();
  expect(props.onConfirm).toBe(onClose);
});

test("an empty catalogue can be dismissed without mounting checkout", async () => {
  const onClose = jest.fn();
  render(<OtherItemsDialog catalogue={[]} onClose={onClose} />);
  expect(screen.getByText("buy.EQUIPMENT.empty")).toBeInTheDocument();
  expect(BuyItem).not.toHaveBeenCalled();
  await userEvent.click(screen.getByRole("button", { name: "form.cancel.button" }));
  expect(onClose).toHaveBeenCalledTimes(1);
});
