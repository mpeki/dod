package dk.dodgame.domain.character;

import static dk.dodgame.util.BaseTestUtil.TEST_OWNER;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import dk.dodgame.data.CharacterDTO;
import dk.dodgame.domain.character.model.AgeGroup;
import dk.dodgame.domain.character.model.DODCharacter;
import dk.dodgame.domain.race.RaceRepository;
import dk.dodgame.domain.race.model.Race;
import dk.dodgame.domain.skill.SkillKey;
import dk.dodgame.system.rule.DroolsService;
import dk.dodgame.util.RandomObjectFiller;
import dk.dodgame.util.character.CharacterMapper;

@SpringBootTest(webEnvironment = WebEnvironment.MOCK)
@AutoConfigureTestDatabase
@Tag("regression")
class DODCharacterServiceCachingTest {

  DODCharacter testCharacter;
  CharacterDTO testCharacterDTO;
  @Autowired
  private CharacterService service;
  @MockitoBean
  private CharacterRepository charRepo;
  @MockitoBean
  private RaceRepository raceRepo;
  @MockitoBean
  private DroolsService ruleService;

  @BeforeEach
  void setup() throws Exception {
    final CharacterMapper modelMapper = new CharacterMapper();
    testCharacter = new RandomObjectFiller().createAndFill(DODCharacter.class);

    testCharacter.setName("kyron");
    testCharacter.setProfession(null);
    testCharacter.setAgeGroup(AgeGroup.MATURE);
    testCharacter.setRace(new Race(null, "human", SkillKey.toSkillKey("common"), null));
    testCharacter.setId("1234");
    testCharacterDTO = modelMapper.map(testCharacter, CharacterDTO.class);

    List<DODCharacter> chars = new ArrayList<>(1);
    chars.add(testCharacter);

    given(charRepo.save(testCharacter)).willReturn(modelMapper.map(testCharacter, DODCharacter.class));
    given(charRepo.findAllByName(anyString())).willReturn(chars);
    given(raceRepo.findByName(anyString())).willReturn(Race.builder().name("human").build());
    given(ruleService.executeRulesFor(testCharacterDTO)).willReturn(1);
    service.createCharacter(testCharacterDTO, TEST_OWNER);
  }

  @Test
  void testCharServiceCache() throws Exception {
    service.getCharactersByName("kyron");
    service.getCharactersByName("kyron");
    service.getCharactersByName("kyron");
    verify(charRepo, times(1)).findAllByName("kyron");
  }

  @Test
  void testCharServiceCacheEviction() throws Exception {
    service.getCharactersByName("kyron");
    service.createCharacter(testCharacterDTO, TEST_OWNER); //This evicts the cache
    service.getCharactersByName("kyron");
    service.getCharactersByName("kyron");
    service.getCharactersByName("kyron");
    service.getCharactersByName("kyron");
    verify(charRepo, times(2)).findAllByName("kyron");
  }
}
