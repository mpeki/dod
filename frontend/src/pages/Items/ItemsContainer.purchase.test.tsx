import { themes } from "../../../public/themes.json";
import { ThemeProvider } from "styled-components";
import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import type { AxiosInstance } from "axios";
import CharacterContext from "../Character/CharacterContext";
import { AxiosContext } from "../../services/axios/AxiosContext";
import { Character } from "../../types/character";
import { ItemsContainer } from "./ItemsContainer";

jest.mock("react-i18next", () => ({
  useTranslation: () => ({ t: (key: string | string[]) => Array.isArray(key) ? key[0] : key })
}));
jest.mock("../../utils/DODSnackbars", () => ({
  showSuccessSnackbar: jest.fn(), showWarningSnackbar: jest.fn()
}));

jest.mock("./BuyItem", () => ({ BuyItem: ({ availableItems, onConfirm }: any) =>
  <button onClick={onConfirm}>{availableItems.map((i: any) => i.itemKey).join(",")}</button>
}));

test("the inventory add button loads goods, excludes potions and can close checkout", async () => {
  const get = jest.fn().mockResolvedValue({ data: [
    { itemKey: "torch", itemType: "EQUIPMENT" },
    { itemKey: "small.backpack", itemType: "CONTAINER" },
    { itemKey: "gul.mennon", itemType: "POTION" }
  ] });
  const refresh = jest.fn();
  const character = { id: "buyer", state: "INIT_COMPLETE", items: {} } as Character;
  render(<AxiosContext.Provider value={{ get } as unknown as AxiosInstance}>
    <CharacterContext.Provider value={{ currentCharacter: character, characters: [character], errorCode: 0,
      fetchCharHandler: refresh, fetchAllCharsHandler: refresh, activateCharHandler: refresh, deleteCharHandler: refresh }}>
      <ThemeProvider theme={themes[0]}><ItemsContainer /></ThemeProvider>
    </CharacterContext.Provider>
  </AxiosContext.Provider>);
  await userEvent.click(screen.getByRole("button", { name: "add item" }));
  expect(get).toHaveBeenCalledWith("/items");
  await userEvent.click(await screen.findByRole("button", { name: "torch,small.backpack" }));
  await waitFor(() => expect(screen.queryByRole("dialog")).not.toBeInTheDocument());
});
