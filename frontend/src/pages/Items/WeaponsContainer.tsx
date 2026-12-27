import { isWeaponOrShield, itemTranslationKeys } from "./itemTranslation";
import { IconButton, Table, TableBody, TableCell, TableHead, TableRow } from "@mui/material";
import { StyledTable } from "../../components/shared/Table.styled";
import Stack from "@mui/material/Stack";
import AddIcon from "@mui/icons-material/Add";
import React, { useContext, useState } from "react";
import Modal from "@mui/material/Modal";
import classes from "./WeaponsContainer.module.css";
import { CharacterItem, Item } from "../../types/item";
import { CharacterState } from "../../types/character-state";
import { useTranslation } from "react-i18next";
import CharacterContext from "../Character/CharacterContext";
import { showSuccessSnackbar, showWarningSnackbar } from "../../utils/DODSnackbars";
import { RemoveCircleOutlined } from "@mui/icons-material";
import { Change, createChange } from "../../types/change";
import { useChangeService } from "../../services/change.service";
import { BuyItem } from "./BuyItem";
import { useItemService } from "../../services/item.service";
import useCharacterItems from "./useCharacterItems";

export const WeaponsContainer = () => {

    const { t } = useTranslation(["char", "items"]);
    const { getAllItems } = useItemService();
    const [weapons, setWeapons] = useState<Item[]>([]);
    const [open, setOpen] = useState(false);
    const { doCharacterChange } = useChangeService();
    const charContext = useContext(CharacterContext);
    const items = useCharacterItems(charContext?.currentCharacter);
    if (!charContext || !charContext.currentCharacter) {
      throw new Error("SkillContainer must be rendered within an ActivateCharContext.Provider");
    }

    const { currentCharacter, fetchCharHandler } = charContext;

    const removeWeaponHandler = (charItem: CharacterItem) => () => {
      const changePostData: Change = createChange("REMOVE_ITEM_INIT_COMPLETE", "Remove item", charItem.item.itemKey, charItem.itemName);
      doCharacterChange(currentCharacter, changePostData)
      .then(() => {
        if (currentCharacter.id !== undefined) {
          fetchCharHandler(currentCharacter.id).then(() => showSuccessSnackbar("Removed Weapon! "));
        }
      })
      .catch((e) => showWarningSnackbar((e as Error).message));
    };

    const hasCurrency = ["gold", "silver", "copper"].some(currency =>
        (currentCharacter.items?.[currency]?.quantity ?? 0) > 0);
    const canBuy: boolean = currentCharacter.state === CharacterState.INIT_COMPLETE && hasCurrency;
    const canSell: boolean = (currentCharacter.state === CharacterState.INIT_COMPLETE);

    const handleOpen = async () => {
      try {
        const catalogue: Item[] = await getAllItems();
        setWeapons(catalogue.filter(isWeaponOrShield));
        setOpen(true);
      } catch (error) {
        showWarningSnackbar((error as Error).message);
      }
    };
    const handleClose = () => setOpen(false);

    const weaponRange = (item: Item) => {
      if (item.bowCast != null) return `${item.bowCast} m`;
      if (item.itemType !== "THROWING_WEAPON") return null;
      const range = item.maxThrowDistance != null && item.maxThrowDistance >= 0
        ? item.maxThrowDistance
        : `${t(`char:detail.baseTraits.${item.rangeTrait}`)} × ${item.rangeMultiplier}`;
      return t("items:weaponStats.squares", { range });
    };

    const itemRows = () => {
      const result: React.JSX.Element[] = [];
      items.forEach((charItem) => {
        if (!isWeaponOrShield(charItem.item)) return;
        result.push(<TableRow key={charItem.itemName} data-weapon-key={charItem.item.itemKey}>
          <TableCell height={12}>{t(itemTranslationKeys(charItem.item))}</TableCell>
          <TableCell></TableCell>
          <TableCell>{charItem.item.damage ?? (charItem.item.itemType === "SHIELD" ? null : t("items:weaponStats.special"))}</TableCell>
          <TableCell>{charItem.item.length}</TableCell>
          <TableCell>{charItem.item.bp === -1 ? "–" : charItem.item.bp}</TableCell>
          <TableCell></TableCell>
          <TableCell>{weaponRange(charItem.item)}</TableCell>
          <TableCell>{charItem.item.weight}</TableCell>
          { canSell && (<TableCell><RemoveCircleOutlined data-action="sell" fontSize={"small"} color={"error"} onClick={removeWeaponHandler(charItem)} /></TableCell>)}
        </TableRow>);
      });
      return result;
    };

    return (
      <>
        <Stack direction="row-reverse">
          {canBuy && (
            <IconButton edge="start" aria-label="Buy Weapon/Shield" onClick={handleOpen} title={t("char:detail.weapons.addText")}>
              <AddIcon />
            </IconButton>
          )}
        </Stack>
        <StyledTable>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell sx={{ fontWeight: "bold" }}>{t("char:detail.weapons.header.item")}</TableCell>
                <TableCell sx={{ fontWeight: "bold" }}>{t("char:detail.weapons.header.fv")}</TableCell>
                <TableCell sx={{ fontWeight: "bold" }}>{t("char:detail.weapons.header.damage")}</TableCell>
                <TableCell sx={{ fontWeight: "bold" }}>{t("char:detail.weapons.header.wLength")}</TableCell>
                <TableCell sx={{ fontWeight: "bold" }}>{t("char:detail.weapons.header.breakPoints")}</TableCell>
                <TableCell sx={{ fontWeight: "bold" }}>{t("char:detail.weapons.header.absorption")}</TableCell>
                <TableCell sx={{ fontWeight: "bold" }}>{t("char:detail.weapons.header.range")}</TableCell>
                <TableCell sx={{ fontWeight: "bold" }}>{t("char:detail.weapons.header.weight")}</TableCell>
                {canSell && (
                  <TableCell />
                )}
              </TableRow>
            </TableHead>
            <TableBody>
              {itemRows()}
            </TableBody>
          </Table>
        </StyledTable>
          <Modal
              open={open}
              onClose={handleClose}
              aria-labelledby="modal-modal-title"
              aria-describedby="modal-modal-description"
              style={{display: "flex", alignItems: "center", justifyContent: "center"}}
          >
              <div>
                  <div className={classes.backdrop} onClick={handleClose}></div>
                  <div className={classes.modal}>
                      <header className={classes.header}>
                          <h2>{t("char:detail.weapons.addForm.header")}</h2>
                      </header>
                      <div className={classes.content}>
                          <BuyItem itemType="MELEE_WEAPON" availableItems={weapons} onConfirm={handleClose} t={t}/>
                      </div>
                      <footer className={classes.actions}>
                      </footer>
                  </div>
              </div>
          </Modal>
      </>
    );
    }
;
