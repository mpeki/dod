package dk.dodgame.domain.trade;

import dk.dodgame.data.*;
import dk.dodgame.domain.character.model.CharacterState;
import dk.dodgame.domain.item.ItemService;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

@Component
@RequiredArgsConstructor
public class TownAlchemistProfile implements AlchemistInitializer.Profile, ApplicationRunner {
  private final AlchemistInitializer initializer;
  private final ItemService items;

  @Value("${dodgame.alchemist.seed-on-startup:true}")
  private boolean seedOnStartup;

  @Override
  public CharacterDTO startingCharacter() {
    return CharacterDTO.builder().name("The Alchemist").race(new RaceDTO("human")).build();
  }

  @Override
  public void prepareForTrade(CharacterDTO character) {
    character.getItems().clear();
    add(character, "silver", 100);
    add(character, "gul.mennon", 5);
    add(character, "solvern.skaermhat", 2);
    character.setState(CharacterState.READY_TO_PLAY);
  }

  private void add(CharacterDTO character, String key, int quantity) {
    var item = items.findItemByKey(key);
    character.getItems().put(key, CharacterItemDTO.builder().item(item).itemName(key)
        .quantity(quantity).currentPrice(item.getPrice()).currentWeight(item.getWeight())
        .timeCreated(LocalDateTime.now()).timeAcquired(LocalDateTime.now()).build());
  }

  @Override
  public void run(ApplicationArguments arguments) {
    if (seedOnStartup) {
      initializer.ensurePresent(this);
    }
  }
}
