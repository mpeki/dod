package dk.dodgame.domain.trade;

import dk.dodgame.domain.character.CharacterNotFoundException;
import dk.dodgame.domain.character.CharacterRepository;
import dk.dodgame.domain.trade.PotionTrade.Offer;
import dk.dodgame.domain.trade.PotionTrade.Product;
import dk.dodgame.domain.trade.PotionTrade.Trade;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "dodgame.alchemist.enabled", havingValue = "true", matchIfMissing = true)
public class AlchemistService {
  private final CharacterRepository characters;
  private final PotionTrade trade;
  private final ApplicationEventPublisher events;

  @Transactional(readOnly = true)
  public List<Offer> offers() {
    return trade.offers(characters.findByNpcKeyAndNpcTrue(AlchemistInitializer.NPC_KEY)
        .orElseThrow(CharacterNotFoundException::new));
  }

  /** Always lock the shared seller first, then the authenticated player's character. */
  @Transactional(isolation = Isolation.READ_COMMITTED)
  public void purchase(String owner, String buyerId, Product product) {
    var seller = characters.findLockedByNpcKeyAndNpcTrue(AlchemistInitializer.NPC_KEY)
        .orElseThrow(CharacterNotFoundException::new);
    var buyer = characters.findLockedByIdAndOwnerAndNpcFalse(buyerId, owner)
        .orElseThrow(CharacterNotFoundException::new);
    trade.exchange(new Trade(buyer, seller, product));
    events.publishEvent(new TradeCompleted());
  }

  private record TradeCompleted() {}

  // Both per-character and owner-list entries must be refreshed after commit.
  @TransactionalEventListener
  @CacheEvict(value = "characters", allEntries = true)
  public void evictCharacters(TradeCompleted event) {}
}
