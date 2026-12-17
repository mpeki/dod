package dk.dodgame.domain.actions;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import dk.dodgame.BaseControllerTest;
import dk.dodgame.data.CharacterDTO;
import dk.dodgame.data.RaceDTO;
import dk.dodgame.data.SkillDTO;
import dk.dodgame.domain.action.CharacterActionService;
import dk.dodgame.domain.action.model.*;
import dk.dodgame.domain.character.CharacterService;
import dk.dodgame.domain.character.model.AgeGroup;
import dk.dodgame.domain.skill.SkillNotFoundException;
import dk.dodgame.domain.skill.SkillService;

@Tag("regression")
class CharacterActionControllerTest extends BaseControllerTest {

  @MockitoBean
  private CharacterActionService actionService;
  @MockitoBean
  private CharacterService characterService;
  @MockitoBean
  private SkillService skillService;

  @Test
  @WithMockUser(username = "player", password = "player", roles = {"player"})
  void trainSkill() throws Exception {
    CharacterDTO testBeing = CharacterDTO
        .builder()
        .id("testid")
        .name("hans")
        .race(RaceDTO.builder().name("human").build())
        .ageGroup(AgeGroup.MATURE)
        .build();
    SkillDTO skill = SkillDTO.builder().build();
    given(skillService.findSkillByKey("primary.weapon")).willReturn(skill);
    given(characterService.findCharacterByIdAndOwner("testid", "player")).willReturn(testBeing);
    given(actionService.doAction(argThat(action -> action instanceof SkillTrainingAction training
        && training.getActor() == testBeing
        && training.getSkill() == skill
        && "primary.weapon".equals(training.getSkillKey())
        && training.getType() == Type.SKILL_TRAINING
        && training.getDifficulty() == Difficulty.NORMAL)))
        .willAnswer(invocation -> invocation.getArgument(0, SkillTrainingAction.class).toBuilder()
            .actionResult(ActionResult.SUCCESS)
            .resultDescription(ActionResultDescription.builder().actionResult("test action success!").build())
            .build());

    mockMvc
        .perform(MockMvcRequestBuilders.post("/api/action/training/char/testid/skill/primary.weapon"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.actionResult").value("SUCCESS"))
        .andExpect(jsonPath("$.resultDescription.actionResult").value("test action success!"));

    verify(characterService).save(testBeing, "player");
  }

  @Test
  @WithMockUser(username = "player", password = "player", roles = {"player"})
  void trainNonSkill() throws Exception {
    given(skillService.findSkillByKey(anyString())).willThrow(new SkillNotFoundException());
    mockMvc
        .perform(MockMvcRequestBuilders.post("/api/action/training/char/1/skill/no-a-skill"))
        .andExpect(status().isNotFound());
  }
}