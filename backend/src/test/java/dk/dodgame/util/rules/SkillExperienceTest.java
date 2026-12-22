package dk.dodgame.util.rules;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mockStatic;

import dk.dodgame.data.CharacterSkillDTO;
import dk.dodgame.domain.action.model.ActionResult;
import dk.dodgame.util.Dice;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("regression")
class SkillExperienceTest {
  @Test
  void firstOrdinarySuccessAwardsOnceAndFailurePreservesEligibility() {
    var skill = new CharacterSkillDTO();
    assertThat(SkillRules.awardExperience(skill, ActionResult.FAILURE)).isZero();
    assertThat(skill.getLastUsed()).isNull();
    assertThat(SkillRules.awardExperience(skill, ActionResult.SUCCESS)).isEqualTo(1);
    assertThat(skill.getLastUsed()).isNotNull();
    assertThat(SkillRules.awardExperience(skill, ActionResult.SUCCESS)).isZero();
    assertThat(skill.getExperience()).isEqualTo(1);
  }

  @Test
  void exceptionalResultsAwardTheirOwnDiceWithoutAFirstUseBonus() {
    var skill = new CharacterSkillDTO();
    try (var dice = mockStatic(Dice.class)) {
      dice.when(() -> Dice.roll("1t4")).thenReturn(4);
      dice.when(() -> Dice.roll("1t3")).thenReturn(3);
      assertThat(SkillRules.awardExperience(skill, ActionResult.PERFECT)).isEqualTo(4);
      assertThat(SkillRules.awardExperience(skill, ActionResult.MASTERFUL)).isEqualTo(3);
      assertThat(skill.getExperience()).isEqualTo(7);
    }
  }
}
