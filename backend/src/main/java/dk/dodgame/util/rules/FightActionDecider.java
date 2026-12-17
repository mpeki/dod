package dk.dodgame.util.rules;

import static dk.dodgame.util.rules.MeleeCombatRules.determineTarget;

import java.util.List;

import lombok.extern.slf4j.Slf4j;

import dk.dodgame.data.combat.Fight;
import dk.dodgame.data.combat.Fighter;
import dk.dodgame.data.combat.Turn;
import dk.dodgame.domain.action.model.*;

@Slf4j
public class FightActionDecider {

	private FightActionDecider() {
		throw new IllegalStateException("Utility class");
	}

	public static FightAction decideAction(Fight fight) {
		Turn turn = fight.getCurrentTurn();
		Fighter initiate = fight.getFighters().get(turn.getInitiativeWinnerId());
		log.info("{} is deciding an action...", initiate.getCharacter().getName());
		//Here we should run some rules to determine the initial action
		var action = pickInitialTurnAction(turn, initiate);
		if (action instanceof MeleeWeaponAttackAction meleeAction) {
			Fighter attacker = (Fighter) meleeAction.getActor();
			List<Fighter> targets = determineTarget(fight, attacker);
			if (targets.isEmpty()) {
				log.warn("No targets found for fighter {}", attacker.getCharacter().getName());
				return NoFightAction.builder().build();
			}
			Fighter target = targets.getFirst();
			meleeAction.setTarget(target);
			meleeAction.setDifficulty(FightRules.calculateDifficulty(attacker));
			meleeAction.setModifier(FightRules.calculateModifier());
			log.info("{} has decided to attack {} with a melee weapon ({})",
					attacker.getCharacter().getName(), target.getCharacter().getName(), meleeAction.getRef());
		}

		return action;
	}

	private static FightAction pickInitialTurnAction(Turn turn, Fighter initiate) {
		List<Action> availableActions = turn.getOffensiveActionsFor(initiate.getFighterId());
		if(availableActions.isEmpty()) {
			log.warn("{} has no available actions", initiate.getCharacter().getName());
			availableActions = turn.getOffensiveActionsFor(turn.getInitiativeLoserId());
		}
		MeleeWeaponAttackAction selectedAction = null;
		for (Action action : availableActions) {
			if (action instanceof MeleeWeaponAttackAction attack && attack.getActionResult() == null) {
				selectedAction = attack;
			}
		}
		return selectedAction;
	}

	public static FightAction decideAttackReaction(MeleeWeaponAttackAction attack, List<Action> availableReactions) {
		Fighter target = (Fighter) attack.getTarget();
		if (availableReactions.isEmpty()) {
			log.warn("{} has no available reactions, no reaction!", target.getCharacter().getName());
			if(attack.getActionResult().isSuccess()) {
				log.info("Attack was successful and there was no reaction, applying damage");
				MeleeCombatRules.doHit(attack);
			}
			return NoFightAction.builder().build(); // No reactions available
		}
		if(attack.getActionResult().isSuccess()){
			return handleAttackSuccess(attack, availableReactions);
		} else {
			return handleAttackFailure(attack, availableReactions);
		}
	}

	private static FightAction handleAttackSuccess(MeleeWeaponAttackAction attackAction, List<Action> availableReactions) {
		Fighter attacker = (Fighter) attackAction.getActor();
		Fighter target = (Fighter) attackAction.getTarget();
		log.info("{} is reacting to {} {} attack ({})", target.getCharacter().getName(), attacker.getCharacter().getName(), attackAction.getActionResult(), attackAction.getRef());
		for (Action availableReaction : availableReactions) {
			if( availableReaction instanceof MeleeWeaponBlockAction blockAction && blockAction.getType() == Type.MELEE_WEAPON_PARRY) {
				log.info("{} is using a parry reaction ({})", target.getCharacter().getName(), blockAction.getRef());
				blockAction.setType(Type.MELEE_WEAPON_PARRY);
				blockAction.setDifficulty(FightRules.calculateDifficulty(target));
				blockAction.setModifier(FightRules.getModifierForResult(attackAction.getActionResult()));
				return blockAction;
			}
		}
		return NoFightAction.builder().build();
	}

	private static FightAction handleAttackFailure(MeleeWeaponAttackAction attackAction, List<Action> availableReactions) {
		Fighter attacker = (Fighter) attackAction.getActor();
		Fighter target = (Fighter) attackAction.getTarget();
		log.info("{} is reacting to {} {} attack ({})", target.getCharacter().getName(), attacker.getCharacter().getName(), attackAction.getActionResult(), attackAction.getRef());
		for (Action availableReaction : availableReactions) {
			if( availableReaction instanceof MeleeWeaponAttackAction attackReaction && attackReaction.getType() == Type.MELEE_WEAPON_ATTACK) {
				log.info("{} is striking back!", target.getCharacter().getName());
				attackReaction.setTarget(attackAction.getActor());
				attackReaction.setType(Type.MELEE_WEAPON_ATTACK);
				attackReaction.setDifficulty(FightRules.calculateDifficulty(target));
				attackReaction.setModifier(0);
				attackAction.setReaction(attackReaction);
				return attackReaction;
			}
		}
		return NoFightAction.builder().build();
	}
}
