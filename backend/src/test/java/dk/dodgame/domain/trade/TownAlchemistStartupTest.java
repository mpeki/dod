package dk.dodgame.domain.trade;

import static org.mockito.Mockito.*;

import dk.dodgame.domain.item.ItemService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.test.util.ReflectionTestUtils;

@Tag("regression")
class TownAlchemistStartupTest {
  @Test
  void disabledStartupDoesNotAccessMockedCharacterDependencies() {
    var initializer = mock(AlchemistInitializer.class);
    var items = mock(ItemService.class);
    var profile = new TownAlchemistProfile(initializer, items);
    ReflectionTestUtils.setField(profile, "seedOnStartup", false);
    profile.run(new DefaultApplicationArguments());
    verifyNoInteractions(initializer, items);
  }

  @Test
  void enabledStartupInitializesThePersistentNpc() {
    var initializer = mock(AlchemistInitializer.class);
    var profile = new TownAlchemistProfile(initializer, mock(ItemService.class));
    ReflectionTestUtils.setField(profile, "seedOnStartup", true);
    profile.run(new DefaultApplicationArguments());
    verify(initializer).ensurePresent(profile);
  }
}
