import React, { FC, ReactNode, useCallback, useState } from "react";
import { Button, Dialog, DialogActions, DialogContent, DialogContentText, DialogTitle } from "@mui/material";
import { Change, createChange } from "../../types/change";
import CharacterContext from "./CharacterContext";
import { useChangeService } from "../../services/change.service";
import useCharacterService from "../../services/character.service";
import { Character } from "../../types/character";
import { showSuccessSnackbar, showWarningSnackbar } from "../../utils/DODSnackbars";
import { ApiError } from "../../services/axios/axiosErrorHandler";
import { useTranslation } from "react-i18next";

type CharacterContextProviderProps = {
  children: ReactNode;
};

export const CharacterContextProvider: FC<CharacterContextProviderProps> = ({ children }) => {

  const { doChange } = useChangeService();
  const { getCharacters, getCharacter, deleteCharacter } = useCharacterService();
  const [characters, setCharacters] = useState<Character[]>([]);
  const [currentCharacter, setCurrentCharacter] = useState<Character>();
  const [errorCode, setErrorCode] = useState<number>(0);
  const [pendingActivation, setPendingActivation] = useState<{
    characterId: string;
    resolve: (activated: boolean) => void;
  }>();
  const { t } = useTranslation("char");

  const fetchAllCharsHandler = useCallback(async () => {
    await getCharacters()
    .then(characters => setCharacters(prevChars => characters))
    .catch((e) => {
      if (e instanceof ApiError) {
        console.log(e.messageKey, e.errorCode, e.message);
        setErrorCode(e.errorCode);
        showWarningSnackbar(e.messageKey);
      } else {
        setErrorCode(666);
        showWarningSnackbar("unknown.error");
      }
    });
  }, [getCharacters]);

  const fetchCharHandler = useCallback(async (characterId: string) => {
    try {
      const character = await getCharacter(characterId);
      setCurrentCharacter(character);
    } catch (e) {
      if (e instanceof ApiError) {
        console.log(e.messageKey, e.errorCode, e.message);
        setErrorCode(e.errorCode);
        showWarningSnackbar(e.messageKey);
      } else {
        setErrorCode(666);
        showWarningSnackbar("unknown.error");
      }
    }
  }, [getCharacter]);


  const activateCharHandler = useCallback((characterId: string) => new Promise<boolean>((resolve) => {
    setPendingActivation({ characterId, resolve });
  }), []);

  const confirmActivationHandler = async () => {
    if (!pendingActivation) return;
    const activation = pendingActivation;
    setPendingActivation(undefined);
    const changeData: Change = createChange("CHARACTER_READY_TO_PLAY",
      "Character {character.id} is ready to play",
      "READY_TO_PLAY",
      0);
    try {
      const change = await doChange(activation.characterId, changeData);
      if (change.status === "APPROVED") {
        showSuccessSnackbar("Character activated successfully: " + change.statusLabel);
        await fetchAllCharsHandler();
        activation.resolve(true);
      } else {
        showWarningSnackbar(change.statusLabel);
        activation.resolve(false);
      }
    } catch (e) {
      showWarningSnackbar((e as Error).message);
      activation.resolve(false);
    }
  };

  const cancelActivationHandler = () => {
    pendingActivation?.resolve(false);
    setPendingActivation(undefined);
  };

  const deleteCharHandler = useCallback(async (characterId: string) => {
    if (characterId != null) {
      await deleteCharacter(characterId)
      .then(() => {
        localStorage.removeItem(`${characterId}_startCap`);
        fetchAllCharsHandler();
      })
      .catch((e) => showWarningSnackbar((e as Error).message));
    }
  }, [deleteCharacter, fetchAllCharsHandler]);


  return (
    <CharacterContext.Provider
      value={{ activateCharHandler, fetchCharHandler, fetchAllCharsHandler, deleteCharHandler, currentCharacter, characters, errorCode }}>
      {children}
      <Dialog open={pendingActivation !== undefined} onClose={cancelActivationHandler}>
        <DialogTitle>{t("activation.confirmTitle")}</DialogTitle>
        <DialogContent>
          <DialogContentText>{t("activation.confirmMessage")}</DialogContentText>
        </DialogContent>
        <DialogActions>
          <Button onClick={cancelActivationHandler}>{t("activation.cancel")}</Button>
          <Button onClick={confirmActivationHandler} variant="contained" color="success" autoFocus>
            {t("activation.confirm")}
          </Button>
        </DialogActions>
      </Dialog>
    </CharacterContext.Provider>
  );
};
