package dk.dodgame.domain.combat;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dk.dodgame.data.CharacterDTO;
import dk.dodgame.data.RaceDTO;
import dk.dodgame.data.combat.DuelState.Condition;
import dk.dodgame.data.combat.DuelState.EventType;
import dk.dodgame.data.combat.DuelState.Reason;
import dk.dodgame.domain.character.CharacterRepository;
import dk.dodgame.domain.character.CharacterService;
import dk.dodgame.domain.character.model.BaseTraitName;
import dk.dodgame.domain.character.model.CharacterItem;
import dk.dodgame.domain.character.model.CharacterState;
import dk.dodgame.domain.character.model.FavoriteHand;
import dk.dodgame.domain.character.model.ItemLocation;
import dk.dodgame.domain.character.model.body.BodyPartName;
import dk.dodgame.domain.character.model.body.HumanoidBody;
import dk.dodgame.domain.item.ItemKey;
import dk.dodgame.util.Dice;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest
@AutoConfigureMockMvc
@Tag("regression")
class WoodenDuelServiceTest {
  @Autowired private CharacterService characters;
  @Autowired private CharacterRepository records;
  @Autowired private DuelService duels;
  @Autowired private MockMvc mvc;
  @Autowired private PlatformTransactionManager transactions;

  @Test
  void borrowedWeaponDamageAndLossNeverChangeOwnedInventory() {
    for (int quantity : new int[] {1, 2}) {
      String owner = UUID.randomUUID().toString();
      var attacker = readyFighter(owner, "Attacker", 28, "6");
      var defender = readyFighter(owner, "Defender", 4, "0");
      var entity = records.findByIdAndOwner(defender.getId(), owner).orElseThrow();
      entity.getItems().get("dagger_" + defender.getId()).setQuantity(quantity);
      var body = (HumanoidBody) entity.getBody();
      body.getTotal().setMaxHP(30);
      body.getTotal().setCurrentHP(30);
      body.getRightArm().setMaxHP(4);
      body.getRightArm().setCurrentHP(3);
      records.save(entity);
      String key = UUID.randomUUID().toString();
      var request = new DuelController.Request(attacker.getId(), defender.getId(), Condition.FIRST_STRIKE, true);
      DuelResult result;
      try (var dice = mockStatic(Dice.class, CALLS_REAL_METHODS)) {
        dice.when(() -> Dice.roll("1t20")).thenReturn(9);
        dice.when(() -> Dice.roll("1T3")).thenReturn(2);
        result = duels.start(owner, key, request);
      }
      assertThat(result.woodenWeapons()).isTrue();
      assertThat(result.reason()).isEqualTo(Reason.FIRST_STRIKE);
      assertThat(result.events()).anySatisfy(event -> {
        assertThat(event.type()).isEqualTo(EventType.HIT);
        assertThat(event.damage()).isEqualTo(8);
      });
      assertThat(result.events()).anySatisfy(event -> assertThat(event.type()).isEqualTo(EventType.WEAPON_LOST));
      assertThat(result.fighters()).allSatisfy(fighter -> assertThat(fighter.lostWeapons()).isEmpty());
      var injured = characters.findCharacterByIdAndOwner(defender.getId(), owner);
      assertThat(injured.getItems().get("dagger_" + defender.getId()).getQuantity()).isEqualTo(quantity);
      assertThat(injured.getBodyParts().get(BodyPartName.RIGHT_ARM).getCurrentHP()).isEqualTo(-5);
      assertThat(duels.start(owner, key, request)).isEqualTo(result);
      assertThatThrownBy(() -> duels.start(owner, key,
          new DuelController.Request(attacker.getId(), defender.getId(), Condition.FIRST_STRIKE, false)))
          .isInstanceOf(ResponseStatusException.class).hasMessageContaining("409");
    }
  }

  private CharacterDTO readyFighter(String owner, String name, int dexterity, String damageBonus) {
    CharacterDTO dto = characters.createCharacter(CharacterDTO.builder().name(name).race(new RaceDTO("human")).build(), owner);
    var entity = records.findByIdAndOwner(dto.getId(), owner).orElseThrow();
    entity.setState(CharacterState.READY_TO_PLAY);
    entity.setFavoriteHand(FavoriteHand.RIGHT);
    entity.setDamageBonus(damageBonus);
    entity.getBaseTraits().get(BaseTraitName.DEXTERITY).setCurrentValue(dexterity);
    entity.getBaseTraits().get(BaseTraitName.DEXTERITY).setGroupValue(dexterity > 20 ? 12 : 1);
    entity.getItems().put("dagger_" + dto.getId(), CharacterItem.builder()
        .location(ItemLocation.CARRIED).itemName("dagger_" + dto.getId()).itemKey(ItemKey.toItemKey("dagger")).build());
    records.save(entity);
    return dto;
  }
}
