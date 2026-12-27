package dk.dodgame.domain.inventory;

import dk.dodgame.domain.character.model.CharacterItem;
import dk.dodgame.domain.character.model.DODCharacter;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Commands address one owned stack by its inventory map key. */
public enum ItemAction {
  CONSUME, DROP;

  public record Request(@NotBlank @Size(max = 255) String itemName, @NotNull ItemAction action) {}

  /** Report actual healing after the cap. A remaining quantity of zero means removal. */
  public record Result(String itemName, int remainingQuantity, int restoredKp) {}

  /**
   * Operates on a locked character. Validate the product and target before spending
   * one unit. Drop never refunds coins. Throw on rejection to roll back all changes.
   */
  public interface Handler {
    Result apply(DODCharacter character, CharacterItem stack, ItemAction action);
  }
}
