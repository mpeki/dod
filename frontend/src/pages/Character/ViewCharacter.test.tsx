import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import CharacterContext from "./CharacterContext";
import { ViewCharacter } from "./ViewCharacter";

jest.mock("react-router-dom", () => ({ useParams: () => ({charId: "one"}) }));
jest.mock("react-oidc-context", () => ({ useAuth: () => ({}) }));
jest.mock("react-i18next", () => ({ useTranslation: () => ({t: (key: string) => key}) }));
jest.mock("../../services/change.service", () => ({ useChangeService: () => ({}) }));
jest.mock("../Error/ErrorMain", () => ({ ErrorMain: () => null }));
jest.mock("@mui/lab", () => ({ Masonry: "section" }));
jest.mock("../../components/shared/List.styled", () => ({ StyledList: "div" }));
jest.mock("../../components/BaseTraits/BaseTraitList", () => ({ BaseTraitList: () => "Traits" }));
jest.mock("../../components/Character/CharacterInfo", () => ({ CharacterInfo: () => "Info" }));
jest.mock("../Skill/SkillContainer", () => ({ SkillContainer: () => "Skills" }));
jest.mock("./BodyContainer", () => ({ BodyContainer: () => "Body" }));
jest.mock("../Items/FundsContainer", () => ({ FundsContainer: () => "Funds" }));
jest.mock("../Items/WeaponsContainer", () => ({ WeaponsContainer: () => "Weapons" }));
jest.mock("../Items/ItemsContainer", () => ({ ItemsContainer: () => "Inventory" }));

test("switches sheet panels and retains the selection across character updates", async () => {
  const user = userEvent.setup();
  const context = {
    characters: [], errorCode: 0, activateCharHandler: jest.fn(), fetchAllCharsHandler: jest.fn(),
    deleteCharHandler: jest.fn(), fetchCharHandler: jest.fn().mockResolvedValue(undefined)
  };
  const sheet = (hero: boolean) => (
    <CharacterContext.Provider value={{ ...context, currentCharacter: {
      id: "one", name: "Runa", hero, race: { name: "human" }, ageGroup: "old", items: {}
    } }}>
      <ViewCharacter />
    </CharacterContext.Provider>
  );
  const { rerender } = render(sheet(false));
  const panel = () => screen.getByRole("tabpanel");
  expect(panel()).toHaveAccessibleName("sheet.character");
  expect(panel()).toHaveTextContent("Skills");
  expect(panel()).not.toHaveTextContent("Hero Points");
  await user.click(screen.getByRole("tab", {name: "sheet.healthItems"}));
  expect(panel()).toHaveTextContent("Weapons");
  rerender(sheet(true));
  expect(panel()).toHaveAccessibleName("sheet.healthItems");
  expect(panel()).toHaveTextContent("Funds");
  await user.click(screen.getByRole("tab", {name: "sheet.character"}));
  expect(panel()).toHaveTextContent("Hero Points");
  expect(context.fetchCharHandler).toHaveBeenCalledTimes(1);
});
