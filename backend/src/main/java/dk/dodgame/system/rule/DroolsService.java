package dk.dodgame.system.rule;

import java.util.List;

import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.kie.api.runtime.rule.AgendaFilter;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

import dk.dodgame.data.DODFact;
import dk.dodgame.domain.item.ItemService;
import dk.dodgame.domain.skill.SkillService;

@Service
@Slf4j
public class DroolsService {

	private final KieContainer kieContainer;
	private final SkillService skillService;
	private final ItemService itemService;

  public DroolsService(SkillService skillService, ItemService itemService, KieContainer kieContainer) {
    this.skillService = skillService;
    this.itemService = itemService;
    this.kieContainer = kieContainer;
  }

	public int executeRulesFor(DODFact fact) {
		return executeRulesFor(List.of(fact), null);
	}

	public int executeGroupFlowRulesFor(List<DODFact> dodFacts, String... agendaGroups) {
    return executeGroupFlowRulesFor(dodFacts, -1, agendaGroups);
  }

  public int executeGroupFlowRulesFor(List<DODFact> dodFacts, int maxFirings, String... agendaGroups) {
		KieSession kieSession = kieContainer.newKieSession();
		try {
			kieSession.addEventListener(new LoggingAgendaEventListener());
//		kieSession.addEventListener(new DebugAgendaEventListener());          // agenda tracing
//		kieSession.addEventListener(new DebugRuleRuntimeEventListener());
			kieSession.setGlobal("skillService", skillService);
			kieSession.setGlobal("itemService", itemService);

			for (String ruleFlowGroup : agendaGroups) {
				kieSession.getAgenda().getAgendaGroup(ruleFlowGroup).setFocus();
			}
			for (DODFact dodFact : dodFacts) {
				kieSession.insert(dodFact);
			}
			return kieSession.fireAllRules(maxFirings);
		} finally {
			kieSession.dispose();
		}
	}

	public int executeRulesFor(List<DODFact> dodFacts, AgendaFilter filter) {
		KieSession kieSession = kieContainer.newKieSession();
		try {
			log.debug("KieSession created - listing rules in session: ");
/*
		for (KiePackage kiePackage : kieSession.getKieBase().getKiePackages()) {
			for (Rule rule : kiePackage.getRules()) {
				log.trace("Package: " + kiePackage + " rule: " + rule.getName());
			}
		}
*/
			kieSession.addEventListener(new LoggingAgendaEventListener());
			kieSession.setGlobal("itemService", itemService);
			kieSession.setGlobal("skillService", skillService);
			for (DODFact dodFact : dodFacts) {
				kieSession.insert(dodFact);
			}
			return kieSession.fireAllRules(filter);
		} finally {
			kieSession.dispose();
		}
	}
}
