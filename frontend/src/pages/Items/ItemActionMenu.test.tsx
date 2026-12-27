import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { ItemActionMenu } from "./ItemActionMenu";

jest.mock("react-i18next", () => ({ useTranslation: () => ({ t: (key: string) => key }) }));

test("selecting a dose identifies the owned stack and excludes targeted healing", async () => {
  const user = userEvent.setup();
  const select = jest.fn();
  const { rerender } = render(
    <ItemActionMenu itemKey="gul.mennon" itemName="dose-2" label="Sunmend" onSelect={select} />
  );
  await user.click(screen.getByRole("button"));
  await user.click(screen.getByRole("menuitem", { name: "actions.consume" }));
  expect(select).toHaveBeenCalledWith({ itemName: "dose-2", action: "CONSUME" });
  rerender(<ItemActionMenu itemKey="solvern.skaermhat" itemName="dose-3" label="Moonveil" onSelect={select} />);
  await user.click(screen.getByRole("button"));
  expect(screen.queryByRole("menuitem", { name: "actions.consume" })).toBeNull();
  expect(screen.getByRole("menuitem", { name: "actions.give" })).toHaveAttribute("aria-disabled", "true");
  await user.click(screen.getByRole("menuitem", { name: "actions.drop" }));
  expect(select).toHaveBeenLastCalledWith({ itemName: "dose-3", action: "DROP" });
});
