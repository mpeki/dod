package dk.dodgame.domain.inventory;

import dk.dodgame.domain.character.model.CharacterItem;
import dk.dodgame.domain.character.model.DODCharacter;
import dk.dodgame.domain.character.model.body.HumanoidBody;
import dk.dodgame.domain.item.ItemService;
import dk.dodgame.domain.item.model.ItemType;
import dk.dodgame.util.Dice;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/** Mutates only the managed inventory and body inside ItemActionService's transaction. */
@Component
@RequiredArgsConstructor
public class DefaultItemActionHandler implements ItemAction.Handler {
  private final ItemService items;

  @Override
  public ItemAction.Result apply(DODCharacter character, CharacterItem stack, ItemAction action) {
    var definition = items.findItemByKey(stack.getItemKey().getKeyValue());
    if (definition.getItemType() == ItemType.COIN) {
      throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "Coins cannot be used here");
    }
    int healed = 0;
    if (action == ItemAction.CONSUME) {
      if (!"gul.mennon".equals(stack.getItemKey().getKeyValue()) ||
          !(character.getBody() instanceof HumanoidBody body)) {
        throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "Item cannot be consumed");
      }
      var hp = body.getTotal();
      if (hp == null || hp.getCurrentHP() == null || hp.getMaxHP() == null || hp.getCurrentHP() >= hp.getMaxHP()) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "No healing needed");
      }
      healed = Math.min(Dice.roll("1t6"), hp.getMaxHP() - hp.getCurrentHP());
      hp.setCurrentHP(hp.getCurrentHP() + healed);
    }
    String key = character.getItems().entrySet().stream().filter(e -> e.getValue() == stack)
        .map(java.util.Map.Entry::getKey).findFirst().orElseThrow();
    stack.setQuantity(stack.getQuantity() - 1);
    if (stack.getQuantity() == 0) character.getItems().remove(key);
    return new ItemAction.Result(key, stack.getQuantity(), healed);
  }
}
