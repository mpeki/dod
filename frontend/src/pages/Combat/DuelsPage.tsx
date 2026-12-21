import { useContext, useEffect, useRef, useState } from "react";
import { useAuth } from "react-oidc-context";
import { Link } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { isAxiosError } from "axios";
import {
  Alert, Box, Button, Checkbox, Dialog, DialogActions, DialogContent, DialogTitle, FormControl, FormControlLabel,
  FormLabel, LinearProgress, MenuItem, Radio, RadioGroup, Stack, TextField, Typography
} from "@mui/material";
import CharacterContext from "../Character/CharacterContext";
import { AxiosContext } from "../../services/axios/AxiosContext";

const endpoint = "/combat/duels/internal";
const conditions = ["FIRST_STRIKE", "THREE_STRIKES", "FIRST_BLOOD", "TO_THE_DEATH"] as const;
type Condition = typeof conditions[number];
type DuelRequest = { fighterOneId: string; fighterTwoId: string; winCondition: Condition; woodenWeapons?: boolean };
type PendingDuel = { key: string; request: DuelRequest };
type FighterOption = { id: string; weapon: string | null; ineligibleReason: string | null };
type SkillCheck = { grade: string; points: number };
type DuelResult = {
  reference: string;
  woodenWeapons: boolean;
  winCondition: Condition;
  winnerId: string | null;
  reason: string;
  turnCount: number;
  scores: Record<string, number>;
  fighters: {
    id: string; name: string; state: string; hp: number; maxHP: number; lostWeapons: string[];
    wounds: { bodyPart: string; hp: number; maxHP: number; percentLeft: number }[];
  }[];
  events: {
    turn: number; type: string; actorId: string; targetId: string | null;
    bodyPart: string | null; damage: number | null; itemName: string | null;
    attackCheck?: SkillCheck | null; blockCheck?: SkillCheck | null;
  }[];
};

function newRequestKey() {
  const bytes = crypto.getRandomValues(new Uint8Array(16));
  bytes[6] = (bytes[6] & 15) | 64;
  bytes[8] = (bytes[8] & 63) | 128;
  const hex = Array.from(bytes, byte => byte.toString(16).padStart(2, "0")).join("");
  return [hex.slice(0, 8), hex.slice(8, 12), hex.slice(12, 16), hex.slice(16, 20), hex.slice(20)].join("-");
}

function readPending(storageKey: string): PendingDuel | null {
  try {
    return JSON.parse(sessionStorage.getItem(storageKey) ?? "null");
  } catch {
    return null;
  }
}

export function DuelsPage() {
  const { user } = useAuth();
  const storageKey = `internal-duel:${user?.profile.sub}`;
  return <InternalDuel key={storageKey} storageKey={storageKey} />;
}

