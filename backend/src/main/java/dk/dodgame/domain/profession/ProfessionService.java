package dk.dodgame.domain.profession;

import dk.dodgame.data.CharacterDTO;
import dk.dodgame.data.ProfessionDTO;
import dk.dodgame.domain.changerequest.model.ChangeRequest;
import dk.dodgame.domain.changerequest.model.ChangeType;
import dk.dodgame.domain.skill.SkillService;
import dk.dodgame.domain.skill.model.Skill;
import dk.dodgame.system.rule.DroolsService;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProfessionService {
  private final ProfessionRepository repository;
  private final SkillService skillService;
  private final DroolsService rules;

  public List<ProfessionDTO> list() {
    return repository.findAll(Sort.by("name")).stream()
        .filter(profession -> !profession.getName().equals("alchemist"))
        .map(profession -> new ProfessionDTO(profession.getName(), profession.getSkills().stream()
            .map(skill -> skill.getKey().getKeyValue()).sorted().toList()))
        .toList();
  }

  public void allocateStartingSkills(CharacterDTO character) {
    if (character.getProfession() == null) {
      return;
    }
    Profession profession = repository.findById(character.getProfession())
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown profession"));
    character.setProfession(profession.getName());
    if (profession.getSkills().isEmpty()) {
      return;
    }

    int budget = character.getBaseSkillPoints() / profession.getSkills().size();
    List<Skill> skills = profession.getSkills().stream()
        .sorted(Comparator.comparing(skill -> skill.getKey().getKeyValue())).toList();
    for (Skill skill : skills) {
      String key = skill.getKey().getKeyValue();
      if (character.getSkills().containsKey(key)
          || skill.getDeniedRaces().stream().anyMatch(race -> race.getName().equals(character.getRace().getName()))) {
        continue;
      }

      var prices = SkillService.getNewSkillPriceRange(character, skillService.findSkillByKey(skill.getKey()));
      for (int value = prices.size() - 1; value > 0; value--) {
        if (prices.get(value) <= budget) {
          ChangeRequest purchase = ChangeRequest.builder()
              .changeType(ChangeType.NEW_SKILL)
              .changeKey(skill.getKey())
              .modifier(value)
              .build();
          rules.executeGroupFlowRulesFor(List.of(character, purchase), ChangeType.NEW_SKILL.changeRuleSet);
          break;
        }
      }
    }
  }
}
