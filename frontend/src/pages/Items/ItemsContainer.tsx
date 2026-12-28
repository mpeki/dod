import { OtherItemsDialog } from "./OtherItemsDialog";
import { useItemService } from "../../services/item.service";
import type { Item } from "../../types/item";
import { isAxiosError } from "axios";
import { ItemActionRequest, useItemActionService } from "../../services/itemAction.service";
import { ItemActionMenu } from "./ItemActionMenu";
import { inventoryWeight } from "./inventoryWeight";
import { itemTranslationKeys } from "./itemTranslation";
import {Grid, IconButton, List, ListItem, ListItemText, Table, TableBody, TableCell, TableHead, TableRow} from "@mui/material";
import {StyledTable} from "../../components/shared/Table.styled";
import AddIcon from "@mui/icons-material/Add";
import Stack from '@mui/material/Stack';
import {StyledList} from "../../components/shared/List.styled";
import {BaseTraitValue} from "../../types/character";
import useCharacterItems from "./useCharacterItems";
import {useTranslation} from "react-i18next";
import {RemoveCircleOutlined} from "@mui/icons-material";
import React, {useContext, useEffect, useState} from "react";
import {CharacterItem} from "../../types/item";
import {showSuccessSnackbar, showWarningSnackbar} from "../../utils/DODSnackbars";
import {Change, createChange} from "../../types/change";
import {useChangeService} from "../../services/change.service";
import CharacterContext from "../Character/CharacterContext";

export const ItemsContainer = () => {

    const {t} = useTranslation("items");
    const { getAllItems } = useItemService();
    const [catalogue, setCatalogue] = useState<Item[] | null>(null);
    const [loading, setLoading] = useState(false);
    const performAction = useItemActionService();
    const [busy, setBusy] = useState(false);
    const {doCharacterChange} = useChangeService();
    const charContext = useContext(CharacterContext);
    if (!charContext || !charContext.currentCharacter) {
        throw new Error("SkillContainer must be rendered within an ActivateCharContext.Provider");
    }
    const [changeData, setChangeData] = useState<Change>(createChange());

    const {currentCharacter, fetchCharHandler} = charContext;
    useEffect(() => { setCatalogue(null); }, [currentCharacter.id]);
    const baseTraitMap: Map<string, BaseTraitValue> = currentCharacter.baseTraits ? new Map(Object.entries(currentCharacter.baseTraits)) : new Map();
    const items = useCharacterItems(currentCharacter);

    const handleAction = async (request: ItemActionRequest) => {
        if (!currentCharacter.id || busy) return;
        const stack = currentCharacter.items?.[request.itemName];
        if (!stack) return;
        if (request.action === "DROP" && !window.confirm(t("actions.confirmDrop", {
            item: t(itemTranslationKeys(stack.item)), count: 1
        }))) return;
        setBusy(true);
        try {
            const result = await performAction(currentCharacter.id, request);
            showSuccessSnackbar(t(request.action === "DROP" ? "actions.dropped" : "actions.consumed", { count: result.restoredKp }));
            await Promise.all([fetchCharHandler(currentCharacter.id), charContext.fetchAllCharsHandler()])
                .catch(() => showWarningSnackbar(t("actions.refreshFailed")));
        } catch (error) {
            if (isAxiosError(error) && error.response?.status === 409) {
                await fetchCharHandler(currentCharacter.id).catch(() => undefined);
            }
            showWarningSnackbar(t("actions.failed"));
        } finally { setBusy(false); }
    };

    const weightCarried = currentCharacter.weightCarried || 0;
    const ratioCarried = (weightCarried) / (baseTraitMap.get("STRENGTH")?.currentValue || 1);
    const color = ratioCarried <= 0.8 ? 'green' : ratioCarried > 0.8 && ratioCarried < 1 ? 'orange' : 'red';

    const removeItemHandler = (charItem: CharacterItem) => (event: React.MouseEvent<SVGSVGElement>) => {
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
    const itemRows = function (): any[] {
        const result: React.JSX.Element[] = [];
        items.forEach((charItem, key) => {
            if (charItem.item.itemType === "COIN") return;
            const itemName = t(itemTranslationKeys(charItem.item));

            result.push(<TableRow key={key}>
                    <TableCell height={12}>{itemName}</TableCell>
                    <TableCell align="right">{charItem.quantity ?? 1}</TableCell>
                    <TableCell align="right">{inventoryWeight(charItem)}</TableCell>
                    <TableCell align="right">
                        {currentCharacter.state === "INIT_COMPLETE" && (
                            <RemoveCircleOutlined fontSize="small" color="error" onClick={removeItemHandler(charItem)} />
                        )}
                        { (currentCharacter.state === "READY_TO_PLAY" || currentCharacter.state === "INCAPACITATED") && (
                            <ItemActionMenu itemName={key} itemKey={charItem.item.itemKey} label={itemName} busy={busy || charItem.quantity === 0} onSelect={request => void handleAction(request)} />
                        )}
                    </TableCell>
                </TableRow>
            );
        });
        return result;
    };


    return (
        <>
            {catalogue && <OtherItemsDialog key={currentCharacter.id} catalogue={catalogue} onClose={() => setCatalogue(null)} />}
            <Stack direction="row-reverse">
                <IconButton edge="start" aria-label="add item" disabled={loading || busy ||
                    !["INIT_COMPLETE", "READY_TO_PLAY"].includes(currentCharacter.state ?? "")}
                    onClick={async () => {
                      setLoading(true);
                      try {
                        const result = await getAllItems();
                        if (!Array.isArray(result)) throw new Error(t("buy.EQUIPMENT.failed"));
                        setCatalogue(result);
                      } catch (error) { showWarningSnackbar((error as Error).message); }
                      finally { setLoading(false); }
                    }}>
                    <AddIcon/>
                </IconButton>
            </Stack>
            <Grid container direction={"row"}>
                <Grid sx={{ justifyContent: "left" }}>
                    <List dense={true}>
                        <StyledList>
                            <ListItem dense={true}>
                                <ListItemText primary="Total Weight Carried (Capacity)"
                                              secondary={`${weightCarried.toFixed(2)} BEP (${baseTraitMap.get("STRENGTH")?.currentValue} BEP)` || "N/A"}
                                              slotProps={{ secondary: { color } }}/>
                            </ListItem>
                        </StyledList>
                    </List>
                </Grid>
            </Grid>
            <StyledTable>
                <Table sx={{
                    "&& .MuiTableCell-root:last-child": {
                        width: "1%", whiteSpace: "nowrap", pl: 0.5, pr: 0.5
                    }
                }}>
                    <TableHead>
                        <TableRow>
                            <TableCell key={"item"} sx={{fontWeight: "bold"}}>{t("headers.item")}</TableCell>
                            <TableCell align="right" sx={{fontWeight: "bold"}}>{t("headers.quantity")}</TableCell>
                            <TableCell align="right" sx={{fontWeight: "bold"}}>{t("headers.totalWeight")}</TableCell>
                            <TableCell />
                        </TableRow>
                    </TableHead>
                    <TableBody>
                        {itemRows()}
                    </TableBody>
                </Table>
            </StyledTable>
        </>

    );
};
