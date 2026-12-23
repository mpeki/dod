## Implementation plan — the town Alchemist

The town has **one persistent Alchemist shared by all players**. He is a fully initialized `DODCharacter` with skills, equipment, money and a finite supply of potions. If one player buys the last Gul Mennon, everyone else sees it as sold out. **Using potions stays out of scope.**

### 1. Create the character once

- Add a server-controlled `npc` flag to `DODCharacter`, defaulting to false for existing and new player characters. Keep the character’s normal lifecycle state. Use a stable, unique identifier to resolve the town’s shopkeeper independently of his display name or profession.
- Add the `alchemist` profession and starting skill mappings in `profession.csv` and `profession_skill.csv`. Suggested existing skills are `botany`, `drug.knowledge`, `medical.knowledge` and `bargain`. Keep player profession choices unchanged for this issue.
- Create him from a predefined profile through `CharacterFactory`, the normal creation rules and `ProfessionService.allocateStartingSkills`. Persist his race, age, appearance, traits, derived attributes, body and KP, skills with FV, equipment, purse and starting stock. Verify the resulting character has the intended skills and is ready to trade.
- Apply the schema and data changes to new and existing installations. Create the system-owned NPC only if absent. Restarting must preserve his stats, money and remaining stock. Exclude him from player character lists and limits, and prevent players from editing, deleting or acting as him.

### 2. Show what he has for sale

- Add `POTION` to `ItemType` and both items to `dodcore_item.csv`. Add Danish and English names in the shop and inventory. Proposed English names are **Sunmend** for Gul Mennon and **Moonveil** for Sølvern Skærmhat.
- Use the catalogue for item definitions and prices. Read quantities from the Alchemist’s own `CharacterItem` entries. Return only the two potion offers and show zero stock even if the last unit’s inventory entry has been removed. Keep his other possessions and character details private.

### 3. Transfer the potion and payment together

- Add a dedicated trade operation, proposed as `TRADE`. The client identifies the buyer and potion. The server verifies buyer ownership and eligibility, resolves the Alchemist, and checks the offer, current stock, price and funds. Prevent direct catalogue purchases from bypassing potion stock, including during character creation.
- In one database transaction, move one potion to the buyer and the price in coins to the Alchemist. Protect both inventories against concurrent changes. If two buyers try to buy the last unit, exactly one succeeds. Roll back the other trade completely and return a stock conflict so the shop can refresh.

### 4. Build the Alchemist page

Add navigation and follow the Settings layout with `frontend/src/img/the_alchemist.png` on the right. Fill the space beside it with the offers, remaining quantities, prices and payment controls. Reuse the armour and weapon purchase UI where practical, submitting through the trade operation. Disable purchase at zero stock. Refresh stock, buyer funds and inventory after a sale, and refresh availability after a conflict. Stack the panels on small screens.

### Acceptance checks

- [ ] A fresh install and an upgrade each produce one complete NPC with persisted skill FV values. Restarting after a sale preserves both characters’ holdings.
- [ ] Two player accounts see the same stock. Buying either potion changes both inventories and purses by equal and opposite amounts. Neither character’s KP changes.
- [ ] A concurrent test for the last unit produces one sale, one rejection and no duplicate item or charge.
- [ ] Cancellation, insufficient funds, invalid offers and unauthorized requests leave both characters unchanged. Ordinary armour and weapon purchases still work.
- [ ] Check both languages, desktop and mobile layouts, and the sold-out state.

**Open decisions** include the Alchemist’s starting profile, equipment and purse, plus each potion’s price and initial quantity. With restocking deferred, sold-out items stay unavailable until inventory is replenished manually.

**Follow-ups** include crafting, autonomous behaviour, automatic restocking, selling to the Alchemist and migrating other shops. Potion consumption and healing also belong in a separate issue. Gul Mennon will restore 1d6 total KP, and Sølvern Skærmhat will let it target a body part.


### Approved initial values

The Alchemist is human with profession-generated skills and starts with 100 SP,
5 Gul Mennon at 12 SP each and 2 Sølvern Skærmhat at 25 SP each.
