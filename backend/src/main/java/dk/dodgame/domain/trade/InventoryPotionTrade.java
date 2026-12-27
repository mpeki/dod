package dk.dodgame.domain.trade;

import dk.dodgame.domain.character.model.*;
import dk.dodgame.domain.item.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class InventoryPotionTrade implements PotionTrade {
  private final ItemService items;
  private final List<CharacterState> canBuy = List.of(CharacterState.READY_TO_PLAY, CharacterState.INCAPACITATED);
  private final List<CharacterState> canSell = List.of(CharacterState.READY_TO_PLAY);

  @Override
  public List<Offer> offers(DODCharacter seller) {
    return Arrays.stream(Product.values()).map(product -> new Offer(product,
        items.findItemByKey(product.key()).getPrice(), quantity(seller, product.key()))).toList();
  }

  @Override
  public void exchange(Trade trade) {
    var buyer = trade.buyer();
    var seller = trade.seller();
    if (!CharacterState.isActive(buyer.getState())) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Character is not ready to trade");
    }
    String key = trade.product().key();
    double cataloguePrice = items.findItemByKey(key).getPrice();
    if (!Double.isFinite(cataloguePrice) || cataloguePrice <= 0) {
      throw new IllegalStateException("Potion price must be positive");
    }
    int price = Math.toIntExact(Math.round(cataloguePrice * 10));
    if (quantity(seller, key) < 1) throw new OutOfStockException();
    int funds = quantity(buyer, "gold") * 100 + quantity(buyer, "silver") * 10 + quantity(buyer, "copper");
    if (funds < price) throw new InsufficientFundsException();
    int sellerFunds = quantity(seller, "gold") * 100 + quantity(seller, "silver") * 10 + quantity(seller, "copper");
    coins(buyer, funds - price);
    coins(seller, sellerFunds + price);
    change(seller, key, -1);
    change(buyer, key, 1);
  }

  private int quantity(DODCharacter character, String key) {
    return character.getItems().values().stream().filter(i -> key.equals(i.getItemKey().getKeyValue()))
        .mapToInt(CharacterItem::getQuantity).sum();
  }

  private void coins(DODCharacter character, int copper) {
    set(character, "gold", copper / 100);
    set(character, "silver", copper % 100 / 10);
    set(character, "copper", copper % 10);
  }

  private void set(DODCharacter character, String key, int quantity) {
    change(character, key, quantity - quantity(character, key));
  }

  private void change(DODCharacter character, String key, int delta) {
    var stacks = character.getItems().values().stream()
        .filter(i -> key.equals(i.getItemKey().getKeyValue())).toList();
    if (delta < 0) {
      int remaining = -delta;
      for (var stack : stacks) {
        int removed = Math.min(remaining, stack.getQuantity());
        stack.setQuantity(stack.getQuantity() - removed);
        remaining -= removed;
      }
    } else if (delta > 0) {
      if (!stacks.isEmpty()) stacks.getFirst().setQuantity(stacks.getFirst().getQuantity() + delta);
      else {
        var definition = items.findItemByKey(key);
        String name = key + "_" + UUID.randomUUID();
        character.getItems().put(name, CharacterItem.builder().itemName(name).itemKey(new ItemKey(key))
            .quantity(delta).currentPrice(definition.getPrice()).currentWeight(definition.getWeight()).build());
      }
    }
  }
}
