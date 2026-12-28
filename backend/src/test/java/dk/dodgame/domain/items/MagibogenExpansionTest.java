package dk.dodgame.domain.items;

import static org.assertj.core.api.Assertions.assertThat;

import dk.dodgame.DodApplication;
import dk.dodgame.domain.item.ItemService;
import dk.dodgame.domain.item.model.ItemType;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = DodApplication.class)
@Tag("regression")
class MagibogenExpansionTest {
  @Autowired private ItemService items;

  @Test
  void everyImportedSaleUnitRetainsItsWeightPriceAndCapacity() throws Exception {
    var stream = getClass().getResourceAsStream("/db/data/config/item_equipment_expansion.csv");
    assertThat(stream).isNotNull();
    var keys = new HashSet<String>();
    try (var reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
      for (String line : reader.lines().skip(1).toList()) {
        var columns = line.split(";");
        assertThat(keys.add(columns[3])).as("unique key %s", columns[3]).isTrue();
        var item = items.findItemByKey(columns[3]);
        assertThat(item.getPrice()).as(columns[3]).isEqualTo(Double.valueOf(columns[4]));
        assertThat(item.getWeight()).as(columns[3]).isEqualTo(Double.valueOf(columns[5])).isPositive();
        assertThat(item.getItemType()).isEqualTo(columns[0].equals("0") ? ItemType.CONTAINER : ItemType.EQUIPMENT);
        if (!columns[6].equals("NULL")) {
          assertThat(item.getBepStorage()).isEqualTo(Integer.valueOf(columns[6]));
        }
      }
    }
    assertThat(keys).hasSize(155);
  }
}
