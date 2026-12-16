import { useCallback, useEffect, useState } from "react";
import axios from "axios";
import type { themes as bundledThemes } from "../../public/themes.json";

type GameTheme = (typeof bundledThemes)[number];

declare module "styled-components" {
  export interface DefaultTheme {
    name: string;
    colors: GameTheme["colors"];
    images: GameTheme["images"];
  }
}

export const useTheme = () => {
  const [themes, setThemes] = useState<GameTheme[]>([]);
  const [currentTheme, setCurrentTheme] = useState<GameTheme>();
  const setActiveTheme = useCallback((themeName: string) => {
    const theme = themes.find(({ name }) => name === themeName);
    if (!theme) {
      throw new Error(`Requested theme ${themeName} could not be found.`);
    }
    setCurrentTheme(theme);
  }, [themes]);

  useEffect(() => {
    axios.get<{ themes: GameTheme[] }>(new URL("themes.json", document.baseURI).href)
      .then(({ data }) => {
        setThemes(data.themes);
        setCurrentTheme(data.themes[0]);
      })
      .catch(() => {
        throw new Error("Could not fetch themes.");
      });
  }, []);

  return { currentTheme, setActiveTheme };
};
