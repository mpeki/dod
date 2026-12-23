package dk.dodgame.domain.trade;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import dk.dodgame.data.ItemDTO;
import dk.dodgame.domain.character.model.*;
import dk.dodgame.domain.item.*;
import java.util.HashMap;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("regression")
class InventoryPotionTradeTest {
  private final ItemService definitions = mock(ItemService.class);
  private final InventoryPotionTrade trading = new InventoryPotionTrade(definitions);

  private DODCharacter character(int silver, int potions) {
    var result = new DODCharacter();
    result.setState(CharacterState.READY_TO_PLAY);
    result.setItems(new HashMap<>());
    result.getItems().put("silver", CharacterItem.builder().itemKey(new ItemKey("silver"))
        .quantity(silver).build());
    result.getItems().put("gul.mennon", CharacterItem.builder().itemKey(new ItemKey("gul.mennon"))
        .quantity(potions).build());
    return result;
  }

  @Test
  void rejectsInsufficientFundsBeforeChangingEitherInventory() {
    when(definitions.findItemByKey("gul.mennon")).thenReturn(ItemDTO.builder().price(12.0).build());
    var buyer = character(11, 0);
    var seller = character(100, 5);
    assertThatThrownBy(() -> trading.exchange(new PotionTrade.Trade(buyer, seller, PotionTrade.Product.GUL_MENNON)))
        .isInstanceOf(InsufficientFundsException.class);
    assertThat(buyer.getItems().get("silver").getQuantity()).isEqualTo(11);
    assertThat(seller.getItems().get("silver").getQuantity()).isEqualTo(100);
    assertThat(seller.getItems().get("gul.mennon").getQuantity()).isEqualTo(5);
  }

  @Test
  void movesOnePotionAndEqualPaymentBetweenCharacters() {
    for (String key : new String[]{"gold", "silver", "copper", "gul.mennon"}) {
      when(definitions.findItemByKey(key)).thenReturn(ItemDTO.builder().price(12.0).weight(0.1).build());
    }
    var buyer = character(12, 0);
    var seller = character(100, 5);
    trading.exchange(new PotionTrade.Trade(buyer, seller, PotionTrade.Product.GUL_MENNON));
    assertThat(buyer.getItems().get("silver").getQuantity()).isZero();
    assertThat(buyer.getItems().get("gul.mennon").getQuantity()).isEqualTo(1);
    assertThat(seller.getItems().get("gul.mennon").getQuantity()).isEqualTo(4);
    assertThat(seller.getItems().values().stream().filter(i -> i.getItemKey().getKeyValue().equals("gold"))
        .mapToInt(CharacterItem::getQuantity).sum()).isEqualTo(11);
    assertThat(seller.getItems().get("silver").getQuantity()).isEqualTo(2);
  }
}
