package dk.dodgame.domain.combat;

import java.util.List;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

import dk.dodgame.data.DODFact;
import dk.dodgame.data.combat.Fight;
import dk.dodgame.data.combat.FightState;
import dk.dodgame.system.rule.DroolsService;

@Service
@Slf4j
public class AutoCombatService {
  private static final int MAX_DUEL_RULE_FIRINGS = 4096;
	private final DroolsService ruleService;

	public AutoCombatService(DroolsService ruleService) {
		this.ruleService = ruleService;
	}

	/**
	 * Executes the static auto fight rules until all supplied fights have
	 * reached {@link FightState#DONE}. Each iteration creates a new Drools
	 * session via {@link DroolsService#executeGroupFlowRulesFor} because a
	 * single session does not re-trigger the "New Turn" rule after the
	 * "End Turn" rule updates the fight.
	 */
	@Transactional
	//    @RabbitListener(queues = RabbitConfig.QUEUE_NAME)
	public void beginAutoFight(Fight... fights) {
    List<DODFact> ongoing = List.of(fights);
    boolean bounded = java.util.Arrays.stream(fights).anyMatch(fight -> fight.getDuel() != null);
    int remainingFirings = MAX_DUEL_RULE_FIRINGS;
    while (java.util.Arrays.stream(fights).anyMatch(fight -> fight.getFightPhase() != FightState.DONE)) {
      if (!bounded) {
        ruleService.executeGroupFlowRulesFor(ongoing, "static-auto-fight");
        continue;
      }
      int fired = ruleService.executeGroupFlowRulesFor(ongoing, remainingFirings, "static-auto-fight");
      remainingFirings -= fired;
      if (fired == 0 || remainingFirings <= 0) {
        throw new IllegalStateException("Duel did not complete within the combat rule limit");
      }
    }
		log.debug("Auto fight completed");
	}
}
