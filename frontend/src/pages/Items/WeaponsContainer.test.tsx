import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import type { AxiosInstance } from "axios";
import { ThemeProvider } from "styled-components";
import { createInstance } from "i18next";
import { I18nextProvider } from "react-i18next";
import items from "../../../public/locales/en/items.json";
import char from "../../../public/locales/en/char.json";
import { themes } from "../../../public/themes.json";
import { AxiosContext } from "../../services/axios/AxiosContext";
import type { Character } from "../../types/character";
import CharacterContext from "../Character/CharacterContext";
import { WeaponsContainer } from "./WeaponsContainer";

jest.mock("./WeaponsContainer.module.css", () => ({}));
test("the weapon picker includes all three weapon types and excludes ammunition", async () => {
  const i18n = createInstance();
  await i18n.init({ lng: "en", resources: { en: { items, char } } });
  const get = jest.fn().mockResolvedValue({ data: [
    { itemKey: "katana", itemType: "MELEE_WEAPON", price: 600 },
    { itemKey: "sling", itemType: "PROJECTILE_WEAPON", price: 12 },
    { itemKey: "bola", itemType: "THROWING_WEAPON", price: 5 },
    { itemKey: "arrow", itemType: "PROJECTILE", price: 12 }
  ] });
  const character = {
    id: "buyer", state: "INIT_COMPLETE", items: {
      silver: { quantity: 50, item: { itemKey: "silver", itemType: "COIN" } },
      sling: { itemName: "sling", item: { itemKey: "sling", itemType: "PROJECTILE_WEAPON", bowCast: 90, damage: "1t6" } },
      lasso: { itemName: "lasso", item: { itemKey: "lasso", itemType: "THROWING_WEAPON", maxThrowDistance: 7 } }
    }
  } as unknown as Character;
  render(
    <AxiosContext.Provider value={{ get } as unknown as AxiosInstance}>
      <CharacterContext.Provider value={{
        currentCharacter: character, characters: [character], errorCode: 0,
        fetchCharHandler: jest.fn(), fetchAllCharsHandler: jest.fn(),
        activateCharHandler: jest.fn(), deleteCharHandler: jest.fn()
      }}>
        <ThemeProvider theme={themes[0]}>
          <I18nextProvider i18n={i18n}><WeaponsContainer /></I18nextProvider>
        </ThemeProvider>
      </CharacterContext.Provider>
    </AxiosContext.Provider>
  );
  expect(await screen.findByText("90 m")).toBeVisible();
  expect(screen.getByText("7 squares")).toBeVisible();
  expect(screen.getByText("Special")).toBeVisible();
  const user = userEvent.setup();
  await user.click(screen.getByRole("button", { name: "Buy Weapon/Shield" }));
  expect(get).toHaveBeenCalledWith("/items");
  await user.click(await screen.findByRole("combobox"));
  const options = await screen.findAllByRole("option");
  expect(options).toHaveLength(3);
  for (const name of [/Katana/, /Sling/, /Bola/]) {
    expect(screen.getByRole("option", { name })).toBeVisible();
  }
});
