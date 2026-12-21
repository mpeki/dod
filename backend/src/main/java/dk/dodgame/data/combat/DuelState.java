package dk.dodgame.data.combat;

import dk.dodgame.data.CharacterDTO;
import dk.dodgame.domain.character.model.CharacterState;
import dk.dodgame.domain.character.model.body.BodyPartName;
import dk.dodgame.util.rules.FightRules;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Getter;

@Getter
public final class DuelState {
  private static final int TURN_LIMIT = 100;

  public enum Condition { FIRST_STRIKE, THREE_STRIKES, FIRST_BLOOD, TO_THE_DEATH }

  public enum Reason { FIRST_STRIKE, THREE_STRIKES, FIRST_BLOOD, DEATH, STOPPAGE, BOTH_DEAD, BOTH_DOWN, STALEMATE, TURN_LIMIT }

  public enum EventType { HIT, MISS, BLOCK, BLEEDING, WEAPON_LOST }

  public record Event(int turn, EventType type, String actorId, String targetId,
                      BodyPartName bodyPart, Integer damage, String itemName,
                      SkillCheck attackCheck, SkillCheck blockCheck) {
    public Event(int turn, EventType type, String actorId, String targetId,
                 BodyPartName bodyPart, Integer damage, String itemName) {
      this(turn, type, actorId, targetId, bodyPart, damage, itemName, null, null);
    }
  }

  public record SkillCheck(dk.dodgame.domain.action.model.ActionResult grade, int points) {}

  private final Condition condition;
  private final boolean woodenWeapons;
  private final Map<String, Integer> scores = new LinkedHashMap<>();
  private final List<Event> events = new ArrayList<>();
  private String winnerId;
  private Reason reason;

  public DuelState(Condition condition, List<String> fighterIds) {
    this(condition, fighterIds, false);
  }

  public DuelState(Condition condition, List<String> fighterIds, boolean woodenWeapons) {
    this.woodenWeapons = woodenWeapons;
    this.condition = condition;
    fighterIds.forEach(id -> scores.put(id, 0));
  }

  public void recordAttack(Fight fight, EventType type, Fighter attacker, Fighter target,
                           BodyPartName bodyPart, Integer damage) {
    recordAttack(fight, type, attacker, target, bodyPart, damage, null, null);
  }

  public void recordAttack(Fight fight, EventType type, Fighter attacker, Fighter target,
                           BodyPartName bodyPart, Integer damage, SkillCheck attackCheck, SkillCheck blockCheck) {
    String attackerId = attacker.getFighterId();
    events.add(new Event(fight.getTurnCounter() + 1, type, attackerId, target.getFighterId(),
        bodyPart, damage, null, attackCheck, blockCheck));
    if (type == EventType.HIT) {
      int score = scores.merge(attackerId, 1, Integer::sum);
      if (condition == Condition.FIRST_STRIKE) {
        finish(fight, attackerId, Reason.FIRST_STRIKE);
      } else if (condition == Condition.THREE_STRIKES && score >= 3) {
        finish(fight, attackerId, Reason.THREE_STRIKES);
      } else if (condition == Condition.FIRST_BLOOD && damage > 0) {
        finish(fight, attackerId, Reason.FIRST_BLOOD);
      } else {
        checkFighters(fight);
      }
    }
  }

  public void recordWeaponLoss(Fight fight, Fighter fighter, BodyPartName bodyPart, String itemName) {
    events.add(new Event(fight.getTurnCounter() + 1, EventType.WEAPON_LOST, fighter.getFighterId(),
        null, bodyPart, null, itemName));
  }

  public void recordBleeding(Fight fight, CharacterDTO character, int damage) {
    events.add(new Event(fight.getTurnCounter(), EventType.BLEEDING, character.getId(), null, null, damage, null));
  }

  public void endTurn(Fight fight) {
    checkFighters(fight);
    if (reason != null) {
      return;
    }
    boolean canAttack = fight.getListCharacters().stream().anyMatch(character ->
        character.getState() == CharacterState.IN_PLAY && FightRules.getPrimaryWeapon(character) != null);
    boolean canBleed = fight.getListCharacters().stream().anyMatch(character ->
        character.getState() != CharacterState.DEAD && character.getBleeding() > 0);
    if (!canAttack && !canBleed) {
      finish(fight, null, Reason.STALEMATE);
    } else if (fight.getTurnCounter() >= TURN_LIMIT) {
      finish(fight, null, Reason.TURN_LIMIT);
    }
  }

  private void checkFighters(Fight fight) {
    List<CharacterDTO> survivors = fight.getListCharacters().stream()
        .filter(character -> character.getState() != CharacterState.DEAD).toList();
    if (survivors.isEmpty()) {
      finish(fight, null, Reason.BOTH_DEAD);
    } else if (survivors.size() == 1) {
      finish(fight, survivors.getFirst().getId(), Reason.DEATH);
    } else if (condition != Condition.TO_THE_DEATH) {
      List<CharacterDTO> standing = survivors.stream()
          .filter(character -> character.getState() == CharacterState.IN_PLAY).toList();
      if (standing.isEmpty()) {
        finish(fight, null, Reason.BOTH_DOWN);
      } else if (standing.size() == 1) {
        finish(fight, standing.getFirst().getId(), Reason.STOPPAGE);
      }
    }
  }

  private void finish(Fight fight, String winner, Reason outcome) {
    winnerId = winner;
    reason = outcome;
    fight.setFightPhase(FightState.DONE);
  }
}
