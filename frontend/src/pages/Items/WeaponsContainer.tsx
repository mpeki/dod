import { itemTranslationKeys } from "./itemTranslation";
import { Box, IconButton, Paper, Table, TableBody, TableCell, TableHead, TableRow, Typography } from "@mui/material";
import { StyledTable } from "../../components/shared/Table.styled";
import Stack from "@mui/material/Stack";
import AddIcon from "@mui/icons-material/Add";
import React, { useCallback, useContext, useEffect, useState } from "react";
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
import {BuyItem} from "./BuyItem";
import { getValueOfTrait } from "../../utils/CharacterHelper";
import { WeaponAndShieldFilters } from "./WeaponAndShieldFilters";

export const WeaponsContainer = () => {

    const { t } = useTranslation(["char", "items"]);
    const [items, setItems] = useState<Map<string, CharacterItem>>(new Map());
    const [open, setOpen] = useState(false);
    const [changeData, setChangeData] = useState<Change>(createChange());
    const { doCharacterChange } = useChangeService();
    const charContext = useContext(CharacterContext);
    if (!charContext || !charContext.currentCharacter) {
      throw new Error("SkillContainer must be rendered within an ActivateCharContext.Provider");
    }

    const { currentCharacter, fetchCharHandler } = charContext;

    if (currentCharacter == null) {
      showWarningSnackbar("No character selected!");
    }

    const removeWeaponHandler = (charItem: CharacterItem) => ( event: React.MouseEvent<SVGSVGElement>) => {
      if (!currentCharacter) {
        showWarningSnackbar("Character is not defined");
        return;
      }
      const changePostData: Change = createChange("REMOVE_ITEM_INIT_COMPLETE", "Remove item", charItem.item.itemKey, charItem.itemName);
      doCharacterChange(currentCharacter, changePostData)
      .then(() => {
        if (currentCharacter.id !== undefined) {
          fetchCharHandler(currentCharacter.id).then((character) => showSuccessSnackbar("Removed Weapon! "));
        }
      })
      .catch((e) => showWarningSnackbar((e as Error).message))
      .finally(() => {
        setChangeData(createChange());
      });
    };


    useEffect(() => {
      let itemJSON = localStorage.getItem("items");
      if (itemJSON !== null && currentCharacter && currentCharacter.items) {
        const items: Item[] = JSON.parse(itemJSON);
        const itemsMap = new Map(items.map((item) => [item.itemKey, item]));
        const charItems: Map<string, CharacterItem> = new Map(Object.entries(currentCharacter.items));

        // Iterate through each charItem in charItems
        charItems.forEach((charItem, key) => {
          // Look up the corresponding item from itemsMap using the itemKey from charItem.item
          const matchingItem = itemsMap.get(charItem.item.itemKey);
          if (matchingItem) {
            // Assign the matching item to charItem.item
            charItem.item = matchingItem;
          }
        });

        setItems(charItems);
      }
    }, [currentCharacter]);

    if (currentCharacter == null) {
      return <></>;
    }

    const hasCurrency = ["gold", "silver", "copper"].some(currency =>
        (currentCharacter.items?.[currency]?.quantity ?? 0) > 0);
    const canBuy: boolean = currentCharacter.state === CharacterState.INIT_COMPLETE && hasCurrency;
    const canSell: boolean = (currentCharacter.state === CharacterState.INIT_COMPLETE);

    const handleOpen = () => setOpen(true);
    const handleClose = () => setOpen(false);

    const itemRows = () => {
      const result: React.JSX.Element[] = [];
      items.forEach((charItem, key) => {
        if (charItem.item.itemType !== "MELEE_WEAPON" && charItem.item.itemType !== "RANGED_WEAPON" && charItem.item.itemType !== "SHIELD") return;
        result.push(<TableRow key={charItem.itemName} data-weapon-key={charItem.item.itemKey}>
          <TableCell height={12}>{t(itemTranslationKeys(charItem.item))}</TableCell>
          <TableCell></TableCell>
          <TableCell>{charItem.item.damage}</TableCell>
          <TableCell>{charItem.item.length}</TableCell>
          <TableCell>{charItem.item.bp}</TableCell>
          <TableCell></TableCell>
          <TableCell>{charItem.item.bowCast}</TableCell>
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
                          <BuyItem itemType={"MELEE_WEAPON"} onConfirm={handleClose} filtersComponent={WeaponAndShieldFilters} t={t}/>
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
