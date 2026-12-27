package dk.dodgame.domain.items;

import static org.assertj.core.api.Assertions.assertThat;
import dk.dodgame.data.*;
import dk.dodgame.domain.character.model.CharacterState;
import dk.dodgame.domain.changerequest.model.ChangeStatus;
import dk.dodgame.domain.item.ItemKey;
import dk.dodgame.domain.item.model.Coin;
import dk.dodgame.domain.item.model.ItemType;
import dk.dodgame.util.item.PaymentHandler;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@Tag("regression")
class EquipmentPaymentTest {
  @ParameterizedTest
  @EnumSource(value = CharacterState.class, names = {"INIT_COMPLETE", "READY_TO_PLAY"})
  void buysTwoFractionallyPricedSaleUnits(CharacterState state) {
    var buyer = CharacterDTO.builder().state(state).build();
    buyer.addCoins(10, Coin.SILVER_PIECE);
    var oil = ItemDTO.builder().itemKey(ItemKey.toItemKey("lamp.oil"))
        .itemType(ItemType.EQUIPMENT).weight(0.5).price(2.5).build();
    var payment = PaymentDTO.builder().payingParty(buyer).silver(5).build();
    PaymentHandler.setPaymentItems(payment, oil, 2);
    PaymentHandler.handleCharacterCreationPayment(payment);
    assertThat(payment.getStatus()).isEqualTo(ChangeStatus.APPROVED);
    assertThat(buyer.getAmountOf(Coin.SILVER_PIECE)).isEqualTo(5);
    assertThat(buyer.getItems().values().stream().filter(i -> i.getItem().getItemType() == ItemType.EQUIPMENT))
        .hasSize(2).allSatisfy(i -> assertThat(i.getCurrentWeight()).isEqualTo(0.5));
  }

  @ParameterizedTest
  @EnumSource(value = CharacterState.class, names = {"INIT_COMPLETE", "READY_TO_PLAY"})
  void acceptsCopperAndRejectsInvalidQuantityWithoutMutation(CharacterState state) {
    var buyer = CharacterDTO.builder().state(state).build();
    buyer.addCoins(25, Coin.COPPER_PIECE);
    var oil = ItemDTO.builder().itemKey(ItemKey.toItemKey("lamp.oil"))
        .itemType(ItemType.EQUIPMENT).weight(0.5).price(2.5).build();
    var invalid = PaymentDTO.builder().payingParty(buyer).copper(25).build();
    PaymentHandler.setPaymentItems(invalid, oil, 11);
    PaymentHandler.handleCharacterCreationPayment(invalid);
    assertThat(invalid.getStatus()).isEqualTo(ChangeStatus.REJECTED);
    assertThat(buyer.getAmountOf(Coin.COPPER_PIECE)).isEqualTo(25);
    var payment = PaymentDTO.builder().payingParty(buyer).copper(25).build();
    PaymentHandler.setPaymentItems(payment, oil, 1);
    PaymentHandler.handleCharacterCreationPayment(payment);
    assertThat(payment.getStatus()).isEqualTo(ChangeStatus.APPROVED);
    assertThat(buyer.getAmountOf(Coin.COPPER_PIECE)).isZero();
  }
}
