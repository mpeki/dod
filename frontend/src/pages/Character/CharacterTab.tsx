import { BaseTraitList } from "../../components/BaseTraits/BaseTraitList";
import { CharacterInfo } from "../../components/Character/CharacterInfo";
import { SkillContainer } from "../Skill/SkillContainer";
import { HeroStats } from "../../components/Character/HeroStats";
import { SanityStats } from "../../components/Character/SanityStats";
import { MovementStats } from "../../components/Character/MovementStats";
import Stack from "@mui/material/Stack";
import { ReputationStats } from "../../components/Character/ReputationStats";
import { Paper, Divider } from "@mui/material";
import { Masonry } from "@mui/lab";
import type { ComponentProps } from "react";

export const CharacterTab = ({ character, username, changeHandler }: ComponentProps<typeof CharacterInfo>) => {
  return (
    <Masonry columns={{ xs: 1, md: 2 }} spacing={1}>
      <Paper elevation={3}>
        <BaseTraitList baseTraits={character.baseTraits} />
      </Paper>
      <Paper elevation={3}>
        <CharacterInfo character={character} username={username}
                       changeHandler={changeHandler} />
      </Paper>
      <Paper>
        <SkillContainer character={character} skills={character.skills} />
      </Paper>
      <Paper elevation={3}>
        <Stack direction="row" sx={{ flexWrap: "wrap" }}>
          <SanityStats character={character} />
          {character.hero && (
            <>
              <Divider orientation="vertical" flexItem />
              <ReputationStats character={character} />
              <Divider orientation="vertical" flexItem />
              <HeroStats character={character} />
            </>
          )}
          <Divider orientation="vertical" flexItem />
          <MovementStats character={character} />
        </Stack>
      </Paper>
    </Masonry>
  );
};
