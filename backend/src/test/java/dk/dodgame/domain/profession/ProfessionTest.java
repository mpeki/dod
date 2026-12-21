package dk.dodgame.domain.profession;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dk.dodgame.BaseControllerTest;
import dk.dodgame.data.CharacterDTO;
import dk.dodgame.data.CharacterSkillDTO;
import dk.dodgame.data.RaceDTO;
import dk.dodgame.domain.character.CharacterFactory;
import dk.dodgame.domain.character.CharacterService;
import dk.dodgame.domain.skill.SkillService;
import jakarta.persistence.EntityManager;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Tag("regression")
@Transactional
class ProfessionTest extends BaseControllerTest {
  @Autowired
  private CharacterService characters;
  @Autowired
  private CharacterFactory factory;
  @Autowired
  private ProfessionService professions;
  @Autowired
  private EntityManager entityManager;

  @Test
  void listsSeededProfessionsAndSkills() throws Exception {
    mockMvc.perform(get("/api/profession"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].name").value("hunter"))
        .andExpect(jsonPath("$[0].skills[0]").value("hunting"))
        .andExpect(jsonPath("$[1].name").value("warrior"));
  }

  @Test
  void allocatesAndPersistsHunterSkillsWithinEqualShares() {
    String owner = "profession-test";
    CharacterDTO created = characters.createCharacter(CharacterDTO.builder()
        .name("Test Hunter").race(new RaceDTO("human")).hero(true).profession("hunter").build(), owner);
    assertThat(created.getSkills()).containsKeys("hunting", "tracking", "survival.general", "sneak");
    List<CharacterSkillDTO> purchased = List.of("hunting", "tracking", "survival.general", "sneak")
        .stream().map(created.getSkills()::get).toList();
    int startingPoints = created.getBaseSkillPoints()
        + purchased.stream().mapToInt(CharacterSkillDTO::getSkillPointsSpent).sum();
    int share = startingPoints / purchased.size();
    assertThat(created.getBaseSkillPoints()).isGreaterThanOrEqualTo(startingPoints % purchased.size());
    for (CharacterSkillDTO skill : purchased) {
      var prices = SkillService.getNewSkillPriceRange(created, skill.getSkill());
      assertThat(skill.getSkillPointsSpent()).isEqualTo(prices.get(skill.getFv())).isLessThanOrEqualTo(share);
      assertThat(prices.subList(skill.getFv() + 1, prices.size())).allMatch(price -> price > share);
    }

    entityManager.flush();
    entityManager.clear();
    CharacterDTO saved = characters.findCharacterByIdAndOwner(created.getId(), owner);
    assertThat(saved.getProfession()).isEqualTo("hunter");
    assertThat(saved.getBaseSkillPoints()).isEqualTo(created.getBaseSkillPoints());
    assertThat(saved.getSkills()).containsKeys("hunting", "tracking", "survival.general", "sneak");
  }

  @Test
  void retainsPointsWhenNoSkillIsAffordable() {
    CharacterDTO character = factory.createCharacterDTO(CharacterDTO.builder()
        .name("Test Hunter").race(new RaceDTO("human")).build());
    character.setProfession("hunter");
    character.setBaseSkillPoints(3);

    professions.allocateStartingSkills(character);

    assertThat(character.getBaseSkillPoints()).isEqualTo(3);
    assertThat(character.getSkills()).doesNotContainKeys("hunting", "tracking", "survival.general", "sneak");
  }

  @Test
  void rejectsUnknownProfession() {
    CharacterDTO request = CharacterDTO.builder()
        .name("Test Character").race(new RaceDTO("human")).profession("unknown").build();
    assertThatThrownBy(() -> characters.createCharacter(request, "profession-test"))
        .isInstanceOf(ResponseStatusException.class)
        .hasMessageContaining("400 BAD_REQUEST");
  }
}
