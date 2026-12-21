import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { AxiosInstance } from "axios";
import { AxiosContext } from "../../services/axios/AxiosContext";
import { CreateCharacterForm } from "./CreateCharacterForm";

jest.mock("./CreateCharacterForm.module.css", () => ({}));
jest.mock("react-i18next", () => {
  const t = (key: string) => key;
  return { useTranslation: () => ({ t }) };
});

test("loads professions and includes the selected profession in character creation", async () => {
  localStorage.clear();
  const user = userEvent.setup();
  const get = jest.fn(async (url: string) => ({
    data: url === "/profession" ? [{ name: "hunter", skills: ["tracking"] }] : [{ name: "human" }]
  }));
  const post = jest.fn().mockResolvedValue({
    data: { id: "one", items: { silver: { quantity: 0 } } }
  });
  render(
    <AxiosContext.Provider value={{ get, post } as unknown as AxiosInstance}>
      <CreateCharacterForm fetchCharactersHandler={jest.fn()} onConfirm={jest.fn()} />
    </AxiosContext.Provider>
  );

  await user.type(screen.getByPlaceholderText("new.name.label"), "Runa");
  await waitFor(() => expect(screen.getByRole("combobox", { name: "new.race.label" })).not.toHaveAttribute("aria-disabled"));
  await user.click(screen.getByRole("combobox", { name: "new.race.label" }));
  await user.click(screen.getByRole("option", { name: "races:human" }));
  await user.click(screen.getByRole("combobox", { name: "new.profession.label" }));
  await user.click(await screen.findByRole("option", { name: "professions.hunter" }));
  await user.click(screen.getByRole("button", { name: "new.button.ok" }));
  await waitFor(() => expect(post).toHaveBeenCalledWith(
    "/char", expect.objectContaining({ name: "Runa", profession: "hunter" })
  ));
});
