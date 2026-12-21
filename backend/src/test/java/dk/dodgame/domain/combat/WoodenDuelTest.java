package dk.dodgame.domain.combat;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.databind.ObjectMapper;
import dk.dodgame.data.combat.DuelState;
import dk.dodgame.data.combat.Fight;
import dk.dodgame.data.combat.Fighter;
import dk.dodgame.data.CharacterDTO;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

@Tag("regression")
class WoodenDuelTest {
  @Test
  void absorbedHitWinsFirstStrike() {
    var duel = new DuelState(DuelState.Condition.FIRST_STRIKE, List.of("one", "two"), true);
    var fight = Fight.builder().duel(duel).build();
    var one = CharacterDTO.builder().id("one").build();
    var two = CharacterDTO.builder().id("two").build();
    duel.recordAttack(fight, DuelState.EventType.BLOCK, Fighter.builder().character(one).build(),
        Fighter.builder().character(two).build(), null, 0);
    assertThat(duel.getReason()).isNull();
    duel.recordAttack(fight, DuelState.EventType.HIT, Fighter.builder().character(one).build(),
        Fighter.builder().character(two).build(), null, 0);
    assertThat(duel.getWinnerId()).isEqualTo("one");
    assertThat(duel.getReason()).isEqualTo(DuelState.Reason.FIRST_STRIKE);
  }

  @Test
  void rejectsBothIncompatibleConditionsBeforeAccessingCharacters() {
    var service = new DuelService(null, null, null, null, null, null);
    for (var condition : List.of(DuelState.Condition.FIRST_BLOOD, DuelState.Condition.TO_THE_DEATH)) {
      assertThatThrownBy(() -> service.start("owner", "key",
          new DuelController.Request("one", "two", condition, true)))
          .isInstanceOfSatisfying(ResponseStatusException.class,
              error -> assertThat(error.getStatusCode().value()).isEqualTo(400));
    }
  }

  @Test
  void oldRequestsDefaultToNormalWeapons() throws Exception {
    var request = new ObjectMapper().readValue(
        "{\"fighterOneId\":\"one\",\"fighterTwoId\":\"two\",\"winCondition\":\"THREE_STRIKES\"}",
        DuelController.Request.class);
    assertThat(request.woodenWeapons()).isFalse();
  }
}
