## Implementation plan for #752 — Using items

Players use the inventory in **Health / Items** to consume or drop an owned item. Only consumption applies an effect. Gul Mennon is the first usable consumable.

### Character state and healing decisions

- **State** — Only `READY_TO_PLAY` characters can use the menu or submit these actions. This supersedes `IN_PLAY` in the issue description. Duels use `IN_PLAY` temporarily.
- **Gul Mennon / Sunmend** — Drink one to restore 1d6 total KP, capped at maximum. Leave individual body parts unchanged.
- **Sølvern Skærmhat / Moonveil** — Defer targeted healing. Allow Drop and omit Drink/eat for this potion.
- Reject a character already at maximum total KP before spending a dose. Update current KP only. Preserve permanent injury data such as `percentLeft`. Use a healing operation separate from `applyDamage`, which also affects total KP and combat state.

### Inventory menu

- In `ItemsContainer`, replace the red remove button on each non-coin row with a three-line MUI menu button for eligible characters. Keep the existing creation-time removal and refund for `INIT_COMPLETE`. Hide unavailable actions in other states.
- Show **Drink/eat** only for supported consumables, **Drop** for every listed item and **Give** disabled. Include the item name in the accessible button label. Support keyboard navigation, Escape and focus return. Translate labels, prompts and errors in English and Danish.
- Proposed default for stacks is one unit per action. Show the selected item and cost in units before confirming an irreversible drop. Cancelling leaves the character untouched.

### Server and persistence

1. Add an authenticated `POST /api/char/{id}/items/actions` with `itemName`, `action` (`CONSUME` or `DROP`). Use the inventory map key (`itemName`) to distinguish individual copies. Resolve the product, quantity, effect and roll on the server. Give has no server operation.
2. Within one transaction use `findLockedByIdAndOwnerAndNpcFalse` with the authenticated principal. Recheck state, ownership, positive quantity, action eligibility and current health before changing anything. Use the same supported product keys for menu eligibility and server validation. Keep healing rules independent of merchant stock and pricing.
3. Decrement the selected stack and remove its entry at zero. Drop grants no refund and triggers no effect. Clear equipment references when the last copy leaves the inventory. Keep this path separate from `REMOVE_ITEM_INIT_COMPLETE`, which refunds purchases.
4. Commit health and inventory together. A failed operation must leave both unchanged. Evict affected character caches after commit. Return the affected item counts and actual KP restored. In the UI prevent repeat submissions, refresh the character after success or a stale inventory conflict, and update health, weapons, armour, quantities and carried weight together. Show success only after the server accepts the action.

### Acceptance checks

- [ ] Verify menu visibility for each character state, consumables versus ordinary equipment, disabled Give, cancellation, keyboard use and both languages.
- [ ] Test fixed rolls of 1 and 6, healing capped at maximum KP, full health, Moonveil rejection and attempted use of non-consumables.
- [ ] Drop one of two identical items by inventory key. Verify only the selected entry changes, no coins or KP change and equipment displays refresh. Verify creation-time refunds still work.
- [ ] Reject an unowned character, an NPC, a forged action, a missing item and a stale stack. Race two requests for the last unit and verify a single successful effect and no negative quantities.
- [ ] Buy Gul Mennon at the Alchemist, drink it from Health / Items and reload. Verify persisted KP, quantities, weight and unchanged merchant stock after consumption. Run the backend regression suite and frontend tests, typecheck and build.

**Deferred** — Targeted healing, giving items, ground loot, picking up dropped items, new consumable types and automatic restocking.
