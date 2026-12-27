import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { PropsWithChildren } from "react";
import type { AxiosInstance } from "axios";
import { AxiosContext } from "../../services/axios/AxiosContext";
import CharacterContext from "../Character/CharacterContext";
import { Character } from "../../types/character";
import { AlchemistPage } from "./AlchemistPage";

jest.mock("../../img/the_alchemist.png", () => "alchemist.png");
jest.mock("react-router-dom", () => ({ Link: ({ children }: PropsWithChildren) => <a>{children}</a> }));
jest.mock("react-i18next", () => ({ useTranslation: () => ({
  t: (key: string | string[]) => Array.isArray(key) ? key[0] : key
}) }));

test("the image precedes the shared BuyItem form and checkout uses the selected buyer and merchant stock", async () => {
  const user = userEvent.setup();
  const offers = [
    { itemKey: "gul.mennon", price: 12, quantity: 2 },
    { itemKey: "solvern.skaermhat", price: 25, quantity: 0 }
  ];
  const get = jest.fn().mockResolvedValue({ data: offers.map(offer => ({ ...offer, quantity: 0 })) })
    .mockResolvedValueOnce({ data: offers });
  const post = jest.fn().mockResolvedValue({ data: undefined });
  const refresh = jest.fn().mockResolvedValue(undefined);
  const buyer = { id: "buyer", name: "Buyer", state: "INCAPACITATED", items: {} } as unknown as Character;
  const { container } = render(
    <AxiosContext.Provider value={{ get, post } as unknown as AxiosInstance}>
      <CharacterContext.Provider value={{
        currentCharacter: { ...buyer, id: "other" }, characters: [buyer], errorCode: 0,
        fetchAllCharsHandler: refresh, fetchCharHandler: refresh, activateCharHandler: jest.fn(), deleteCharHandler: refresh
      }}>
        <AlchemistPage />
      </CharacterContext.Provider>
    </AxiosContext.Provider>
  );
  expect(container.querySelector("img")!.compareDocumentPosition(screen.getByText("alchemist.title"))
    & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy();
  await user.click(screen.getByRole("combobox", { name: "alchemist.buyer" }));
  await user.click(await screen.findByRole("option", { name: "Buyer" }));
  await user.click(await screen.findByRole("combobox", { name: "alchemist.selectPotion" }));
  expect(screen.queryByRole("option", { name: /solvern/ })).toBeNull();
  await user.click(screen.getByRole("option", { name: /gul.mennon/ }));
  await user.click(screen.getByRole("button", { name: "alchemist.buy" }));
  await waitFor(() => expect(post).toHaveBeenCalledWith("/alchemist/trades", {
    buyerId: "buyer", itemKey: "gul.mennon"
  }));
  await waitFor(() => expect(screen.queryByRole("button", { name: "alchemist.buy" })).toBeNull());
  expect(get.mock.calls.every(([url]) => url === "/alchemist/offers")).toBe(true);
});
