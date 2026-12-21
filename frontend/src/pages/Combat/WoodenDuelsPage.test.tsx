import { render, screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { AxiosInstance } from "axios";
import { PropsWithChildren } from "react";
import { AxiosContext } from "../../services/axios/AxiosContext";
import { Character } from "../../types/character";
import CharacterContext from "../Character/CharacterContext";
import { DuelsPage } from "./DuelsPage";

jest.mock("react-router-dom", () => ({
  Link: ({ to, children }: PropsWithChildren<{ to: string }>) => <a href={to}>{children}</a>
}));
jest.mock("react-oidc-context", () => ({
  useAuth: () => ({ user: { profile: { sub: "player" } } })
}));
jest.mock("react-i18next", () => ({ useTranslation: () => ({ t: (key: string) => key }) }));

test("wooden weapons filter conditions and preserve valid selections", async () => {
  const user = userEvent.setup();
  const characters = [
    { id: "one", name: "Runa" }, { id: "two", name: "Ivar" }
  ] as Character[];
  const eligible = characters.map(({ id }) => ({ id, weapon: "dagger", ineligibleReason: null }));
  const get = jest.fn().mockResolvedValue({ data: eligible });
  const post = jest.fn().mockRejectedValueOnce(new Error("Connection lost")).mockResolvedValueOnce({
    data: {
      reference: "duel", winCondition: "FIRST_BLOOD", winnerId: "one", reason: "FIRST_BLOOD", turnCount: 1,
      scores: { one: 1, two: 0 }, events: [],
      fighters: [
        { id: "one", name: "Runa", state: "READY_TO_PLAY", hp: 10, maxHP: 10, wounds: [], lostWeapons: [] },
        { id: "two", name: "Ivar", state: "DEAD", hp: -10, maxHP: 10, wounds: [], lostWeapons: [] }
      ]
    }
  });
  const fetchAllCharsHandler = jest.fn().mockResolvedValue(undefined);
  sessionStorage.clear();
  render(
    <AxiosContext.Provider value={{ get, post } as unknown as AxiosInstance}>
      <CharacterContext.Provider value={{
        characters, fetchAllCharsHandler, errorCode: 0, currentCharacter: undefined,
        fetchCharHandler: jest.fn(), activateCharHandler: jest.fn(), deleteCharHandler: jest.fn()
      }}>
        <DuelsPage />
      </CharacterContext.Provider>
    </AxiosContext.Provider>
  );
  await waitFor(() => expect(get).toHaveBeenCalled());
  const checkbox = screen.getByRole("checkbox", { name: "woodenWeapons" });
  expect(checkbox).not.toBeChecked();
  expect(screen.getAllByRole("radio")).toHaveLength(4);
  await user.click(screen.getByRole("radio", { name: /modes.FIRST_BLOOD.label/ }));
  await user.click(checkbox);
  expect(screen.getAllByRole("radio")).toHaveLength(2);
  expect(screen.getByRole("radio", { name: /modes.THREE_STRIKES.label/ })).toBeChecked();
  await user.click(screen.getByRole("radio", { name: /modes.FIRST_STRIKE.label/ }));
  await user.click(checkbox);
  expect(screen.getAllByRole("radio")).toHaveLength(4);
  expect(screen.getByRole("radio", { name: /modes.FIRST_STRIKE.label/ })).toBeChecked();
  await user.click(checkbox);
  expect(screen.getByRole("radio", { name: /modes.FIRST_STRIKE.label/ })).toBeChecked();
});
