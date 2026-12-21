# Internal duels · first release

From **Combat → Duels**, the signed-in player chooses exactly two different characters they own, selects a win condition and starts one automatic fight. The server runs `AutoCombatService.beginAutoFight(fight)` and returns the result. Other players, invitations, wagers, Arena and War are outside this release.

## Stakes

Every duel has lasting consequences. **Any mode can kill either or both characters.** The win condition determines when fighting stops. It never limits damage, restores HP or revives a fighter. A draw also leaves injuries and deaths in place.

## Proposed game rules

Apply all consequences of the deciding attack before scoring it. A first-blood hit can kill outright, and a fatal second strike can end a three-strike duel early. Keep dead characters on the roster marked **Dead** and permanently unavailable for play.

| Mode | Winning event | What the player sees |
| --- | --- | --- |
| Three strikes (default) | First fighter to land three unblocked hits. Count each resolved attack once, even if armour absorbs all damage. Misses, successful blocks and bleeding never score. | Final score for both fighters, e.g. 3–2 |
| First blood | First attack that reduces the opponent's body part HP after protection. An ongoing bleeding effect is not required. | Attacker, body part and damage |
| To the death | One fighter dies while the other survives. Incapacitation alone does not count as death. | Survivor and cause of death, or a draw |

Resolve each attack before selecting another action. A winning hit ends the duel immediately, even if the opponent has a pending action. If neither condition has been met in the first two modes and only one fighter can continue, award a stoppage win and explain why. If neither can continue, declare a draw.

For **To the death**, an incapacitated fighter cannot attack or defend. Continue legal attacks by the opponent and apply end-of-turn bleeding to both fighters together. If both die in the same bleeding step, declare a draw. If no attack or bleeding can change the outcome, declare a stalemate. Limit all modes to 100 turns as a fallback draw. A stalled rule session is an execution error, not a game result.

## Page flow

1. Link the Duels tile in `CombatImageMenu.tsx` to an authenticated `/combat/duels` route in `App.tsx`. Keep the Combat tab selected and provide a return link. Show **Internal duel** as the heading. A mode selector can wait until other duel types exist.
2. Load the player's roster through `CharacterContext`, including on direct visits. Show two side-by-side fighter selectors with a **VS** between them. Stack them on narrow screens. Show name, current HP and weapon for each selection. Exclude the selected opponent from the other selector. Explain ineligible characters and link to Characters if fewer than two are eligible.
3. Offer the three win conditions as radio buttons with short descriptions. Show a visible warning beside **Start duel** and confirm the named fighters and condition before submitting. Use “Injuries carry over. Even a single hit can kill a character permanently.” Disable Start until both selections are valid and while the request is pending.
4. Show **Duel in progress** while awaiting the result. Show the winner or draw, reason, turns, mode-specific details and a compact turn log. Show both fighters’ remaining HP, wounds, deaths and equipment changes. Refresh the roster. Offer **Change fighters** and allow **Rematch** only if both are still eligible, starting from their saved condition with a new confirmation. If the response is lost, recover the original result using the same request key.
5. Provide English and Danish text for the page, outcomes and errors. Translate structured event codes in the UI.

## Implementation order

