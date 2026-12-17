package dk.dodgame.util.rules;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import dk.dodgame.data.CharacterDTO;
import dk.dodgame.data.combat.Fight;
import dk.dodgame.data.combat.Fighter;
import dk.dodgame.data.combat.Turn;
import dk.dodgame.data.combat.TurnPhase;
import dk.dodgame.domain.character.model.CharacterState;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@Tag("regression")
class CombatTurnRulesTest {

  @ParameterizedTest
  @ValueSource(booleans = {false, true})
  void bothInitiativeConsumersRejectAMissingTurnOrWinner(boolean hasTurn) {
    List<Turn> turns = hasTurn ? List.of(Turn.builder().isCurrent(true).build()) : List.of();
    Fight fight = Fight.builder().turns(turns).build();

    assertThatIllegalStateException().isThrownBy(() -> FightRules.getInitiativeLoser(fight))
        .withMessageContaining("No current turn with an initiative winner");
    assertThatIllegalStateException().isThrownBy(() -> FightActionDecider.decideAction(fight))
        .withMessageContaining("No current turn with an initiative winner");
  }

  @Test
  void actionSelectionRejectsAnInitiativeWinnerOutsideTheFight() {
    Turn turn = Turn.builder().isCurrent(true).initiativeWinnerId("missing").build();
    Fight fight = Fight.builder().turns(List.of(turn)).fighters(Map.of("a", fighter("a"))).build();

    assertThatIllegalStateException().isThrownBy(() -> FightActionDecider.decideAction(fight))
        .withMessageContaining("Initiative winner is not a fighter");
  }

  @Test
  void initiativeRequiresAnOpponentToLose() {
    Turn turn = Turn.builder().isCurrent(true).initiativeWinnerId("a").build();
    Fight fight = Fight.builder().turns(List.of(turn)).fighters(Map.of("a", fighter("a"))).build();

    assertThatIllegalStateException().isThrownBy(() -> FightRules.getInitiativeLoser(fight))
        .withMessageContaining("No opponent for initiative winner");
  }

  @Test
  void meleeAdvancesTheTurnSuppliedByTheRule() {
    Turn turn = Turn.builder().phase(TurnPhase.MELEE_WEAPONS).build();
    Fight fight = Fight.builder().fighters(Map.of("a", fighter("a"), "b", fighter("b"))).build();

    MeleeCombatRules.checkForEndOfMelee(fight, turn);

    assertThat(turn.getPhase()).isEqualTo(TurnPhase.MOVEMENT);
  }

  private static Fighter fighter(String id) {
    return Fighter.builder().character(CharacterDTO.builder().id(id).state(CharacterState.IN_PLAY).build()).build();
  }
}
