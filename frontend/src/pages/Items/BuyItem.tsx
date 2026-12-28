import { ChangeEvent, useCallback, useContext, useEffect, useRef, useState } from "react";
import { useItemService } from "../../services/item.service";
import { Item } from "../../types/item";
import { Box, Button, TextField } from "@mui/material";
import { Payment } from "./Payment";
import { Change, createChange } from "../../types/change";
import { useChangeService } from "../../services/change.service";
import { ItemSelector } from "./ItemSelector";
import { showWarningSnackbar } from "../../utils/DODSnackbars";
import CharacterContext from "../Character/CharacterContext";
import { useTranslation } from "react-i18next";
import { BaseTraitValue, Character } from "../../types/character";
import { SecondaryChangeKey } from "../../types/secondary-change-key";
import { PaymentItem } from "../../types/item"
import { getPriceForSize } from "../../utils/BuyItemHelper";
import {ArmorFilters, FilterIProps} from "./ArmorFilters";


interface IProps {
  itemType: string;
  character?: Character;
  availableItems?: Item[];
  onPurchase?: (item: Item) => Promise<void>;
  busy?: boolean;
  purchaseLabel?: string;

  charSize?: BaseTraitValue;
  onConfirm: any;
  filtersComponent?: React.ComponentType<FilterIProps>;
  t: (key: string) => string;
}

export const BuyItem = ({ itemType, charSize, onConfirm, filtersComponent: FiltersComponent, t, character, availableItems, onPurchase, busy, purchaseLabel }: IProps) => {


  const charContext = useContext(CharacterContext);
  if (!character && !charContext?.currentCharacter) {
    throw new Error("SkillContainer must be rendered within an ActivateCharContext.Provider");
  }

  const currentCharacter = character ?? charContext!.currentCharacter!;
  const fetchCharHandler = charContext?.fetchCharHandler;

  const orgGold = currentCharacter?.items?.gold ? currentCharacter.items.gold.quantity : 0;
  const orgSilver = currentCharacter?.items?.silver ? currentCharacter.items.silver.quantity : 0;
  const orgCopper = currentCharacter?.items?.copper ? currentCharacter.items.copper.quantity : 0;

  const { doChange } = useChangeService();
  const { getItemsByType } = useItemService();
  const { t: tItems } = useTranslation("items");

  const [items, setItems] = useState<Item[]>([]);
  const [itemSelected, setItemSelected] = useState<Item>();
  const [filteredItems, setFilteredItems] = useState<Item[]>([]);
  const [quantity, setQuantity] = useState(1);
  const submitting = useRef(false);
  const [paying, setPaying] = useState(false);

  const fetchItemsHandler = useCallback(async () => {
    if (availableItems) { setItems(availableItems); return; }
    await getItemsByType(itemType)
    .then((items) => {
      setItems(items);
    })
    .catch((e) => showWarningSnackbar((e as Error).message));
  }, [getItemsByType, itemType, availableItems]);

  const doPaymentRequest = useCallback(async (paymentItem: PaymentItem, numItems: number) => {
    if (submitting.current || !itemSelected || currentCharacter.id == null) {
      return;
    }

    const changeType = currentCharacter.state === "INIT_COMPLETE" ? "NEW_ITEM_INIT_COMPLETE" : "NEW_ITEM";
    const secondaryChange: SecondaryChangeKey = {
      changeType: "NEW_ITEM_PAYMENT",
      changeKey: '',
      changeItem: paymentItem
    };
    const changePostData: Change = createChange(changeType, "Buy new item", itemSelected.itemKey, secondaryChange, numItems);

    submitting.current = true;
    setPaying(true);
    try {
      const response: Change = await doChange(currentCharacter.id, changePostData);
      if (response.status !== "APPROVED") {
        showWarningSnackbar(`Item purchase failed: ${response.statusLabel}`);
        return;
      }

      onConfirm();
      await fetchCharHandler?.(currentCharacter.id);
    } catch (e) {
      showWarningSnackbar((e as Error).message);
    } finally { submitting.current = false; setPaying(false); }
  }, [itemSelected, onConfirm, currentCharacter.id, currentCharacter.state, fetchCharHandler, doChange]);

  useEffect(() => {
    fetchItemsHandler().then();
  }, [fetchItemsHandler]);


  useEffect(() => {
    setItemSelected(selected => selected ? items.find(item => item.itemKey === selected.itemKey) : undefined);
  }, [items]);

  const handleItemChange = (items: Item[], newInputValue: string) => {
    setItemSelected(items.find(item => item.itemKey === newInputValue));
    setQuantity(1);
  };

  const handleQuantityChange = (event: ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
    const value = Number.parseInt(event.target.value, 10);
    if (Number.isInteger(value) && value >= 1 && value <= 10) {
      setQuantity(value);
    }
  };

  return (
      <Box component="fieldset" disabled={busy || paying} sx={{ border: 0, m: 0, p: 0, minWidth: 0, display: "flex", flexDirection: "column", gap: 2, width: "100%" }}>
        {FiltersComponent && <FiltersComponent items={items} setFilteredItems={setFilteredItems} t={t} />}
        <Box sx={{
          display: "grid",
          gridTemplateColumns: itemSelected ? { xs: "minmax(0, 1fr)", sm: "minmax(0, 1fr) 140px" } : "minmax(0, 1fr)",
          alignItems: "center",
          gap: 2,
          width: "100%"
        }}>
          <ItemSelector label={t(`buy.${itemType}.selectPlaceholder`)} items={FiltersComponent ? filteredItems : items} charSize={charSize} onChange={handleItemChange}
                        showWeight={!onPurchase} value={itemSelected?.itemKey ?? ""} />
          {itemSelected && !onPurchase && (
            <TextField
              value={quantity}
              type="number"
              label={tItems("form.payment.quantity.header")}
              slotProps={{ htmlInput: { min: 1, max: 10, step: 1 } }}
              onChange={handleQuantityChange}
            />
          )}
        </Box>
        {onPurchase && itemSelected && (
          <Button disabled={busy || !items.some(item => item.itemKey === itemSelected.itemKey)}
            onClick={() => void onPurchase(itemSelected)}>{purchaseLabel ?? tItems("form.buy.button")}</Button>
        )}
        {itemSelected && !onPurchase && (
          <Payment handleClose={onConfirm} paymentHandler={doPaymentRequest}
                   itemName={itemSelected.itemKey}
                   goldOwned={orgGold} silverOwned={orgSilver} copperOwned={orgCopper}
                   silverPrice={getPriceForSize(itemSelected, charSize)} quantity={quantity} />
        )}
      </Box>
  )
  ;
};
