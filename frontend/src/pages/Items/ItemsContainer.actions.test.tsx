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

test("cancelling a drop sends nothing, confirming addresses the selected stack and refreshes the character", async () => {
  const post = jest.fn().mockResolvedValue({ data: { itemName: "dose", remainingQuantity: 0, restoredKp: 0 } });
  const refresh = jest.fn().mockResolvedValue(undefined);
  const character = {
    id: "buyer", name: "Buyer", state: "READY_TO_PLAY",
    items: { dose: { itemName: "dose", quantity: 1, currentWeight: 0.1,
      item: { itemKey: "gul.mennon", itemType: "POTION", weight: 0.1 } } }
  } as unknown as Character;
  const confirm = jest.spyOn(window, "confirm").mockReturnValueOnce(false).mockReturnValueOnce(true);
  render(
    <AxiosContext.Provider value={{ post } as unknown as AxiosInstance}>
      <CharacterContext.Provider value={{
        currentCharacter: character, characters: [character], errorCode: 0,
        fetchCharHandler: refresh, fetchAllCharsHandler: refresh,
        activateCharHandler: jest.fn(), deleteCharHandler: refresh
      }}>
        <ThemeProvider theme={themes[0]}><ItemsContainer /></ThemeProvider>
      </CharacterContext.Provider>
    </AxiosContext.Provider>
  );
  const user = userEvent.setup();
  await user.click(await screen.findByRole("button", { name: "actions.menu" }));
  await user.click(screen.getByRole("menuitem", { name: "actions.drop" }));
  expect(post).not.toHaveBeenCalled();
  await user.click(screen.getByRole("button", { name: "actions.menu" }));
  await user.click(await screen.findByRole("menuitem", { name: "actions.drop" }));
  await waitFor(() => expect(post).toHaveBeenCalledWith(
    "/char/buyer/items/actions", { itemName: "dose", action: "DROP" }
  ));
  await waitFor(() => expect(refresh).toHaveBeenCalledWith("buyer"));
  confirm.mockRestore();
});
