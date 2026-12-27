# Using items — implementation notes

The implementation follows [the agreed plan](752-using-items.md).

- ItemActionService locks the owned player character, checks active status and
  stack presence, and evicts character caches after commit.
- DefaultItemActionHandler drops one unit without refund or consumes Gul Mennon
  to restore 1d6 total KP, capped at maximum. Full health is rejected before rolling.
- After healing, a synchronous HPChangeEvent listener applies the combat health
  rules before commit. Recovery requires positive total, head, chest and stomach
  KP. Recovered characters return to READY_TO_PLAY. Healthy characters already
  IN_PLAY stay in play.
- Inventory, body and state changes share one transaction. Equipment displays derive
  from the remaining inventory. Permanent injury percentages remain untouched.
- ItemsContainer connects the bilingual menu to the typed service, confirms drops,
  prevents repeat submissions and refreshes character and inventory data.
- Give is disabled. Targeted healing and ground loot remain deferred.
- The API is enabled by default. Set dodgame.item-actions.enabled=false to disable it.

Tests cover action eligibility and ownership, selected stack identity, capped
healing for rolls of 1 and 6, full-health rejection, drops, UI cancellation and
confirmation, and concurrent consumption of the last dose. Concurrency is tested
on H2. Browser and MySQL verification are separate release checks.
