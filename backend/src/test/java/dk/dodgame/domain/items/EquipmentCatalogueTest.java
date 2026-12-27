package dk.dodgame.domain.items;
import static org.assertj.core.api.Assertions.assertThat;
import dk.dodgame.DodApplication;
import dk.dodgame.domain.item.ItemService;
import dk.dodgame.domain.item.model.ItemType;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
@SpringBootTest(classes = DodApplication.class)
@Tag("regression")
class EquipmentCatalogueTest {
  @Autowired ItemService items;
  @Test void loadsEquipmentAndBackfillsBackpacks() {
    assertThat(items.findItemByType(ItemType.EQUIPMENT)).extracting(i -> i.getItemKey().getKeyValue())
        .contains("torch", "lamp.oil", "nails.small", "rope.half.inch");
    assertThat(items.findItemByKey("lamp.oil").getPrice()).isEqualTo(2.5);
    assertThat(items.findItemByKey("small.backpack").getWeight()).isEqualTo(1.0);
    assertThat(items.findItemByKey("large.backpack").getBepStorage()).isEqualTo(6);
  }
}