function InternalDuel({ storageKey }: { storageKey: string }) {
  const { t } = useTranslation(["duels", "items"]);
  const api = useContext(AxiosContext);
  const roster = useContext(CharacterContext);
  const fetchRoster = roster?.fetchAllCharsHandler;
  const [pending, setPending] = useState(() => readPending(storageKey));
  const [one, setOne] = useState(pending?.request.fighterOneId ?? "");
  const [two, setTwo] = useState(pending?.request.fighterTwoId ?? "");
  const [condition, setCondition] = useState<Condition>(pending?.request.winCondition ?? "THREE_STRIKES");
  const [woodenWeapons, setWoodenWeapons] = useState(pending?.request.woodenWeapons ?? false);
  const [options, setOptions] = useState<FighterOption[] | null>(null);
  const [loadError, setLoadError] = useState(false);
  const [error, setError] = useState<string>();
  const [confirm, setConfirm] = useState(false);
  const [running, setRunning] = useState(false);
  const inFlight = useRef(false);
  const mounted = useRef(false);
  useEffect(() => {
    mounted.current = true;
    return () => { mounted.current = false; };
  }, []);
  const [result, setResult] = useState<DuelResult>();
  const [reload, setReload] = useState(0);

  useEffect(() => {
    const controller = new AbortController();
    setLoadError(false);
    Promise.all([
      fetchRoster?.(),
      api.get<FighterOption[]>(`${endpoint}/fighters`, { signal: controller.signal })
    ])
      .then(([, { data }]) => {
        if (!controller.signal.aborted) setOptions(data);
      })
      .catch(() => {
        if (!controller.signal.aborted) setLoadError(true);
      });
    return () => controller.abort();
  }, [api, fetchRoster, reload]);

  const characters = roster?.characters ?? [];
  const optionFor = (id?: string) => options?.find(option => option.id === id);
  const eligible = (id?: string) => {
    const option = optionFor(id);
    return option != null && option.ineligibleReason == null;
  };
  const names = new Map(characters.map(character => [character.id, character.name]));
  result?.fighters.forEach(fighter => names.set(fighter.id, fighter.name));
  const nameOf = (id: string | null) => id ? (names.get(id) ?? id) : "";
  const weaponName = (key: string) => t(`items:melee_weapon.${key}`, { defaultValue: key });

  const describeCheck = (id: string | null, check?: SkillCheck | null) => {
    if (!check || !["SUCCESS", "MASTERFUL", "PERFECT"].includes(check.grade)) return "";
    const grade = t("checkGrade", { name: nameOf(id), grade: t(`grades.${check.grade}`) });
    const reward = check.points > 0 ? t("checkPoints", { count: check.points }) : "";
    return ` · ${grade}${reward}`;
  };

  async function submit(attempt: PendingDuel) {
    if (inFlight.current) return;
    inFlight.current = true;
    setConfirm(false);
    setRunning(true);
    setError(undefined);
    setPending(attempt);
    try {
      sessionStorage.setItem(storageKey, JSON.stringify(attempt));
    } catch {
      // The current page can still retry using its in-memory request key.
    }
    let definitive = false;
    try {
      const { data } = await api.post<DuelResult>(endpoint, attempt.request, {
        headers: { "Idempotency-Key": attempt.key },
        timeout: 30000
      });
      setResult(data);
      definitive = true;
    } catch (cause) {
      const response = isAxiosError<{ code?: string }>(cause) ? cause.response : undefined;
      const status = response?.status ?? 0;
      const busy = response?.data?.code === "DUEL_BUSY";
      definitive = status >= 400 && status < 500 && !busy && status !== 408 && status !== 429;
      setError(busy ? "busy" : definitive ? "rejected" : "uncertain");
    } finally {
      if (definitive && mounted.current) {
        setPending(null);
        try {
          sessionStorage.removeItem(storageKey);
        } catch {
          // Storage may be disabled.
        }
      }
      setOptions(null);
      setReload(value => value + 1);
      inFlight.current = false;
      setRunning(false);
    }
  }

  const canStart = Boolean(one && two && one !== two && eligible(one) && eligible(two) && !pending && !running);
  const picker = (label: string, value: string, opponent: string, change: (id: string) => void) => {
    const character = characters.find(entry => entry.id === value);
    const weapon = optionFor(value)?.weapon;
    const total = character?.bodyParts?.TOTAL;
    return (
      <Stack spacing={1} sx={{ flex: 1, minWidth: 0 }}>
        <TextField select label={label} value={character ? value : ""} onChange={event => change(event.target.value)}
          disabled={running || !!pending || !!result || !options} fullWidth>
          <MenuItem value="">{t("choose")}</MenuItem>
          {characters.filter(entry => entry.id && entry.id !== opponent).map(entry => {
            const reason = optionFor(entry.id)?.ineligibleReason;
            return <MenuItem key={entry.id} value={entry.id} disabled={!eligible(entry.id)}>
              {entry.name}{reason && ` · ${t(`eligibility.${reason}`, { defaultValue: t("eligibility.NOT_READY") })}`}
            </MenuItem>;
          })}
        </TextField>
        {character && <Typography variant="body2">
          {total && t("hp", { hp: total.currentHP, maxHP: total.maxHP })}
          {weapon && ` · ${weaponName(weapon)}`}
        </Typography>}
      </Stack>
    );
  };

  return (
    <Stack spacing={3} sx={{ p: { xs: 2, sm: 4 } }}>
      <Box><Button component={Link} to="/combat">{t("back")}</Button></Box>
      <Typography variant="h4" component="h1">{t("title")}</Typography>
      {!options && !loadError && <LinearProgress aria-label={t("loading")} />}
      {loadError && <Alert severity="error" action={
        <Button onClick={() => setReload(value => value + 1)}>{t("retry")}</Button>
      }>{t("errors.roster")}</Alert>}
      {options && options.filter(option => !option.ineligibleReason).length < 2 && (
        <Alert severity="info" action={<Button component={Link} to="/characters">{t("characters")}</Button>}>
          {t("fewerThanTwo")}
        </Alert>
      )}
      <Stack direction={{ xs: "column", sm: "row" }} spacing={2} sx={{ alignItems: { sm: "flex-start" } }}>
        {picker(t("fighterOne"), one, two, setOne)}
        <Typography sx={{ pt: { sm: 2 }, alignSelf: { xs: "center", sm: "auto" } }}>VS</Typography>
        {picker(t("fighterTwo"), two, one, setTwo)}
      </Stack>
      <FormControlLabel disabled={running || !!pending || !!result}
        control={<Checkbox checked={woodenWeapons} onChange={event => {
          setWoodenWeapons(event.target.checked);
          if (event.target.checked && condition !== "FIRST_STRIKE" && condition !== "THREE_STRIKES") {
            setCondition("THREE_STRIKES");
          }
        }} />} label={t("woodenWeapons")} />
      {woodenWeapons && <Typography>{t("woodenDescription")}</Typography>}
      <FormControl disabled={running || !!pending || !!result}>
        <FormLabel id="duel-condition">{t("condition")}</FormLabel>
        <RadioGroup aria-labelledby="duel-condition" value={condition}
          onChange={event => setCondition(event.target.value as Condition)}>
          {conditions.filter(mode => !woodenWeapons || mode === "FIRST_STRIKE" || mode === "THREE_STRIKES").map(mode => <FormControlLabel key={mode} value={mode} control={<Radio />} label={
            <Box>
              <Typography>{t(`modes.${mode}.label`)}</Typography>
              <Typography variant="body2" color="text.secondary">{t(`modes.${mode}.description`)}</Typography>
            </Box>
          } />)}
        </RadioGroup>
      </FormControl>
      <Alert severity="warning">{t("warning")}</Alert>
      {running && <Alert severity="info">{t("running")}</Alert>}
      {error && <Alert severity="error">{t(`errors.${error}`)}</Alert>}
      {!running && pending && <Box><Button variant="contained" onClick={() => void submit(pending)}>
        {t("recover")}
      </Button></Box>}
      {!pending && !result && <Box>
        <Button variant="contained" disabled={!canStart} onClick={() => setConfirm(true)}>{t("start")}</Button>
      </Box>}
      {result && !running && <Stack spacing={2} component="section" aria-label={t("result")}>
        <Alert severity={result.winnerId ? "success" : "info"}>
          {result.winnerId ? t("winner", { name: nameOf(result.winnerId) }) : t("draw")}
          {" · "}{t(`reasons.${result.reason}`)}{" · "}{t("turns", { count: result.turnCount })}
        </Alert>
        {result.woodenWeapons && <Typography>{t("woodenWeapons")}</Typography>}
        <Stack direction={{ xs: "column", sm: "row" }} spacing={2}>
          {result.fighters.map(fighter => <Stack key={fighter.id} spacing={0.75}
            sx={{ flex: 1, border: 1, borderColor: "divider", borderRadius: 1, p: 2 }}>
            <Typography component="h2" variant="h6">{fighter.name}</Typography>
            <Typography>{t(`eligibility.${fighter.state}`)} · {t("hp", fighter)}</Typography>
            {result.winCondition === "THREE_STRIKES" && <Typography>
              {t("score", { count: result.scores[fighter.id] })}
            </Typography>}
            {fighter.wounds.map(wound => <Typography key={wound.bodyPart} variant="body2">
              {t(`parts.${wound.bodyPart}`)} · {t("hp", wound)}
              {wound.percentLeft < 100 && ` · ${t("limb", { percent: wound.percentLeft })}`}
            </Typography>)}
            {fighter.lostWeapons.map((weapon, index) => <Typography key={index} variant="body2">
              {t("lost", { weapon: weaponName(weapon) })}
            </Typography>)}
          </Stack>)}
        </Stack>
        <Box component="details">
          <Typography component="summary" sx={{ cursor: "pointer" }}>{t("log")}</Typography>
          <Box component="ol" sx={{ maxHeight: 240, overflowY: "auto" }}>
            {result.events.map((event, index) => <Typography key={index} component="li" variant="body2">
              {t("logTurn", { turn: event.turn })}{" "}
              {t(`events.${event.type}`, { name: nameOf(event.actorId), target: nameOf(event.targetId),
                damage: event.damage, part: event.bodyPart ? t(`parts.${event.bodyPart}`) : "" })}
              {describeCheck(event.actorId, event.attackCheck)}
              {describeCheck(event.targetId, event.blockCheck)}
            </Typography>)}
          </Box>
        </Box>
        <Stack direction="row" spacing={1}>
          <Button disabled={!!pending} onClick={() => { setResult(undefined); setOne(""); setTwo(""); }}>
            {t("change")}
          </Button>
          <Button variant="contained" disabled={!canStart}
            onClick={() => setConfirm(true)}>{t("rematch")}</Button>
        </Stack>
      </Stack>}
      <Dialog open={confirm} onClose={() => setConfirm(false)} aria-labelledby="duel-confirm">
        <DialogTitle id="duel-confirm">{t("confirm")}</DialogTitle>
        <DialogContent>
          <Typography sx={{ mb: 2 }}>{nameOf(one)} · VS · {nameOf(two)} — {t(`modes.${condition}.label`)}</Typography>
          {woodenWeapons && <Typography>{t("woodenWeapons")}</Typography>}
          <Alert severity="warning">{t("warning")}</Alert>
        </DialogContent>
        <DialogActions>
          <Button autoFocus onClick={() => setConfirm(false)}>{t("cancel")}</Button>
          <Button color="error" variant="contained" disabled={!canStart} onClick={() => void submit({
            key: newRequestKey(), request: { fighterOneId: one, fighterTwoId: two, winCondition: condition, ...(woodenWeapons ? { woodenWeapons: true } : {}) }
          })}>{t("start")}</Button>
        </DialogActions>
      </Dialog>
    </Stack>
  );
}
