package dk.dodgame.domain.combat;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import dk.dodgame.data.CharacterDTO;
import dk.dodgame.data.RaceDTO;
import dk.dodgame.data.combat.DuelState.Condition;
import dk.dodgame.domain.character.CharacterRepository;
import dk.dodgame.domain.character.CharacterService;
import dk.dodgame.domain.character.model.BaseTraitName;
import dk.dodgame.domain.character.model.CharacterItem;
import dk.dodgame.domain.character.model.CharacterState;
import dk.dodgame.domain.character.model.FavoriteHand;
import dk.dodgame.domain.character.model.ItemLocation;
import dk.dodgame.domain.item.ItemKey;
import dk.dodgame.util.Dice;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import dk.dodgame.domain.character.model.CharacterSkill;
import dk.dodgame.domain.skill.SkillKey;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@SpringBootTest
@Tag("regression")
class DuelExperienceTest {
  @Autowired private CharacterService characters;
  @Autowired private CharacterRepository records;
  @Autowired private DuelService duels;

  @ParameterizedTest
  @ValueSource(strings = {"primary.weapon", "secondary.weapon"})
  void trainedWeaponEarnsExperienceAfterReloadAndReplay(String slot) {
    String owner = UUID.randomUUID().toString();
    var first = readyFighter(owner, "Attacker", 28, "0");
    var second = readyFighter(owner, "Defender", 4, "0");
    var entity = records.findByIdAndOwner(first.getId(), owner).orElseThrow();
    entity.getSkills().put(slot, CharacterSkill.builder().skillKey(SkillKey.toSkillKey(slot))
        .itemKey(ItemKey.toItemKey("dagger")).fv(15).experience(6).build());
    records.save(entity);
    String key = UUID.randomUUID().toString();
    var request = new DuelController.Request(first.getId(), second.getId(), Condition.FIRST_STRIKE, true);
    DuelResult result;
    try (var dice = mockStatic(Dice.class, CALLS_REAL_METHODS)) {
      dice.when(() -> Dice.roll("1t20")).thenReturn(7);
      result = duels.start(owner, key, request);
    }
    assertThat(result.events().getFirst().attackCheck().points()).isEqualTo(1);
    var saved = records.findByIdAndOwner(first.getId(), owner).orElseThrow().getSkills().get(slot);
    assertThat(saved.getExperience()).isEqualTo(7);
    assertThat(saved.getLastUsed()).isNotNull();
    assertThat(duels.start(owner, key, request)).isEqualTo(result);
    assertThat(characters.findCharacterByIdAndOwner(first.getId(), owner).getSkill(slot).getExperience())
        .isEqualTo(7);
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
