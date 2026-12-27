package dk.dodgame.domain.inventory;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import dk.dodgame.data.ItemDTO;
import dk.dodgame.domain.character.model.*;
import dk.dodgame.domain.character.model.body.*;
import dk.dodgame.domain.item.*;
import dk.dodgame.domain.item.model.ItemType;
import dk.dodgame.util.Dice;
import java.util.HashMap;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("regression")
class DefaultItemActionHandlerTest {
  @org.junit.jupiter.params.ParameterizedTest
  @org.junit.jupiter.params.provider.ValueSource(ints = {1, 6})
  void capsHealingAndRejectsFullHealthWithoutSpendingADose(int roll) {
    var items = mock(ItemService.class);
    when(items.findItemByKey("gul.mennon")).thenReturn(ItemDTO.builder().itemType(ItemType.POTION).build());
    var handler = new DefaultItemActionHandler(items);
    var character = new DODCharacter();
    var body = new HumanoidBody();
    body.setTotal(new BodyPart(10, 9));
    character.setBody(body);
    var stack = CharacterItem.builder().itemKey(new ItemKey("gul.mennon")).quantity(2).build();
    character.setItems(new HashMap<>());
    character.getItems().put("dose", stack);
    try (var dice = mockStatic(Dice.class)) {
      dice.when(() -> Dice.roll("1t6")).thenReturn(roll);
      assertThat(handler.apply(character, stack, ItemAction.CONSUME).restoredKp()).isEqualTo(1);
      assertThat(stack.getQuantity()).isEqualTo(1);
      assertThatThrownBy(() -> handler.apply(character, stack, ItemAction.CONSUME)).isInstanceOf(RuntimeException.class);
      assertThat(stack.getQuantity()).isEqualTo(1);
      dice.verify(() -> Dice.roll("1t6"), times(1));
    }
    assertThat(handler.apply(character, stack, ItemAction.DROP).remainingQuantity()).isZero();
    assertThat(character.getItems()).isEmpty();
    assertThat(body.getTotal().getCurrentHP()).isEqualTo(10);
  }
}
