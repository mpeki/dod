# Feature plans

- [#351 buying other items](351-other-items-handoff.md)
- [#750 implementation plan](750-alchemist-plan.md)
- [#750 handoff and approved starting values](750-alchemist-handoff.md)
- [#752 using items](752-using-items.md)

The Alchemist implementation includes a shared persistent NPC, finite potion stock,
coin and item transfers in one transaction, and the shop at `/city/alchemist`.
The catalogue guard prevents potion purchases through character creation or
ordinary catalogue purchases. Potion use, healing and restocking remain deferred.

The last-unit race test uses H2. Verify database locking on MySQL before release.
Trading currently validates and transfers inside the transaction service. The
catalogue purchase restriction is implemented in Drools.
