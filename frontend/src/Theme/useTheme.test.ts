import { act, renderHook, waitFor } from "@testing-library/react";
import axios from "axios";
import { themes } from "../../public/themes.json";
import { useTheme } from "./useTheme";

beforeEach(() => {
  jest.spyOn(axios, "get").mockResolvedValue({ data: { themes } });
});

afterEach(() => jest.restoreAllMocks());

it("starts with the first configured theme", async () => {
  const { result } = renderHook(useTheme);
  await waitFor(() => expect(result.current.currentTheme?.name).toBe(themes[0].name));
});

it("applies the dark theme", async () => {
  const { result } = renderHook(useTheme);
  await waitFor(() => expect(result.current.currentTheme).toBeDefined());
  act(() => result.current.setActiveTheme("dark"));
  expect(result.current.currentTheme?.name).toBe("dark");
});

it("rejects an unknown theme", async () => {
  const { result } = renderHook(useTheme);
  await waitFor(() => expect(result.current.currentTheme).toBeDefined());
  expect(() => result.current.setActiveTheme("non-existent")).toThrow("could not be found");
});
