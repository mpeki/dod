import { render, screen } from "@testing-library/react";
import { CharacterOverview } from "./CharacterOverview";
import CharacterContext from "./CharacterContext";
import { Character } from "../../types/character";

jest.mock("react-router-dom", () => ({ useNavigate: () => jest.fn() }));
jest.mock("react-oidc-context", () => ({ useAuth: () => ({ isAuthenticated: true }) }));
jest.mock("react-i18next", () => ({ useTranslation: () => ({ t: (key: string) => key }) }));
jest.mock("../../img/new_character.png", () => "image");
jest.mock("./AddCharacter", () => ({ AddCharacter: () => null }));
jest.mock("./CharacterCard", () => ({
  CharacterCard: ({ character }: { character: Character }) => <div data-testid="character-card">{character.name}</div>
}));
jest.mock("./EmptyCharacterCard", () => ({ EmptyCharacterCard: () => <div data-testid="empty-card" /> }));
jest.mock("../Error/ErrorMain", () => ({ ErrorMain: () => null }));

test.each([0, 9, 10, 11, 20])("renders all %i characters without crashing", (count) => {
  const characters: Character[] = Array.from({ length: count }, (_, index) => ({
    id: String(index), name: `Character ${index}`, race: { name: "human" }, ageGroup: "MATURE", hero: false
  }));
  render(
    <CharacterContext.Provider value={{
      characters, currentCharacter: undefined, errorCode: 0,
      activateCharHandler: jest.fn(), fetchAllCharsHandler: jest.fn().mockResolvedValue(undefined),
      fetchCharHandler: jest.fn(), deleteCharHandler: jest.fn()
    }}>
      <CharacterOverview />
    </CharacterContext.Provider>
  );
  expect(screen.getByText("master.title")).toBeVisible();
  expect(screen.queryAllByTestId("character-card")).toHaveLength(count);
  expect(screen.queryAllByTestId("empty-card")).toHaveLength(Math.max(0, 10 - count));
});
