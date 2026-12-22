import { render, screen } from "@testing-library/react";
import { BodyContainer } from "./BodyContainer";
import CharacterContext from "./CharacterContext";
import { PrintCharacterBody } from "./print/pageTwo/PrintCharacterBody";

jest.mock("../../components/shared/List.styled", () => ({ StyledList: "div" }));
jest.mock("../../components/shared/Table.styled", () => ({ StyledTable: "div" }));
jest.mock("./AddCharacter.module.css", () => ({}));
jest.mock("react-i18next", () => ({ useTranslation: () => ({ t: (key: string) => key }) }));
jest.mock("../Items/BuyItem", () => ({ BuyItem: () => null }));

test.each([14, 0, -2])("shows current total HP %i alongside maximum HP on both sheets", currentHP => {
  const parts = { TOTAL: { currentHP, maxHP: 20 } };
  render(
    <CharacterContext.Provider value={{
      currentCharacter: { name: "Runa", race: { name: "human" }, hero: false, ageGroup: "MATURE", bodyParts: parts }, characters: [], errorCode: 0,
      activateCharHandler: jest.fn(), fetchCharHandler: jest.fn(),
      fetchAllCharsHandler: jest.fn(), deleteCharHandler: jest.fn()
    }}>
      <BodyContainer parts={parts} items={new Map()} />
      <PrintCharacterBody parts={parts} />
    </CharacterContext.Provider>
  );
  expect(screen.getAllByText(`${currentHP} / 20`)).toHaveLength(2);
});
