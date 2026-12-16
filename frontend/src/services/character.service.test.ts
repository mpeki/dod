import { renderHook } from "@testing-library/react";
import axios from "axios";
import useCharacterService from "./character.service";
import { Character } from "../types/character";

const character: Character = {
  id: "1",
  name: "vokan fagerhård",
  race: { id: "1", name: "human", motherTongue: "common" },
  ageGroup: "MATURE",
  hero: true,
};

afterEach(() => jest.restoreAllMocks());

describe("Character Service", () => {
  it("gets all characters", async () => {
    const get = jest.spyOn(axios, "get").mockResolvedValue({ data: [character] });
    const { result } = renderHook(useCharacterService);
    await expect(result.current.getCharacters()).resolves.toEqual([character]);
    expect(get).toHaveBeenCalledWith("/char");
  });

  it("gets a character by id", async () => {
    const data = { ...character, skills: {} };
    const get = jest.spyOn(axios, "get").mockResolvedValue({ data });
    const { result } = renderHook(useCharacterService);
    await expect(result.current.getCharacter("1")).resolves.toEqual(data);
    expect(get).toHaveBeenCalledWith("/char/1");
  });

  it("creates a character", async () => {
    const data = { ...character, name: "Børge Blåtand" };
    const post = jest.spyOn(axios, "post").mockResolvedValue({ data });
    const { result } = renderHook(useCharacterService);
    await expect(result.current.createCharacter(data)).resolves.toEqual(data);
    expect(post).toHaveBeenCalledWith("/char", data);
  });

  it("finds a character by name", async () => {
    const data = { ...character, id: "2", name: "Hansi Hinterseer" };
    const get = jest.spyOn(axios, "get").mockResolvedValue({ data: [data] });
    const { result } = renderHook(useCharacterService);
    await expect(result.current.getCharactersByName(data.name)).resolves.toEqual([data]);
    expect(get).toHaveBeenCalledWith("/char/name/Hansi Hinterseer");
  });
});
