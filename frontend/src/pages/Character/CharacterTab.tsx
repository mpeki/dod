import { BaseTraitList } from "../../components/BaseTraits/BaseTraitList";
import { CharacterInfo } from "../../components/Character/CharacterInfo";
import { SkillContainer } from "../Skill/SkillContainer";
import { HeroStats } from "../../components/Character/HeroStats";
import { SanityStats } from "../../components/Character/SanityStats";
import { MovementStats } from "../../components/Character/MovementStats";
import Stack from "@mui/material/Stack";
import { ReputationStats } from "../../components/Character/ReputationStats";
import { Box, Paper, Divider } from "@mui/material";
import type { ComponentProps } from "react";

export const CharacterTab = ({ character, username, changeHandler }: ComponentProps<typeof CharacterInfo>) => {
  return (
    <Box sx={{
      display: "grid",
      gridTemplateColumns: { xs: "minmax(0, 1fr)", md: "repeat(2, minmax(0, 1fr))" },
      alignItems: "start",
      gap: 1
    }}>
      <Stack spacing={1}>
        <Paper elevation={3}>
          <CharacterInfo character={character} username={username}
                         changeHandler={changeHandler} />
        </Paper>
        <Paper elevation={3}>
          <BaseTraitList baseTraits={character.baseTraits} />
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
      </Stack>
      <Paper>
        <SkillContainer character={character} skills={character.skills} />
      </Paper>
    </Box>
  );
};
