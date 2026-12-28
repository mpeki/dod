package dk.dodgame.domain.items;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dk.dodgame.data.CharacterDTO;
import dk.dodgame.data.ItemDTO;
import dk.dodgame.data.PaymentDTO;
import dk.dodgame.domain.character.model.CharacterState;
import dk.dodgame.domain.changerequest.model.ChangeStatus;
import dk.dodgame.domain.changerequest.model.ChangeStatusLabel;
import dk.dodgame.domain.item.ItemKey;
import dk.dodgame.domain.item.model.Coin;
import dk.dodgame.util.item.PaymentHandler;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

@Tag("regression")
class EquipmentPurchaseValidationTest {
  @ParameterizedTest
  @CsvSource({"1,1", "10,10", "0,0", "-1,0", "11,0", "1.5,0", "2147483648,0", "bad,0"})
  void validatesQuantityBeforeConstructingPurchasedItems(String supplied, int expected) {
    assertThat(PaymentHandler.purchaseQuantity(supplied)).isEqualTo(expected);
  }

  @ParameterizedTest
  @NullAndEmptySource
  void rejectsMissingQuantity(String supplied) {
    assertThat(PaymentHandler.purchaseQuantity(supplied)).isZero();
  }

  @ParameterizedTest
  @ValueSource(ints = {0, -1, 11})
  void rejectsInvalidCountsWithoutCharging(int quantity) {
    var payment = payment();
    PaymentHandler.setPaymentItems(payment, item(), quantity);
    PaymentHandler.handlePurchasePayment(payment);
    assertThat(payment.getStatus()).isEqualTo(ChangeStatus.REJECTED);
    assertThat(payment.getItemsExchanged()).isEmpty();
    assertThat(payment.getPayingParty().getAmountOf(Coin.GOLD_PIECE)).isEqualTo(2);
  }

  @ParameterizedTest
  @ValueSource(strings = {"gold", "silver", "copper"})
  void rejectsNegativeTenderWithoutMutatingThePurse(String currency) {
    var payment = payment();
    PaymentHandler.setPaymentItems(payment, item(), 1);
    switch (currency) {
      case "gold" -> payment.setGold(-1);
      case "silver" -> payment.setSilver(-1);
      case "copper" -> payment.setCopper(-1);
      default -> throw new IllegalArgumentException(currency);
    }
    PaymentHandler.handlePurchasePayment(payment);
    assertThat(payment.getStatusLabel()).isEqualTo(ChangeStatusLabel.FUNDING_MISMATCH);
    assertThat(payment.getStatus()).isEqualTo(ChangeStatus.REJECTED);
    assertThat(payment.getPayingParty().getAmountOf(Coin.GOLD_PIECE)).isEqualTo(2);
    assertThat(payment.getPayingParty().getItems()).hasSize(1);
  }

  @ParameterizedTest
  @EnumSource(value = CharacterState.class, mode = EnumSource.Mode.EXCLUDE,
      names = {"INIT_COMPLETE", "READY_TO_PLAY"})
  void rejectsOtherStates(CharacterState state) {
    var payment = payment();
    payment.getPayingParty().setState(state);
    assertThatThrownBy(() -> PaymentHandler.handlePurchasePayment(payment))
        .isInstanceOf(IllegalStateException.class);
    assertThat(payment.getPayingParty().getAmountOf(Coin.GOLD_PIECE)).isEqualTo(2);
  }

  @Test
  void refundsOverpaymentInCopperWithoutRoundingAnExtraCoin() {
    var payment = payment();
    payment.setGold(2);
    PaymentHandler.setPaymentItems(payment, item(), 3);
    PaymentHandler.handlePurchasePayment(payment);
    var buyer = payment.getPayingParty();
    assertThat(payment.getStatus()).isEqualTo(ChangeStatus.APPROVED);
    assertThat(buyer.getAmountOf(Coin.GOLD_PIECE)).isEqualTo(1);
    assertThat(buyer.getAmountOf(Coin.SILVER_PIECE)).isEqualTo(6);
    assertThat(buyer.getAmountOf(Coin.COPPER_PIECE)).isEqualTo(4);
  }

  private PaymentDTO payment() {
    var buyer = CharacterDTO.builder().state(CharacterState.READY_TO_PLAY).build();
    buyer.addCoins(2, Coin.GOLD_PIECE);
    return PaymentDTO.builder().payingParty(buyer).build();
  }

  private ItemDTO item() {
    return ItemDTO.builder().itemKey(ItemKey.toItemKey("plate.wood")).price(1.2).weight(0.25).build();
  }
}
