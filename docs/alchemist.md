# The town Alchemist

[Issue #750 and acceptance checks](https://github.com/mpeki/dod/issues/750#issuecomment-7985662016)

The skeleton keeps the shop closed. The authenticated page lives at `/city/alchemist`.
The API defaults to disabled. Enabling `dodgame.alchemist.enabled` requires a
`PotionTrade` bean, which the implementation phase must supply.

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
