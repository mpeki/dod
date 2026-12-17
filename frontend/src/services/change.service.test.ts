import { renderHook } from "@testing-library/react";
import axios from "axios";
import { createChange } from "../types/change";
import { useChangeService } from "./change.service";

afterEach(() => jest.restoreAllMocks());

it("posts a skill purchase for the character", async () => {
  const change = createChange("", "", "", 10);
  const post = jest.spyOn(axios, "post").mockResolvedValue({ data: change });
  const { result } = renderHook(useChangeService);
  await expect(result.current.doChange("2", change)).resolves.toEqual(change);
  expect(post).toHaveBeenCalledWith("/change/char/2", change);
});
