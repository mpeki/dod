package dk.dodgame.domain.action.model;

import lombok.*;
import lombok.experimental.SuperBuilder;

import dk.dodgame.domain.character.model.body.BodyPartName;

@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true, exclude = { "target" })
@ToString(exclude = { "target" })
public class MeleeWeaponAttackAction extends MeleeWeaponAction {
    Actor target;
    int skillPoints;
	BodyPartName targetBodyPartName;
}
