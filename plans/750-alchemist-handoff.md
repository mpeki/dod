# The town Alchemist

[Issue #750 and acceptance checks](https://github.com/mpeki/dod/issues/750#issuecomment-7985662016)

The shop now has catalogue migrations, a startup profile, transactional inventory
trading and buyer controls at `/city/alchemist`. The API is enabled by default.
Set `dodgame.alchemist.enabled=false` to disable checkout.

The original implementation order is retained below for review against the plan.
Trade validation and transfers currently run together in `InventoryPotionTrade`.
The catalogue bypass guard runs in the existing Drools purchase group.

## Implementation order

1. Block catalogue purchases of `POTION` in both normal and character creation
   rules before seeding any potions. Keep armour and weapon purchases unchanged.
2. Add forward Liquibase changes for the profession, skills and two catalogue
   keys in `PotionTrade.Product`. Existing databases have already applied the
   original CSV changesets. Keep the profession out of player creation and
   validate it on the server. Prices, quantities, purse and profile are open.
3. Implement `AlchemistInitializer.Profile` and call `ensurePresent` on startup
   after migrations. The factory applies creation rules and profession skills.
   Use `prepareForTrade` for equipment, purse, stock and final character state.
   Keep the same NPC across restarts. Never replenish him on initialization.
4. Implement `PotionTrade`. Build offers from catalogue prices and the seller's
   inventory, including empty stacks as zero. In the trade rule group validate
   state, funds and stock, then transfer one unit and its payment between the
   managed characters. Throw `OutOfStockException` or `InsufficientFundsException`
   on rejection. Avoid the single-character save path and coin-specific stack
   helpers. Test two buyers racing for the last unit in separate transactions.
5. Connect `AlchemistPage` to `useAlchemistService` and the buyer context.
   `GET /api/alchemist/offers` returns the offers. `POST /api/alchemist/trades`
   accepts only the buyer ID and potion key. Refresh the buyer and offers on
   204, reload stock on 409 and show insufficient funds on 422. Replace the
   closed message on the City card as well as the page when opening the shop.

Potion use, healing, crafting, automatic restocking and selling back remain out of scope.

## Approved starting values

Use a human character with profession-generated skills, 100 SP in his purse,
5 Gul Mennon at 12 SP each and 2 Sølvern Skærmhat at 25 SP each.
The implementation plan is in [750-alchemist-plan.md](750-alchemist-plan.md).

## Test isolation

Normal application startup still seeds the Alchemist once. Set
`dodgame.alchemist.seed-on-startup=false` when running a context that replaces
character-creation dependencies with mocks. The general `test` profile uses
this setting so controller tests can start independently of the town NPC.
