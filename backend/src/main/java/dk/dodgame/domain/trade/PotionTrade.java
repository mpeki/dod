package dk.dodgame.domain.trade;

import com.fasterxml.jackson.annotation.JsonValue;
import dk.dodgame.data.DODFact;
import dk.dodgame.domain.character.model.DODCharacter;
import java.util.List;

/** Implement with the potion catalogue and trade rules before exposing the shop. */
public interface PotionTrade {

  enum Product {
    GUL_MENNON("gul.mennon"),
    SOLVERN_SKAERMHAT("solvern.skaermhat");

    private final String key;

    Product(String key) {
      this.key = key;
    }

    @JsonValue
    public String key() {
      return key;
    }
  }

  record Offer(Product itemKey, double price, int quantity) {}

  /** One unit, priced by the server. Only the server constructs this rule fact. */
  record Trade(DODCharacter buyer, DODCharacter seller, Product product) implements DODFact {}

  /** Join POTION definitions to seller quantities, retaining sold-out offers at zero. */
  List<Offer> offers(DODCharacter seller);

  /**
   * Validate eligibility, stock and funds against the locked characters. Transfer one
   * unit and its price in opposite directions, or throw to roll back both sides.
   * Keep the two-character transaction separate from single-character NEW_ITEM rules.
   */
  void exchange(Trade trade);
}
