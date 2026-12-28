package dk.dodgame.domain.item.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/** A sale unit of ordinary equipment, including intact bundles. */
@Entity
@DiscriminatorValue("8")
@NoArgsConstructor
@SuperBuilder(toBuilder = true)
public class Equipment extends BaseItem {
  private static final long serialVersionUID = 1L;
}
