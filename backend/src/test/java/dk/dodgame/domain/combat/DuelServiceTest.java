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
class DuelServiceTest {
  @Autowired private CharacterService characters;
  @Autowired private CharacterRepository records;
  @Autowired private DuelService duels;
  @Autowired private MockMvc mvc;
  @Autowired private PlatformTransactionManager transactions;

  @Test
  void lethalFirstBloodPersistsAndReplaysAfterTheLoserDies() {
    String owner = UUID.randomUUID().toString();
    var attacker = readyFighter(owner, "Attacker", 28, "40");
    var defender = readyFighter(owner, "Defender", 4, "0");
    assertThat(duels.fighters(owner)).allSatisfy(option -> {
      assertThat(option.weapon()).isEqualTo("dagger");
      assertThat(option.ineligibleReason()).isNull();
    });
    String key = UUID.randomUUID().toString();
    var request = new DuelController.Request(attacker.getId(), defender.getId(), Condition.FIRST_BLOOD);
    var before = characters.findCharacterByIdAndOwner(defender.getId(), owner);

    DuelResult result;
    try (var dice = mockStatic(Dice.class, CALLS_REAL_METHODS)) {
      dice.when(() -> Dice.roll("1t20")).thenReturn(7);
      result = duels.start(owner, key, request);
    }
    assertThat(result.winnerId()).isEqualTo(attacker.getId());
    assertThat(result.reason()).isEqualTo(Reason.FIRST_BLOOD);
    assertThat(result.events()).singleElement().satisfies(event -> {
      assertThat(event.type()).isEqualTo(EventType.HIT);
      assertThat(event.bodyPart()).isEqualTo(BodyPartName.CHEST);
    });
    var dead = characters.findCharacterByIdAndOwner(defender.getId(), owner);
    assertThat(dead.getState()).isEqualTo(CharacterState.DEAD);
    assertThat(dead.getBodyParts().get(BodyPartName.TOTAL).getCurrentHP()).isNegative();
    assertThat(dead.getBodyParts().get(BodyPartName.CHEST).getPercentLeft()).isLessThan(100);
    assertThatThrownBy(() -> characters.save(before, owner)).isInstanceOf(OptimisticLockingFailureException.class);
    assertThat(duels.start(owner, key, request)).isEqualTo(result);
    String rematchKey = UUID.randomUUID().toString();
    assertThatThrownBy(() -> duels.start(owner, rematchKey, request))
        .isInstanceOf(ResponseStatusException.class).hasMessageContaining("409");
    assertThatThrownBy(() -> duels.start("other-owner", key, request))
        .isInstanceOf(ResponseStatusException.class).hasMessageContaining("404");
  }

  @Test
  void threeStrikesCountsHitsAbsorbedByArmour() {
    String owner = UUID.randomUUID().toString();
    var attacker = readyFighter(owner, "Attacker", 28, "0");
    var defender = readyFighter(owner, "Defender", 4, "0");
    var entity = records.findByIdAndOwner(defender.getId(), owner).orElseThrow();
    entity.getItems().put("cuirass", CharacterItem.builder().itemName("cuirass")
        .itemKey(ItemKey.toItemKey("leather.cuirass")).location(ItemLocation.CARRIED).build());
    records.save(entity);

    DuelResult result;
    try (var dice = mockStatic(Dice.class, CALLS_REAL_METHODS)) {
      dice.when(() -> Dice.roll("1t20")).thenReturn(7);
      dice.when(() -> Dice.roll("1t4+1")).thenReturn(2);
      result = duels.start(owner, UUID.randomUUID().toString(),
          new DuelController.Request(attacker.getId(), defender.getId(), Condition.THREE_STRIKES));
    }

    assertThat(result.reason()).isEqualTo(Reason.THREE_STRIKES);
    assertThat(result.scores()).containsEntry(attacker.getId(), 3).containsEntry(defender.getId(), 0);
    assertThat(result.events()).hasSize(3).allSatisfy(event -> {
      assertThat(event.type()).isEqualTo(EventType.HIT);
      assertThat(event.damage()).isZero();
    });
  }

  @Test
  void deathDuelContinuesAfterIncapacitation() {
    String owner = UUID.randomUUID().toString();
    var attacker = readyFighter(owner, "Attacker", 28, "0");
    var defender = readyFighter(owner, "Defender", 4, "0");
    var entity = records.findByIdAndOwner(defender.getId(), owner).orElseThrow();
    var chest = ((HumanoidBody) entity.getBody()).getChest();
    chest.setMaxHP(4);
    chest.setCurrentHP(2);
    records.save(entity);

    DuelResult result;
    try (var dice = mockStatic(Dice.class, CALLS_REAL_METHODS)) {
      dice.when(() -> Dice.roll("1t20")).thenReturn(7);
      dice.when(() -> Dice.roll("1t4+1")).thenReturn(2);
      result = duels.start(owner, UUID.randomUUID().toString(),
          new DuelController.Request(attacker.getId(), defender.getId(), Condition.TO_THE_DEATH));
    }

    assertThat(result.reason()).isEqualTo(Reason.DEATH);
    assertThat(result.turnCount()).isGreaterThan(1);
    assertThat(result.winnerId()).isEqualTo(attacker.getId());
    assertThat(result.events()).allSatisfy(event -> {
      if (event.actorId().equals(defender.getId())) {
        assertThat(event.type()).isEqualTo(EventType.BLEEDING);
      }
    });
  }

