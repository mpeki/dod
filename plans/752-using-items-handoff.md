# Using items — skeleton handoff

Follow [the agreed plan](752-using-items.md). The menu is visible for READY_TO_PLAY and
its actions are disabled until ItemsContainer supplies onSelect. Creation refunds still
use INIT_COMPLETE. The API defaults to off.

1. Supply an ItemAction.Handler bean before enabling dodgame.item-actions.enabled.
   ItemActionService already locks the owned player character, validates state and
   stack presence, and evicts cached characters after commit. Reject coins and
   unsupported consumption server-side. Resolve the product from the locked stack.
2. Implement one-unit drop and consumption, equipment cleanup and capped Gul Mennon
   healing. Reject full health before rolling. Return the inventory key, remaining
   quantity and actual restored KP. Throw on failure so both changes roll back.
3. Connect ItemActionMenu.onSelect to useItemActionService through ItemsContainer.
   Confirm drops, block repeat submissions and refresh character data after success
   or HTTP 409. Add localized feedback. Keep Give disabled and omit targeted healing.
4. Complete the plan's acceptance tests, including concurrent use of the last unit.
   Enable the endpoint with the finished UI. No schema migration is required.
