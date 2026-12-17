package dk.dodgame.domain.combat;

import static org.assertj.core.api.Assertions.assertThat;

import dk.dodgame.data.BaseTraitDTO;
import dk.dodgame.data.BodyPartDTO;
import dk.dodgame.data.CharacterDTO;
import dk.dodgame.data.CharacterItemDTO;
import dk.dodgame.data.ItemDTO;
import dk.dodgame.data.combat.DuelState;
import dk.dodgame.data.combat.DuelState.EventType;
import dk.dodgame.data.combat.DuelState.Reason;
import dk.dodgame.data.combat.Fight;
import dk.dodgame.data.combat.Fighter;
import dk.dodgame.domain.character.model.BaseTraitName;
import dk.dodgame.domain.character.model.CharacterState;
import dk.dodgame.domain.character.model.FavoriteHand;
import dk.dodgame.domain.character.model.body.BodyPartName;
import dk.dodgame.domain.item.model.ItemType;
import dk.dodgame.util.rules.RulesUtil;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("regression")
class DuelStateTest {
  @Test
  void bothDeathsFromTheSameBleedingStepAreADraw() {
    Fight fight = fightWithTwoFighters();
    fight.getListCharacters().forEach(character -> {
      character.setState(CharacterState.INCAPACITATED);
      character.getBodyParts().get(BodyPartName.TOTAL).setCurrentHP(-5);
      character.getBodyParts().get(BodyPartName.LEFT_LEG).setCurrentHP(-1);
    });

    RulesUtil.handleEndOfTurnEvents(fight);

    assertThat(fight.getDuel().getReason()).isEqualTo(Reason.BOTH_DEAD);
    assertThat(fight.getDuel().getWinnerId()).isNull();
    assertThat(fight.getDuel().getEvents()).hasSize(2)
        .allSatisfy(event -> assertThat(event.type()).isEqualTo(EventType.BLEEDING));
  }

  @Test
  void aDuelWithoutAttacksOrBleedingEndsInStalemate() {
    Fight fight = fightWithTwoFighters();
    fight.getDuel().endTurn(fight);
    assertThat(fight.getDuel().getReason()).isEqualTo(Reason.STALEMATE);
  }

  @Test
  void aDuelThatCanContinueStillEndsAtTheTurnLimit() {
    Fight fight = fightWithTwoFighters();
    var weapon = CharacterItemDTO.builder().itemName("weapon")
        .item(ItemDTO.builder().itemType(ItemType.MELEE_WEAPON).build()).build();
    fight.getFighters().get("one").getCharacter().getItemsIn(BodyPartName.RIGHT_ARM).add(weapon);
    fight.setTurnCounter(100);

    fight.getDuel().endTurn(fight);

    assertThat(fight.getDuel().getReason()).isEqualTo(Reason.TURN_LIMIT);
    assertThat(fight.getDuel().getWinnerId()).isNull();
  }

  private static Fight fightWithTwoFighters() {
    return Fight.builder().fighters(Map.of("one", fighter("one"), "two", fighter("two")))
        .duel(new DuelState(DuelState.Condition.TO_THE_DEATH, List.of("one", "two"))).build();
  }

  private static Fighter fighter(String id) {
    CharacterDTO character = CharacterDTO.builder().id(id).state(CharacterState.IN_PLAY)
        .favoriteHand(FavoriteHand.RIGHT).build();
    character.getBaseTraits().put(BaseTraitName.CONSTITUTION, new BaseTraitDTO(BaseTraitName.CONSTITUTION, 5, 5));
    for (BodyPartName part : BodyPartName.values()) {
      character.getBodyParts().put(part, BodyPartDTO.builder().name(part).currentHP(5).maxHP(5).build());
    }
    return Fighter.builder().character(character).build();
  }
}
