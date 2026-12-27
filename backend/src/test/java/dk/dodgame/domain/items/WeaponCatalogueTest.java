package dk.dodgame.domain.items;

import static org.assertj.core.api.Assertions.assertThat;

import dk.dodgame.DodApplication;
import dk.dodgame.domain.character.model.BaseTraitName;
import dk.dodgame.domain.item.ItemService;
import dk.dodgame.domain.item.model.ItemType;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = DodApplication.class)
@Tag("regression")
class WeaponCatalogueTest {

  @Autowired private ItemService items;

  @Test
  void keepsDistinctWeaponsAndUsesExpertStatsForSharedEntries() {
    var sabre = items.findItemByKey("sabre");
    assertThat(sabre.getItemType()).isEqualTo(ItemType.MELEE_WEAPON);
    assertThat(sabre.getHandGrip()).isEqualTo("ONE_OR_TWO_HANDED");
    assertThat(sabre.getStrengthGroup()).isEqualTo(2);
    assertThat(sabre.getDamage()).isEqualTo("1t8+2");
    assertThat(items.findItemByKey("scimitar").getDamage()).isEqualTo("1t8");
    assertThat(items.findItemByKey("wooden.staff").getDamage()).isEqualTo("2t4");
    assertThat(items.findItemByKey("thrusting.lance").getPrice()).isEqualTo(110.0);
  }

  @Test
  void projectileWeaponsStoreRangeInMetres() {
    var crossbow = items.findItemByKey("heavy.crossbow");
    assertThat(crossbow.getItemType()).isEqualTo(ItemType.PROJECTILE_WEAPON);
    assertThat(crossbow.getBowCast()).isEqualTo(225);
    assertThat(crossbow.getBp()).isEqualTo(11);
    assertThat(items.findItemByKey("arbalest").getBowCast()).isEqualTo(250);
    assertThat(items.findItemByKey("sling").getWeight()).isEqualTo(0.25);
    assertThat(items.findItemByKey("blowpipe").getDamage()).isNull();
  }

  @Test
  void throwingWeaponsDistinguishStrengthBasedAndFixedRange() {
    var knife = items.findItemByKey("throwing.knife");
    assertThat(knife.getItemType()).isEqualTo(ItemType.THROWING_WEAPON);
    assertThat(knife.getWeight()).isEqualTo(0.5);
    assertThat(knife.getRangeTrait()).isEqualTo(BaseTraitName.STRENGTH);
    assertThat(knife.getRangeMultiplier()).isEqualTo(1);
    assertThat(knife.getMaxThrowDistance()).isEqualTo(-1);

    var lasso = items.findItemByKey("lasso");
    assertThat(lasso.getRangeTrait()).isEqualTo(BaseTraitName.NONE);
    assertThat(lasso.getMaxThrowDistance()).isEqualTo(7);
    assertThat(lasso.getDamage()).isNull();
  }
}
