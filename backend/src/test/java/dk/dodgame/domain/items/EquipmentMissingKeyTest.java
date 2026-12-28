package dk.dodgame.domain.items;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import dk.dodgame.domain.item.ItemNotFoundException;
import dk.dodgame.domain.item.ItemRepository;
import dk.dodgame.domain.item.ItemService;
import dk.dodgame.domain.item.model.BaseItem;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@Tag("regression")
class EquipmentMissingKeyTest {
  @ParameterizedTest
  @ValueSource(strings = {"missing", "missing.equipment", "missing.helm"})
  @SuppressWarnings("unchecked")
  void reportsMissingItemsIncludingLegacyArmorFallback(String key) {
    ItemRepository<BaseItem> repository = mock(ItemRepository.class);
    var service = new ItemService(repository);
    assertThatThrownBy(() -> service.findItemByKey(key)).isInstanceOf(ItemNotFoundException.class);
  }
}
