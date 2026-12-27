package dk.dodgame.domain.items;

import static dk.dodgame.domain.character.model.body.BodyPartName.CHEST;
import static dk.dodgame.domain.character.model.body.BodyPartName.LEFT_ARM;
import static dk.dodgame.domain.character.model.body.BodyPartName.LEFT_LEG;
import static dk.dodgame.domain.character.model.body.BodyPartName.RIGHT_ARM;
import static dk.dodgame.domain.character.model.body.BodyPartName.RIGHT_LEG;
import static dk.dodgame.domain.character.model.body.BodyPartName.STOMACH;
import static org.assertj.core.api.Assertions.assertThat;

import dk.dodgame.DodApplication;
import dk.dodgame.domain.item.ItemService;
import dk.dodgame.domain.item.model.ItemType;
import dk.dodgame.util.rules.ArmorRules;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = DodApplication.class)
@Tag("regression")
class ArmorCatalogueTest {

  @Autowired private ItemService items;

  @Test
  void offersNewArmorWithTheCorrectHitLocations() {
    assertThat(items.findItemByType(ItemType.ARMOR))
        .extracting(item -> item.getItemKey().getKeyValue())
        .contains("iron.double.chain.arm_splint", "iron.double.chain.leg_brace",
            "iron.splinted.arm_splint_half", "quilted.kilt", "iron.roman.cuirass_chest");

    var halfSplints = items.findItemByKey("iron.splinted.arm_splint_half");
    assertThat(halfSplints.getBodyPartsCovered()).containsExactly(LEFT_ARM, RIGHT_ARM);
    assertThat(halfSplints.getCoverage()).isEqualTo(12);
    assertThat(halfSplints.getAbs()).isEqualTo(6);
    assertThat(halfSplints.getDodgePenalty()).isEqualTo(-1);
    assertThat(halfSplints.getWeight()).isEqualTo(1.5);
    assertThat(ArmorRules.getArmorPriceForSize(12, halfSplints)).isEqualTo(240.0);
    assertThat(items.findItemByKey("quilted.kilt").getBodyPartsCovered()).containsExactly(STOMACH);
    assertThat(items.findItemByKey("iron.roman.cuirass_chest").getBodyPartsCovered())
        .containsExactly(CHEST);
  }

  @Test
  void pricesGreavesByCharacterSizeWhenTheRulebookGivesAWeightReference() {
    var greaves = items.findItemByKey("laminated.leg_brace");
    assertThat(greaves.getBodyPartsCovered()).containsExactly(LEFT_LEG, RIGHT_LEG);
    assertThat(greaves.getWeightReference()).isEqualTo("B");
    assertThat(ArmorRules.getArmorPriceForSize(12, greaves)).isEqualTo(400.0);
  }
}
