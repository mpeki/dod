package dk.dodgame.domain.inventory;

import dk.dodgame.domain.character.CharacterRepository;
import dk.dodgame.domain.character.HPChangeEvent;
import dk.dodgame.domain.character.model.CharacterState;
import dk.dodgame.domain.inventory.ItemAction.Request;
import dk.dodgame.domain.inventory.ItemAction.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "dodgame.item-actions.enabled", havingValue = "true", matchIfMissing = true)
public class ItemActionService {
  private final CharacterRepository characters;
  private final ItemAction.Handler handler;
  private final ApplicationEventPublisher events;

  @Transactional
  public Result execute(String owner, String id, Request request) {
    var character = characters.findLockedByIdAndOwnerAndNpcFalse(id, owner)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    if (!CharacterState.isActive(character.getState())) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Character is not ready");
    }
    var stack = character.getItems().get(request.itemName());
    if (stack == null || stack.getQuantity() < 1) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Item no longer available");
    }
    var result = handler.apply(character, stack, request.action());
    if (result.restoredKp() > 0) {
      events.publishEvent(new HPChangeEvent(character));
    }
    events.publishEvent(new InventoryChanged(id));
    return result;
  }

  record InventoryChanged(String characterId) {}

  @TransactionalEventListener
  @CacheEvict(value = "characters", allEntries = true)
  public void refreshCharacters(InventoryChanged event) {}
}