  @Test
  void aWeaponDroppedFromAnInjuredArmIsRemovedFromSavedInventory() {
    String owner = UUID.randomUUID().toString();
    var attacker = readyFighter(owner, "Attacker", 28, "6");
    var defender = readyFighter(owner, "Defender", 4, "0");
    var entity = records.findByIdAndOwner(defender.getId(), owner).orElseThrow();
    var body = (HumanoidBody) entity.getBody();
    body.getTotal().setMaxHP(20);
    body.getTotal().setCurrentHP(20);
    body.getRightArm().setMaxHP(4);
    body.getRightArm().setCurrentHP(3);
    records.save(entity);

    DuelResult result;
    try (var dice = mockStatic(Dice.class, CALLS_REAL_METHODS)) {
      dice.when(() -> Dice.roll("1t20")).thenReturn(9);
      dice.when(() -> Dice.roll("1t4+1")).thenReturn(2);
      result = duels.start(owner, UUID.randomUUID().toString(),
          new DuelController.Request(attacker.getId(), defender.getId(), Condition.FIRST_BLOOD));
    }

    var injured = characters.findCharacterByIdAndOwner(defender.getId(), owner);
    assertThat(injured.getState()).isEqualTo(CharacterState.READY_TO_PLAY);
    assertThat(injured.getItems()).doesNotContainKey("dagger_" + defender.getId());
    assertThat(injured.getBodyParts().get(BodyPartName.RIGHT_ARM).getCurrentHP()).isEqualTo(-5);
    assertThat(result.fighters()).filteredOn(fighter -> fighter.id().equals(defender.getId()))
        .singleElement().satisfies(fighter -> assertThat(fighter.lostWeapons()).containsExactly("dagger"));
  }

  @Test
  void enforcesAuthenticationOwnershipAndDistinctFighters() throws Exception {
    String owner = UUID.randomUUID().toString();
    var first = readyFighter(owner, "First", 28, "40");
    var second = readyFighter(owner, "Second", 4, "0");
    var request = post("/api/combat/duels/internal").contentType(MediaType.APPLICATION_JSON)
        .header("Idempotency-Key", UUID.randomUUID().toString())
        .content("""
            {"fighterOneId":"%s","fighterTwoId":"%s","winCondition":"FIRST_BLOOD"}
            """.formatted(first.getId(), second.getId()));
    mvc.perform(request).andExpect(status().isUnauthorized());
    mvc.perform(request.with(user("other-player").roles("player"))).andExpect(status().isNotFound());
    mvc.perform(request.with(user(owner).roles("player")).content("""
        {"fighterOneId":"%s","fighterTwoId":"%s","winCondition":"FIRST_BLOOD"}
        """.formatted(first.getId(), first.getId()))).andExpect(status().isBadRequest());
  }

  @Test
  void resultAndCharacterChangesRollBackTogether() {
    String owner = UUID.randomUUID().toString();
    var first = readyFighter(owner, "First", 28, "40");
    var second = readyFighter(owner, "Second", 4, "0");
    String key = UUID.randomUUID().toString();
    var request = new DuelController.Request(first.getId(), second.getId(), Condition.FIRST_BLOOD);
    try (var dice = mockStatic(Dice.class, CALLS_REAL_METHODS)) {
      dice.when(() -> Dice.roll("1t20")).thenReturn(7);
      DuelResult rolledBack = new TransactionTemplate(transactions).execute(transaction -> {
        DuelResult result = duels.start(owner, key, request);
        transaction.setRollbackOnly();
        return result;
      });
      assertThat(duels.fighters(owner)).allSatisfy(fighter -> assertThat(fighter.ineligibleReason()).isNull());
      assertThat(duels.start(owner, key, request).reference()).isNotEqualTo(rolledBack.reference());
    }
  }

  @Test
  void survivingDefenderKeepsTotalDamageAfterReloadAndReplay() {
    String owner = UUID.randomUUID().toString();
    var attacker = readyFighter(owner, "Attacker", 28, "0");
    var defender = readyFighter(owner, "Defender", 4, "0");
    var entity = records.findByIdAndOwner(defender.getId(), owner).orElseThrow();
    var body = (HumanoidBody) entity.getBody();
    body.getTotal().setMaxHP(20);
    body.getTotal().setCurrentHP(16);
    body.getChest().setMaxHP(8);
    body.getChest().setCurrentHP(8);
    records.save(entity);

    String key = UUID.randomUUID().toString();
    var request = new DuelController.Request(attacker.getId(), defender.getId(), Condition.FIRST_BLOOD);
    try (var dice = mockStatic(Dice.class, CALLS_REAL_METHODS)) {
      dice.when(() -> Dice.roll("1t20")).thenReturn(7);
      dice.when(() -> Dice.roll("1t4+1")).thenReturn(2);
      var result = duels.start(owner, key, request);
      assertThat(result.fighters()).filteredOn(f -> f.id().equals(defender.getId()))
          .singleElement().satisfies(f -> assertThat(f.hp()).isEqualTo(14));
      assertThat(duels.start(owner, key, request)).isEqualTo(result);
    }

    var saved = records.findByIdAndOwner(defender.getId(), owner).orElseThrow();
    assertThat(((HumanoidBody) saved.getBody()).getTotal().getCurrentHP()).isEqualTo(14);
    var total = characters.findCharacterByIdAndOwner(defender.getId(), owner).getBodyParts().get(BodyPartName.TOTAL);
    assertThat(total.getCurrentHP()).isEqualTo(14);
    assertThat(total.getMaxHP()).isEqualTo(20);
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