- [x] **Prepare fighters.** Load both IDs through the authenticated player's character lookup. Reject duplicate IDs, missing or foreign characters, and characters in creation, incapacitated or dead. Start with activated `READY_TO_PLAY` characters. Read current records directly from storage, avoiding cached DTOs. Map current injuries and equipment into combat DTOs and set them to `IN_PLAY` for the engine. Equip the usable carried melee weapon with the highest skill value. Either healthy arm can wield a one-handed weapon. Two-handed weapons need both arms. Fighters without a usable weapon are ineligible because the current engine has no unarmed attack.
- [x] **Add duel rules to the existing engine.** Attach optional duel state to `Fight` with condition, scores by fighter ID, events and final outcome. Keep existing fight behavior when absent. Capture each resolved hit, miss and parry in `MeleeCombatRules`. Roll coverage for carried armour, then use the strongest protection that covers the struck part. Evaluate the outcome before scheduling further actions in `MeleeWeaponRules.drl`. Set `FightState.DONE` once and guard pending rules against further damage.
- [x] **Handle turn boundaries.** In `RulesUtil.handleEndOfTurnEvents`, evaluate the duel after bleeding. The existing `FightRules.isFightOver` stops at one or fewer `IN_PLAY` characters, so use the duel policy for death mode. Check action selection for incapacitation. Bound both rule firings within a session and repeated sessions in `AutoCombatService` so a stuck turn cannot hang a request.
- [x] **Save both outcomes together.** In one transaction, lock both owned records in stable ID order, recheck eligibility, run combat and save both fighters and the result. Persist total and per-part HP, limb damage and equipment changes. Verify these fields survive a database reload and add missing mappings as needed. Preserve `DEAD` and `INCAPACITATED`. Return fighters still `IN_PLAY` to `READY_TO_PLAY` with their remaining HP. Invalidate character caches after commit. Roll back both fighters on engine or storage failure.
- [x] **Prevent accidental repeat duels.** Use an owner-scoped idempotency key per confirmed start. Return the committed result for a retry of the same request, rejecting reuse with different inputs. Reject concurrent starts involving a busy fighter. A rematch needs a new key.
- [x] **Expose one authenticated endpoint.** Start with synchronous `POST /api/combat/duels/internal`. Require an `Idempotency-Key` header. Use `GET /api/combat/duels/internal/fighters` for current eligibility and weapon previews. Accept only `fighterOneId`, `fighterTwoId` and `winCondition` (`THREE_STRIKES`, `FIRST_BLOOD`, `TO_THE_DEATH`). Resolve ownership from the principal on every request. Return 400 for malformed or duplicate selections, 404 for missing or unowned IDs and 409 for ineligible fighters. Run one validated fight through `AutoCombatService`. Return a small result with fight reference, condition, winner ID or null, reason, turn count, scores, both final character summaries and ordered events. Avoid serializing the full fight graph.
- [x] **Connect the page.** Implement the flow above using the existing authenticated HTTP client. Keep the first version synchronous with a 100-turn game limit and a separate cap on rule firings.

## Acceptance checks

- [ ] Deterministic combat cases cover a third strike, a blocked hit, zero damage, first blood before retaliation, early stoppage, incapacitation followed by death, simultaneous bleeding deaths, stalemate and the turn limit. Confirm ordinary auto fights still use their existing end rules.
- [ ] API checks reject unauthenticated, foreign, duplicate and ineligible selections before combat. Run a duel with two activated characters using actual inventory data. Reload both from storage and through the API. Confirm HP, wounds, state and equipment match the result, including after a draw. Cover lethal first blood, death before the third strike and both fighters dying.
- [ ] Verify a failed second save rolls back both fighters, retries never inflict damage twice, and dead or incapacitated characters cannot start another fight.
- [ ] Browser checks cover direct navigation, fewer than two eligible fighters, selection changes, risk confirmation and cancellation, double-click prevention, all three conditions, results, errors and rematch. Check both languages and narrow screens.

## Verification

The H2 integration suite exercises all three modes through the existing engine, checks that lethal wounds and weapon losses survive a reload, rejects stale character writes, and verifies authorization, request replay and transaction rollback. Rule tests cover simultaneous bleeding deaths, stalemate and the turn limit. The UI test exercises confirmation, lost-response recovery and rematch eligibility. The production database and full browser flow still need an end-to-end pass.


## Wooden weapons and first strike

The wooden weapons checkbox appears above win conditions and defaults to off.
Normal weapons support First strike, Three strikes (default), First blood and To the death.
Wooden weapons support First strike and Three strikes. Enabling wooden weapons while
a blood or death condition is selected switches to Three strikes. The API rejects invalid combinations.

First strike uses the same successful-hit scoring as Three strikes with a threshold of one,
even when armour absorbs all damage. Borrowed copies retain the selected weapon's characteristics
and deal 1T3 plus DamageBonus, including existing special-success rules. Copies are never persisted.
Dropping a borrowed weapon affects combat without removing the owned weapon. Wounds persist normally.
