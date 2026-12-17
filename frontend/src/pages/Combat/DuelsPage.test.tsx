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

test("confirms a duel, recovers a lost response with the same key and disables an ineligible rematch", async () => {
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
  expect(screen.getByRole("button", { name: "start" })).toBeDisabled();
  await screen.findByRole("combobox", { name: "fighterOne" });
  await user.click(screen.getByRole("combobox", { name: "fighterOne" }));
  await user.click(await screen.findByRole("option", { name: "Runa" }));
  await user.click(screen.getByRole("combobox", { name: "fighterTwo" }));
  expect(screen.queryByRole("option", { name: "Runa" })).toBeNull();
  await user.click(screen.getByRole("option", { name: "Ivar" }));
  await user.click(screen.getByText("modes.FIRST_BLOOD.label"));
  await user.click(screen.getByRole("button", { name: "start" }));
  const dialog = within(screen.getByRole("dialog"));
  expect(dialog.getByText("warning")).toBeInTheDocument();
  await user.click(dialog.getByRole("button", { name: "cancel" }));
  await waitFor(() => expect(screen.queryByRole("dialog", { hidden: true })).not.toBeInTheDocument());
  expect(post).not.toHaveBeenCalled();

  await user.click(screen.getByRole("button", { name: "start" }));
  await user.click(within(screen.getByRole("dialog")).getByRole("button", { name: "start" }));
  const recover = await screen.findByRole("button", { name: "recover" });
  const key = post.mock.calls[0][2].headers["Idempotency-Key"];
  expect(post.mock.calls[0][1]).toEqual({
    fighterOneId: "one", fighterTwoId: "two", winCondition: "FIRST_BLOOD"
  });
  get.mockResolvedValue({
    data: [eligible[0], { ...eligible[1], weapon: null, ineligibleReason: "DEAD" }]
  });
  await user.click(recover);
  expect(post).toHaveBeenCalledTimes(2);
  expect(post.mock.calls[1][2].headers["Idempotency-Key"]).toBe(key);
  expect(await screen.findByText("eligibility.DEAD", { exact: false })).toBeInTheDocument();
  expect(screen.getByRole("button", { name: "rematch" })).toBeDisabled();
});
