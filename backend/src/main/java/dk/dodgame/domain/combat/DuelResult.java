package dk.dodgame.domain.combat;

import dk.dodgame.data.combat.DuelState.Condition;
import dk.dodgame.data.combat.DuelState.Event;
import dk.dodgame.data.combat.DuelState.Reason;
import dk.dodgame.domain.character.model.body.BodyPartName;
import java.util.List;
import java.util.Map;

public record DuelResult(String reference, Condition winCondition, String winnerId, Reason reason,
                         int turnCount, Map<String, Integer> scores, List<FighterSummary> fighters,
                         List<Event> events, boolean woodenWeapons) {
  public record FighterSummary(String id, String name, String state, int hp, int maxHP,
                               List<Wound> wounds, List<String> lostWeapons) {}

  public record Wound(BodyPartName bodyPart, int hp, int maxHP, int percentLeft) {}
}
