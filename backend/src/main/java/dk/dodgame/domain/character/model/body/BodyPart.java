package dk.dodgame.domain.character.model.body;

import java.io.Serial;
import java.io.Serializable;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Builder.Default;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
@Builder
public class BodyPart implements Serializable {

  @Serial
  private static final long serialVersionUID = -8205287635113078391L;

  private Integer maxHP;
  private Integer currentHP;

  @Default
  private Integer percentLeft = 100;

  public BodyPart(Integer maxHP, Integer currentHP) {
    this(maxHP, currentHP, 100);
  }
}

