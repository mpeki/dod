import classes from "./CreateCharacterForm.module.css";
import useCharacterService from "../../services/character.service";
import {useForm} from "react-hook-form";
import {useCallback, useContext, useEffect, useState} from "react";
import {Character} from "../../types/character";
import {useRaceService} from "../../services/race.service";
import {Race} from "../../types/race";
import {showWarningSnackbar} from "../../utils/DODSnackbars";
import {
  Box,
  Button,
  Checkbox,
  FormControl,
  FormControlLabel,
  FormGroup,
  IconButton,
  InputAdornment,
  InputLabel,
  MenuItem,
  Select,
  TextField,
  Tooltip,
} from "@mui/material";
import CasinoIcon from "@mui/icons-material/Casino";
import {AxiosContext} from "../../services/axios/AxiosContext";
import {useTranslation} from "react-i18next";
import { nameByRace } from 'fantasy-name-generator';

interface IProps {
  fetchCharactersHandler: any;
  onConfirm: any;
}

interface FormData {
  characterName: string;
  raceName: string;
  ageGroup: string;
  hero: boolean;

}

export const CreateCharacterForm = ({ fetchCharactersHandler, onConfirm }: IProps) => {

  const { createCharacter } = useCharacterService();
  const api = useContext(AxiosContext);
  const { getRaces } = useRaceService();
  const { t } = useTranslation(["char", "races"]);


  const { getValues, register, formState: { errors }, handleSubmit, reset, watch, setValue } = useForm<FormData>();
  const [races, setRaces] = useState<Race[]>([]);

  const [professions, setProfessions] = useState<{ name: string; skills: string[] }[]>([]);
  const [profession, setProfession] = useState("");
  useEffect(() => {
    let active = true;
    api.get<{ name: string; skills: string[] }[]>("/profession").then(({ data }) => {
      if (active) setProfessions(data);
    }).catch(() => {
      if (active) showWarningSnackbar(t("new.profession.loadError"));
    });
    return () => { active = false; };
  }, [api, t]);

  const selectedRace = watch("raceName");

  useEffect(() => {
    const cachedRaces = localStorage.getItem("races");
    if (cachedRaces !== null) {
      setRaces(JSON.parse(cachedRaces));
      return;
    }
    let active = true;
    getRaces().then((loadedRaces: Race[]) => {
      localStorage.setItem("races", JSON.stringify(loadedRaces));
      if (active) setRaces(loadedRaces);
    }).catch((e) => {
      if (active) showWarningSnackbar((e as Error).message);
    });
    return () => { active = false; };
  }, [getRaces]);

  const submitHandler = useCallback(async () => {
    const charPostData: Character = {
      id: undefined,
      name: getValues("characterName"),
      ageGroup: getValues("ageGroup"),
      race: { name: getValues("raceName") },
      profession: profession || undefined,
      hero: getValues("hero")
    };
    try {
      const character = await createCharacter(charPostData);
      localStorage.setItem(`${character.id}_startCap`, JSON.stringify(character.items.silver.quantity || 0));
    } catch (e) {
      showWarningSnackbar((e as Error).message);
      return;
    }
    fetchCharactersHandler();
    reset();
    setProfession("");
    onConfirm();
  }, [createCharacter, fetchCharactersHandler, getValues, onConfirm, profession, reset]);

  const handleGenerateName = useCallback(() => {
    if (!selectedRace) return;

    const raceKey = selectedRace.toLowerCase();
    const gender = Math.random() < 0.5 ? "male" : "female";

    const result = nameByRace(raceKey, {
      gender,
      allowMultipleNames: true,
    });
    const generated =
      typeof result === "string"
        ? result
        : (nameByRace("human", { gender }) as string);

    setValue("characterName", generated, {
      shouldValidate: true,
      shouldDirty: true,
    });
  }, [selectedRace, setValue]);

  const onSubmit = handleSubmit(submitHandler);
  const ageGroups = [{ key: 1, value: "YOUNG" }, { key: 2, value: "MATURE" }, { key: 3, value: "OLD" }];
  return (
    <form onSubmit={onSubmit}>
      <Box
        sx={{
          display: "grid",
          gridTemplateColumns: {
            xs: "minmax(0, 1fr)",
            sm: "repeat(2, minmax(0, 1fr))",
          },
          columnGap: 3,
          rowGap: 4,
          p: 2,
          alignItems: "center",
        }}
      >
        <Box sx={{ gridColumn: "1 / -1" }}>
          <TextField
            fullWidth
            placeholder={t("new.name.label")}
            {...register("characterName", { required: true })}
            autoFocus
            variant="standard"
            slotProps={{
              input: {
                endAdornment: (
                  <InputAdornment position="end">
                    <Tooltip
                      title={
                        selectedRace
                          ? t("new.name.generate", "Generate name")
                          : t("new.race.selectFirst", "Select a race first")
                      }
                    >
                      <span>
                        <IconButton
                          onClick={handleGenerateName}
                          disabled={!selectedRace}
                          edge="end"
                          size="small"
                          aria-label="generate character name"
                        >
                          <CasinoIcon />
                        </IconButton>
                      </span>
                    </Tooltip>
                  </InputAdornment>
                ),
              },
            }}
          />
          {errors.characterName?.type === "required" && (
            <div className="error">{t("errors.name.missing")}</div>
          )}
        </Box>
        <FormControl fullWidth variant="standard" sx={{ minWidth: 0 }}>
          <InputLabel id="create-character-age-label">
            {t("detail.info.age.title")}
          </InputLabel>
          <Select
            {...register("ageGroup")}
            id="create-character-age"
            labelId="create-character-age-label"
            defaultValue="MATURE"
          >
            {ageGroups.map((ageGroup) => (
              <MenuItem key={ageGroup.key} value={ageGroup.value}>
                {t(`detail.info.age.${ageGroup.value}`)}
              </MenuItem>
            ))}
          </Select>
        </FormControl>
        <FormControl fullWidth variant="standard" sx={{ minWidth: 0 }}>
          <InputLabel id="create-character-race-label">
            {t("new.race.label")}
          </InputLabel>
          <Select {...register("raceName", { required: true })} id="create-character-race"
                  labelId="create-character-race-label" defaultValue="" disabled={races.length === 0}>
            {races.map((race) => (
              <MenuItem key={race.name} value={race.name}>
                {t(`races:${race.name}`)}
              </MenuItem>
            ))}
          </Select>
          {errors.raceName?.type === "required" && (
            <div className="error">{t("errors.race.missing")}</div>
          )}
        </FormControl>
        <FormControl fullWidth variant="standard" sx={{ gridColumn: "1 / -1" }}>
          <InputLabel id="create-character-profession-label" shrink>{t("new.profession.label")}</InputLabel>
          <Select id="create-character-profession" labelId="create-character-profession-label"
                  displayEmpty value={profession} onChange={(event) => setProfession(event.target.value)}>
            <MenuItem value="">{t("new.profession.none")}</MenuItem>
            {professions.map(({ name }) => (
              <MenuItem key={name} value={name}>{t(`professions.${name}`, { defaultValue: name })}</MenuItem>
            ))}
          </Select>
        </FormControl>
        <FormGroup sx={{ gridColumn: "1 / -1" }}>
          <FormControlLabel
            {...register("hero")}
            control={<Checkbox />}
            label={t("new.hero.label")}
            labelPlacement="end"
            sx={{ ml: 0, justifySelf: "start" }}
          />
        </FormGroup>
      </Box>
      <footer className={classes.actions}>
        <Box sx={{ display: "flex", gap: 1, p: 2 }}>
          <Button type="submit" variant="contained" color="success">
            {t("new.button.ok")}
          </Button>
          <Button color="secondary" onClick={onConfirm}>
            {t("new.button.cancel")}
          </Button>
        </Box>
      </footer>
    </form>
  );
};
