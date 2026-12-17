package dk.dodgame.util.rules;

import static dk.dodgame.domain.character.model.body.BodyPartName.TOTAL;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import dk.dodgame.data.BodyPartDTO;
import dk.dodgame.data.CharacterDTO;
import dk.dodgame.data.combat.Fight;
import dk.dodgame.data.combat.Fighter;
import dk.dodgame.data.combat.Turn;
import dk.dodgame.domain.action.model.Difficulty;
import dk.dodgame.domain.action.model.MeleeWeaponAttackAction;
import dk.dodgame.domain.action.model.Type;

@Tag("regression")
class FightActionDeciderTest {

	@Test
	void initiativeLoserAttacksDisarmedWinnerUsingOwnDifficulty() {
		Fighter winner = fighter("winner", 10);
		Fighter loser = fighter("loser", 2);
		var attack = MeleeWeaponAttackAction.builder().actor(loser).type(Type.MELEE_WEAPON_ATTACK).build();
		Turn turn = Turn.builder().isCurrent(true)
				.initiativeWinnerId(winner.getFighterId()).initiativeLoserId(loser.getFighterId())
				.actions(List.of(attack)).build();
		Fight fight = Fight.builder().turns(List.of(turn))
				.fighters(Map.of(winner.getFighterId(), winner, loser.getFighterId(), loser)).build();

		assertThat(FightActionDecider.decideAction(fight)).isSameAs(attack);
		assertThat(attack.getTarget()).isSameAs(winner);
		assertThat(attack.getDifficulty()).isEqualTo(Difficulty.VERY_HARD);
	}

	private Fighter fighter(String id, int hp) {
		var total = BodyPartDTO.builder().name(TOTAL).currentHP(hp).build();
		var character = CharacterDTO.builder().id(id).name(id).bodyParts(Map.of(TOTAL, total)).build();
		return Fighter.builder().character(character).build();
	}
}
