package dk.dodgame.domain.item.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.io.Serial;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/** Stackable by catalogue key. Health effects are separate from trading. */
@Entity
@DiscriminatorValue("7")
@NoArgsConstructor
@SuperBuilder(toBuilder = true)
public class Potion extends ManyPiece {

  @Serial
  private static final long serialVersionUID = 1L;

  @Override
  public String keyOf() {
    return getKey().getKeyValue();
  }
}
