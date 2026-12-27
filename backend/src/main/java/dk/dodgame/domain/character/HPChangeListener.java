package dk.dodgame.domain.character;

import dk.dodgame.domain.character.model.BaseTraitName;
import dk.dodgame.domain.character.model.CharacterState;
import dk.dodgame.domain.character.model.body.HumanoidBody;
import dk.dodgame.util.character.CharacterUtil;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class HPChangeListener {

  /** Reconcile state in the same transaction as the HP change. */
  @EventListener
  public void onHPChange(HPChangeEvent event) {
    var character = event.character();
    if (!CharacterState.isActive(character.getState()) || !(character.getBody() instanceof HumanoidBody body)) {
      return;
    }
    int constitution = character.getBaseTraits().get(BaseTraitName.CONSTITUTION).getCurrentValue();
    var state = CharacterUtil.determineCharacterState(constitution, body);
    // Combat rules return IN_PLAY for a healthy character, but recovery cannot start a duel.
    if (state == CharacterState.IN_PLAY && character.getState() != CharacterState.IN_PLAY) {
      state = CharacterState.READY_TO_PLAY;
    }
    character.setState(state);
  }
}
