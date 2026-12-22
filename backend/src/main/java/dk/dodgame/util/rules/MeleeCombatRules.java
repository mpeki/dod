package dk.dodgame.util.rules;

import static dk.dodgame.util.rules.FightRules.isFightOver;
import static dk.dodgame.util.rules.RulesUtil.determineBodyPartName;

import dk.dodgame.data.CharacterDTO;
import dk.dodgame.data.CharacterItemDTO;
import dk.dodgame.data.combat.DuelState.EventType;
import dk.dodgame.data.combat.DuelState.SkillCheck;
import dk.dodgame.data.combat.Fight;
import dk.dodgame.data.combat.FightState;
import dk.dodgame.data.combat.Fighter;
import dk.dodgame.data.combat.Turn;
import dk.dodgame.domain.action.model.Action;
import dk.dodgame.domain.action.model.ActionResult;
import dk.dodgame.domain.action.model.ActionResultDescription;
import dk.dodgame.domain.action.model.Actor;
import dk.dodgame.domain.action.model.FightAction;
import dk.dodgame.domain.action.model.MeleeWeaponAction;
import dk.dodgame.domain.action.model.MeleeWeaponAttackAction;
import dk.dodgame.domain.action.model.MeleeWeaponBlockAction;
import dk.dodgame.domain.action.model.NoFightAction;
import dk.dodgame.domain.action.model.Type;
import dk.dodgame.domain.character.model.CharacterState;
import dk.dodgame.domain.character.model.body.BodyPartName;
import dk.dodgame.domain.character.model.ItemLocation;
import dk.dodgame.domain.item.model.HandGrip;
import dk.dodgame.domain.item.model.ItemType;
import dk.dodgame.util.Dice;
import dk.dodgame.util.character.CharacterUtil;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MeleeCombatRules {

  private MeleeCombatRules() {
  }

  public static void doHit(Fight fight, MeleeWeaponAttackAction attackAction) {
    Fighter attacker = (Fighter) attackAction.getActor();
    Fighter target = (Fighter) attackAction.getTarget();
    CharacterDTO attackerChar = attacker.getCharacter();
    CharacterItemDTO primaryWeapon = FightRules.getPrimaryWeapon(attackerChar);
    int damage = FightRules.calculateDamage(primaryWeapon, attackerChar, attackAction.getActionResult());
    BodyPartName part = attackAction.getTargetBodyPartName();
    var duel = fight.getDuel();
    if (duel == null) {
      target.applyDamage(part, damage);
    } else {
      damage = Math.max(0, damage - rollArmourAbsorption(target.getCharacter(), part));
      if (damage > 0) {
        CharacterItemDTO lostWeapon = applyDuelDamage(target, part, damage);
        if (lostWeapon != null) {
          duel.recordWeaponLoss(fight, target, part, lostWeapon.getItemName());
        }
      }
      duel.recordAttack(fight, EventType.HIT, attacker, target, part, damage,
          new SkillCheck(attackAction.getActionResult(), attackAction.getSkillPoints()), null);
    }

    log.info(
        "{} dealt {} damage to {}'s {}", attackerChar.getName(), damage, target.getCharacter().getName(),
        attackAction.getTargetBodyPartName().name());
    CharacterUtil.logCharacter(target.getCharacter(), "HEALTH", "STATE");
  }

  private static int rollArmourAbsorption(CharacterDTO defender, BodyPartName part) {
    return defender.getItems().values().stream()
        .filter(item -> item.getQuantity() > 0 && item.getLocation() != ItemLocation.STORED)
        .map(CharacterItemDTO::getItem)
        .filter(item -> item != null && item.getItemType() == ItemType.ARMOR
            && item.getBodyPartsCovered() != null && item.getBodyPartsCovered().contains(part))
        .filter(item -> item.getCoverage() == null || Dice.roll("1t20") <= item.getCoverage())
        .mapToInt(item -> item.getAbs() == null ? 0 : item.getAbs())
        .max().orElse(0);
  }

  private static CharacterItemDTO applyDuelDamage(Fighter target, BodyPartName part, int damage) {
    CharacterDTO defender = target.getCharacter();
    CharacterItemDTO wielded = FightRules.getPrimaryWeapon(defender);
    boolean armHit = part == BodyPartName.LEFT_ARM || part == BodyPartName.RIGHT_ARM;
    boolean weaponHandHit = wielded != null && armHit && (defender.getItemsIn(part).contains(wielded)
        || HandGrip.TWO_HANDED.name().equals(wielded.getItem().getHandGrip()));
    target.applyDamage(part, damage);
    if (!weaponHandHit || defender.getBodyParts().get(part).getCurrentHP() > 0) {
      return null;
    }
    defender.dropItemIn(BodyPartName.LEFT_ARM, wielded);
    defender.dropItemIn(BodyPartName.RIGHT_ARM, wielded);
    if (wielded.getQuantity() <= 1) {
      defender.getItems().remove(wielded.getItemName());
    } else {
      wielded.setQuantity(wielded.getQuantity() - 1);
    }
    return wielded;
  }

  public static void determineMeleeActions(Fight fight) {

    for (Actor actor : fight.getListOfFighters()) {
      if ((actor instanceof Fighter fighter)) {
        List<FightAction> actions = new ArrayList<>();
        CharacterDTO character = fighter.getCharacter();
        CharacterItemDTO primaryWeapon = FightRules.getPrimaryWeapon(character);
        if (primaryWeapon != null && (fight.getDuel() == null || character.getState() == CharacterState.IN_PLAY)) {
          actions.add(MeleeWeaponAttackAction
              .builder()
              .fightReference(fight.getRef())
              .meleeWeapon(primaryWeapon)
              .fv(FightRules.getItemFV(primaryWeapon, character))
              .turnReference(fight.getCurrentTurn().getRef())
              .actor(fighter)
              .type(Type.MELEE_WEAPON_ATTACK)
              .build());
          actions.add(MeleeWeaponBlockAction
              .builder()
              .fightReference(fight.getRef())
              .meleeWeapon(primaryWeapon)
              .fv(FightRules.getItemFV(primaryWeapon, character))
              .turnReference(fight.getCurrentTurn().getRef())
              .actor(fighter)
              .type(Type.MELEE_WEAPON_PARRY)
              .build());
        }

/*
				actions.add(MeleeWeaponDodgeAction.builder()
						.fightReference(fight.getRef())
						.turnReference(fight.getCurrentTurn().getRef())
						.actor(fighter)
						.type(Type.MELEE_DODGE)
						.build());
*/

        fighter.setActions(actions);
      }
    }
  }

  public static FightAction createFightAction(Fight fight) {
    return FightActionDecider.decideAction(fight);
  }

  public static FightAction createFightReaction(Fight fight, Turn turn, MeleeWeaponAction action) {
    if (action instanceof MeleeWeaponAttackAction attack) {
      var target = (Fighter) attack.getTarget();
      List<Action> availableReactions;
      if (attack.getActionResult().isSuccess()) {
        availableReactions = turn.getDefensiveActionsFor(target.getFighterId());
      } else {
        availableReactions = turn.getOffensiveActionsFor(target.getFighterId());
      }
      FightAction reaction = FightActionDecider.decideAttackReaction(attack, availableReactions);
      if (attack.getActionResult().isSuccess() && reaction instanceof NoFightAction) {
        doHit(fight, attack);
      } else if (attack.getActionResult().isFailure() && fight.getDuel() != null) {
        fight.getDuel().recordAttack(fight, EventType.MISS, (Fighter) attack.getActor(), target, null, null);
      }
      return reaction;
    }
    return NoFightAction.builder().build();
  }

  public static List<Fighter> determineTarget(Fight fight, Fighter attacker) {
    return fight.getFighters().values().stream()
        .filter(fighter -> !fighter.getFighterId().equals(attacker.getFighterId()))
        .toList();
  }

  public static MeleeWeaponBlockAction meleeBlock(Fight fight, Turn turn, MeleeWeaponAttackAction attackAction,
      MeleeWeaponBlockAction blockAction) {
    Fighter defendingFighter = (Fighter) blockAction.getActor();
    CharacterDTO defendingCharacter = defendingFighter.getCharacter();
    CharacterItemDTO blockingWeapon = blockAction.getMeleeWeapon();
    int blockPoints = 0;
    int roll = Dice.roll("1t20");
    if (blockingWeapon == null) {
      blockAction.setActionResult(ActionResult.FAILURE);
    } else {
      var blockingSkill = FightRules.getWeaponSkill(blockingWeapon, defendingCharacter);
      if (blockingSkill == null || blockingSkill.getSkill() == null || blockingSkill.getSkill().getCategory() == null) {
        blockAction.setActionResult(SkillRules.testSkill(
            blockAction.getFv() + blockAction.getModifier(), roll, blockAction.getDifficulty()));
      } else {
        blockAction.setActionResult(SkillRules.testSkill(
            blockingSkill, roll, blockAction.getModifier(), blockAction.getDifficulty()));
      }
      blockPoints = SkillRules.awardExperience(blockingSkill, blockAction.getActionResult());
    }
    if (attackAction.getActionResult().isSuccess() && blockAction.getActionResult().isFailure()) {
      doHit(fight, attackAction);
    } else if (fight.getDuel() != null) {
      fight.getDuel().recordAttack(fight, EventType.BLOCK, (Fighter) attackAction.getActor(), defendingFighter,
          attackAction.getTargetBodyPartName(), null,
          new SkillCheck(attackAction.getActionResult(), attackAction.getSkillPoints()),
          new SkillCheck(blockAction.getActionResult(), blockPoints));
    }

    blockAction.setResultDescription(createActionDescription(blockAction));
    log.info(blockAction.getResultDescription().getShortActionDescription());
    resolveActions(turn, blockAction);
    return blockAction;
  }

  public static MeleeWeaponAttackAction meleeAttack(Turn turn, MeleeWeaponAttackAction action) {
    action.setActionResult(SkillRules.testSkill(action.getFv(), Dice.roll("1t20"), action.getDifficulty()));
    if (action.getActionResult().isSuccess()) {
      Fighter attacker = (Fighter) action.getActor();
      if (action.getMeleeWeapon() != null) {
        action.setSkillPoints(SkillRules.awardExperience(
            FightRules.getWeaponSkill(action.getMeleeWeapon(), attacker.getCharacter()), action.getActionResult()));
      }
      BodyPartName targetBodypart = determineBodyPartName(action.getTarget());
      action.setTargetBodyPartName(targetBodypart);
    }
    action.setResultDescription(createActionDescription(action));
    log.info(action.getResultDescription().getShortActionDescription());
    resolveActions(turn, action);
    return action;
  }

  private static void resolveActions(Turn turn, MeleeWeaponAction action) {
    action.setResolved(true);
    action.setTurnSequence(turn.getNextActionSequence());
    if (action.getActor() instanceof Fighter actor) {
      turn
          .getActionsFor(actor.getFighterId())
          .stream()
          .filter(a -> a.getType().isMeleeWeaponAction() && !a.isResolved())
          .forEach(a -> {
            a.setResolved(true);
            a.setTurnSequence(-1);
            a.setActionResult(ActionResult.SKIPPED);
            log.info("Resolving action: {} to {} ({})", a.getType(), ActionResult.SKIPPED, a.getRef());
          });
    }
  }

  public static void checkForEndOfMelee(Fight fight, Turn turn) {
    if (turn.getActions().stream().allMatch(Action::isResolved)) {
      log.info("All actions in the current turn are resolved, ending melee phase");
      turn.nextPhase();
      if (fight.getDuel() == null && isFightOver(fight)) {
        fight.setFightPhase(FightState.DONE);
        fight.getListCharacters().forEach(c -> log.info("{} is {}", c.getName(), c.getState()));
      }
    } else {
      log.info("Not all actions are resolved, continuing melee phase");
    }
  }

  private static boolean lastManStanding(Fight fight) {
    long aliveCount = fight.getListCharacters().stream().filter(c -> c.getState() == CharacterState.IN_PLAY).count();
    return aliveCount == 1;
  }

  private static ActionResultDescription createActionDescription(MeleeWeaponAction action) {
    ActionResultDescription.ActionResultDescriptionBuilder result = ActionResultDescription.builder();

    if (action instanceof MeleeWeaponAttackAction attackAction && attackAction.getActor() instanceof Fighter attacker) {
      result.actorName(attacker.getCharacter().getName());
      if (attackAction.getTarget() instanceof Fighter defender) {
        result.targetName(defender.getCharacter().getName());
        result.targetAreaName(
            attackAction.getActionResult().isSuccess() ? attackAction.getTargetBodyPartName().name() : "this air");
      }
      result.actionItemName(action.getMeleeWeapon().getItemName());
      result.actionResult(action.getActionResult().name());
      result.difficulty(action.getDifficulty().name());

      return result.build();
    }
    if (action instanceof MeleeWeaponBlockAction blockAction && blockAction.getActor() instanceof Fighter blocker) {
      result.actorName(blocker.getCharacter().getName());
      result.actionItemName(action.getMeleeWeapon() == null ? "no weapon" : action.getMeleeWeapon().getItemName());
      result.actionResult(action.getActionResult().name());
      result.difficulty(action.getDifficulty().name());

      return result.build();
    }
    return ActionResultDescription.builder().build();
  }
}
