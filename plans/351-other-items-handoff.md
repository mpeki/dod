# Buying other items · #351

[Issue and screenshot](https://github.com/mpeki/dod/issues/351) · [Implementation plan](https://github.com/mpeki/dod/issues/351#issuecomment-8132725040)

## Start here

The first end-to-end check should buy two small backpacks for a character in
creation. Magibogen p. 46 confirms 5 silver, 1 BEP empty weight and 2 BEP
capacity per small backpack. After reloading expect two bags, 10 silver
spent and 2 BEP of bag weight. Account separately for the removed coins
in total encumbrance. Repeat with two torches (2 silver, 1 BEP combined).

The scaffold is based on develop at `1f6c232`. In `frontend/src/pages/Items`,
`OtherItemsDialog.tsx` accepts a loaded catalogue and an onClose callback.
It filters by type, renders an empty state and delegates payment to BuyItem.
The new Jest tests mock BuyItem and check the boundary and dismissal only.
Both items.json locales include dialog strings. The inventory + remains
unwired. No data migration, rule change or live checkout is included.

## Source review

Start with **Expert – Magibogen v2**, file 9, 300 dpi mono. The scan has two
front pages before printed page 1. The appendix Udrustningsoversigter is
the primary source for this issue. The [review sheet](351-equipment-review.csv)
contains 13 visually checked examples. Only the two seeded backpack keys
are confirmed. Use a forward migration to fill their missing weights.

| Printed | PDF page | What to extract or review |
| --- | --- | --- |
| 45 | 47 | Tools, kitchenware and containers. Default units are silver and BEP. Preserve bundle sizes and empty container weights. |
| 46 | 48 | Containers continued, clothing in copper, field equipment, miscellaneous goods and provisions. The field table continues at the top of the middle column. Separate drugs with availability rules. |
| 47 | 49 | Review portable tools and riding gear. Keep services, mounts, vehicles and mount armor out of automatic import. |
| 48 | 50 | Review gaming equipment separately from inn prices, lodging and entertainment. |

Use 10 copper per silver per dodcore_item.csv. Preserve decimal prices
(e.g. two half-litre units of lamp oil cost 5 silver). Do not infer zero
weight from a dash or a missing column. Ordinary worn clothing is exempt
from carried burden on p. 45. Decide how to distinguish worn and packed
clothes before exposing them.

Cross-check the scans of Grundreglerne.pdf (“Penge og udstyr”) and Regelbogen-expert.pdf
(look for the Udrustningsoversigten reference). The Word extracts contain
headings and footnotes but omit table content. Verify page numbers and rows
visually. Check any supplement tables before claiming coverage. Record one
row per sale unit using [the review sheet](351-equipment-review.csv).
Blank fields require review. Keep the sheet out of Liquibase.

- Match Danish names to stable item keys. Resolve conflicting editions before
  import and keep a reason for skipped rows. Keep original currency and unit
  alongside normalized silver and BEP. Distinguish missing weight from zero.
- Confirm whether ammunition belongs here. The arrow and crossbow.arrow
  records have pieces_for_price = 20. The scaffold excludes PROJECTILE until
  one purchase can deliver a whole pack at its listed price.
- Keep POTION in the Alchemist shop. Continue routing shields and weapons
  through WeaponsContainer and armor through BodyContainer.

## Implementation sequence

1. **Catalogue.** In backend/src/main/resources/db, reconcile data/config/dodcore_item.csv
   with the review sheet. Add a forward changelog and CSV following the armor
   expansion example. Update existing keys explicitly and seed new keys once.
   Use Container for bags. Append EQUIPMENT after POTION in domain/item/model/ItemType
   and map a BaseItem subtype with discriminator 8 if still free. Never reorder
   persisted values. Decide which goods stack before choosing ManyPiece.
   Verify ItemDTO mapping, GET /api/items, lookup by key and migration on both
   fresh and populated databases. Add top-level translations in both items.json
   files following itemTranslationKeys.
2. **Payment.** Add new backend tests alongside ChangeRequestServiceBuyItems.
   Trace rules/item/BuyNewItemCharInitRules.drl through PaymentHandler.setPaymentItems
   for INIT_COMPLETE. For READY_TO_PLAY inspect BuyNewItemRules.drl, which uses
   an Integer cost with a Double price and adds a single DTO without an explicit
   quantity. Check fractional silver, mixed coins and multiple units before
   enabling this path. Enforce quantity 1–10 server-side, calculate from stored
   prices and retain PotionCatalogueRules.drl. Verify that rejection leaves
   both inventory and money unchanged. Existing backend tests require approval
   before editing under backend/AGENTS.md.
3. **Entry point.** In ItemsContainer, follow WeaponsContainer.handleOpen.
   Start with INIT_COMPLETE and a positive purse pending confirmation of
   in-play scope. Disable while loading, handle failed or absent responses,
   and mount the dialog only after getAllItems succeeds. Unmount on close
   or character change to clear selection. EQUIPMENT here is a translation
   key. Supplying availableItems prevents a type-specific fetch that would
   omit containers. Leave onPurchase unset so BuyItem uses Payment and
   NEW_ITEM_PAYMENT. Guard duplicate submissions in the shared payment path.
4. **Refresh.** BuyItem calls fetchCharHandler before onConfirm on approval.
   Check the character list and useCharacterItems local-storage cache for
   stale prices or weights. A failed refresh after approval must not invite
   another charge. Verify a rejected request allows correction and retry.

## Verification

From frontend run `npm run typecheck`, `npm run lint` and
`npm test -- --runInBand src/pages/Items`. Add a real BuyItem integration
test through the + button with mocked HTTP. Check both locales, empty and
failed loads, cancel, insufficient funds, double click, approval and reload.
Regress armor, weapon, potion and drop flows.

From the repository root run
`./gradlew :backend:test --tests '*ChangeRequestServiceBuyItems*' --tests '*Equipment*'`
after adding the new tests. Exercise quantities 1, 2 and 10 plus invalid
0 and 11, unknown keys, invalid states and potion bypass attempts. Compare
purse, persisted count and total carried BEP before and after each request.

## Implementation delivered

The inventory + now opens the catalogue for INIT_COMPLETE and READY_TO_PLAY
characters. Checkout uses the common payment pipeline in both states, validates
quantities 1–10 and negative tender, accepts copper fractions and delivers one
persisted item per purchased sale unit. An approval closes checkout before
refreshing so a failed refresh does not offer a second charge. Submission is
locked while a payment is pending.

Changelog 10 adds the nine reviewed goods with known weights and backfills both
backpacks. Bundles remain intact catalogue sale units. The review sheet's belt
and field rations still need weight/encumbrance decisions before import. Other
rulebook rows have not been transcribed into this release. Ammunition, drugs,
services, mounts and vehicles retain their existing handling.

Verification in this workspace passed 22 item-page tests, TypeScript, the frontend
production build and ESLint (92 warnings, zero errors). New backend tests cover
catalogue mapping and quantity/fractional purchases in both states. Backend tests
could not start because services.gradle.org did not resolve, including an
escalated retry. CI must verify migrations and Drools compilation before merge.

## Magibogen catalogue expansion

Changelog 11 imports 155 further sale units from printed pp. 45–47 (PDF pp.
47–49). The original changelog 10 is unchanged so existing installations receive
this expansion through a forward migration. The audit sheet is
351-magibogen-expansion-review.csv and includes the printed page, both localized
sale-unit names, silver price, BEP weight and any explicit BEP storage capacity.

This covers the remaining directly weighted tools, kitchenware, containers,
field gear and miscellaneous goods on pp. 45–46, plus riding equipment and
transport on p. 47. Transport is purchasable inventory with the listed BEP
capacity. Draft-animal requirements, speed and vehicle damage are not modeled.
No capacity is inferred from litres or coin counts. All empty containers retain
the printed empty weight. Bundled nails, screws, hooks, wedges and snares remain
intact sale units. Rope and other measured goods display the listed length.

Rows with a dash or no weight column remain omitted, including cutlery,
clothing, drugs, food and drink, thieves' tools and gambling equipment. The
thieves' tool bag has a weight only when filled with its whole kit, so no empty
weight was inferred. Animal armor uses size-dependent weights and retains its
separate armor scope. Silver flask variants and generic metal plating are not separately imported
variants in this expansion. The explicitly priced silver-plated drinking horn
is included. Spade and pitchfork already exist in the weapon catalogue and
are not duplicated. Wooden plate and mug prices are printed as 1,2 silver
(12 copper), distinct from the slash used for half-BEP weights.
