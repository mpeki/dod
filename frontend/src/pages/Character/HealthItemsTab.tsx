import { BodyContainer } from "./BodyContainer";
import { WeaponsContainer } from "../Items/WeaponsContainer";
import { ItemsContainer } from "../Items/ItemsContainer";
import { FundsContainer } from "../Items/FundsContainer";
import { Paper } from "@mui/material";
import { Masonry } from "@mui/lab";
import { Character } from "../../types/character";
import useCharacterItems from "../Items/useCharacterItems";

export const HealthItemsTab = ({ character }: { character: Character }) => {
  const items = useCharacterItems(character);
  return (
    <Masonry columns={{ xs: 1, md: 2 }} spacing={1} sx={{ "& > .MuiPaper-root": { overflowX: "auto" } }}>
      <Paper elevation={3}>
        <BodyContainer parts={character.bodyParts} items={items}/>
      </Paper>
      <Paper elevation={3} >
        <WeaponsContainer />
      </Paper>
      <Paper elevation={3}>
        {character.items && (
          <FundsContainer character={character} />
        )}
      </Paper>
      <Paper elevation={3}>
        <ItemsContainer />
      </Paper>
    </Masonry>
  );
};
