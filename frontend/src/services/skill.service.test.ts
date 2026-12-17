import { renderHook } from "@testing-library/react";
import axios from "axios";
import { useSkillService } from "./skill.service";

afterEach(() => jest.restoreAllMocks());

it("gets all skills", async () => {
  const skills = [{ id: "1" }];
  const get = jest.spyOn(axios, "get").mockResolvedValue({ data: skills });
  const { result } = renderHook(useSkillService);
  await expect(result.current.getAllSkills()).resolves.toEqual(skills);
  expect(get).toHaveBeenCalledWith("/skill");
});
