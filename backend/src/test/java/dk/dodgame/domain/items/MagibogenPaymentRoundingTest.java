package dk.dodgame.domain.items;

import static org.assertj.core.api.Assertions.assertThat;
import dk.dodgame.data.CharacterDTO;
import dk.dodgame.data.ItemDTO;
import dk.dodgame.data.PaymentDTO;
import dk.dodgame.domain.character.model.CharacterState;
import dk.dodgame.domain.changerequest.model.ChangeStatus;
import dk.dodgame.domain.item.ItemKey;
import dk.dodgame.domain.item.model.Coin;
import dk.dodgame.util.item.PaymentHandler;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@Tag("regression")
class MagibogenPaymentRoundingTest {
  @ParameterizedTest
  @ValueSource(ints = {3, 10})
  void repeatedDecimalPricesNeitherRejectExactPaymentNorRefundExtraCopper(int quantity) {
    var buyer = CharacterDTO.builder().state(CharacterState.READY_TO_PLAY).build();
    buyer.addCoins(100, Coin.COPPER_PIECE);
    var plate = ItemDTO.builder().itemKey(ItemKey.toItemKey("plate.wood")).price(1.2).weight(0.25).build();
    int copper = quantity * 12;
    if (copper > 100) buyer.addCoins(100, Coin.COPPER_PIECE);
    int owned = buyer.getAmountOf(Coin.COPPER_PIECE);
    var payment = PaymentDTO.builder().payingParty(buyer).copper(copper).build();
    PaymentHandler.setPaymentItems(payment, plate, quantity);
    PaymentHandler.handlePurchasePayment(payment);
    assertThat(payment.getStatus()).isEqualTo(ChangeStatus.APPROVED);
    assertThat(buyer.getAmountOf(Coin.COPPER_PIECE)).isEqualTo(owned - copper);
    assertThat(buyer.getAmountOf(Coin.SILVER_PIECE)).isZero();
  }
}
