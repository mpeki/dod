package dk.dodgame.domain.trade;

import static dk.dodgame.domain.trade.AlchemistInitializer.NPC_KEY;
import static dk.dodgame.domain.trade.PotionTrade.Product.GUL_MENNON;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import dk.dodgame.data.CharacterDTO;
import dk.dodgame.domain.character.CharacterFactory;
import dk.dodgame.domain.character.CharacterNotFoundException;
import dk.dodgame.domain.character.CharacterRepository;
import dk.dodgame.domain.character.model.DODCharacter;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

@Tag("regression")
class AlchemistTest {
  private final CharacterRepository characters = mock(CharacterRepository.class);
  private final PotionTrade trade = mock(PotionTrade.class);
  private final ApplicationEventPublisher events = mock(ApplicationEventPublisher.class);
  private final AlchemistService service = new AlchemistService(characters, trade, events);
  private final DODCharacter seller = new DODCharacter();

  @Test
  void runsNormalCreationOnceAndDoesNotReplenishOnRestart() {
    var factory = mock(CharacterFactory.class);
    var profile = mock(AlchemistInitializer.Profile.class);
    var initializer = new AlchemistInitializer(characters, factory);
    var seed = CharacterDTO.builder().build();
    when(characters.findByNpcKeyAndNpcTrue(NPC_KEY))
        .thenReturn(Optional.empty()).thenReturn(Optional.of(seller));
    when(profile.startingCharacter()).thenReturn(seed);
    when(factory.createCharacterDTO(seed)).thenReturn(seed);
    when(factory.createDODCharacter(seed, "system:npc")).thenReturn(seller);

    initializer.ensurePresent(profile);
    initializer.ensurePresent(profile);

    assertThat(seed.getProfession()).isEqualTo("alchemist");
    assertThat(seller.isNpc()).isTrue();
    assertThat(seller.getNpcKey()).isEqualTo(NPC_KEY);
    verify(factory).createCharacterDTO(seed);
    verify(profile).prepareForTrade(seed);
    verify(characters).save(seller);
  }

  @Test
  void purchaseUsesPrincipalAndLockedCharacters() throws Exception {
    var buyer = new DODCharacter();
    when(characters.findLockedByNpcKeyAndNpcTrue(NPC_KEY)).thenReturn(Optional.of(seller));
    when(characters.findLockedByIdAndOwnerAndNpcFalse("id", "owner")).thenReturn(Optional.of(buyer));
    var request = new ObjectMapper().readValue(
        "{\"buyerId\":\"id\",\"itemKey\":\"gul.mennon\"}", AlchemistController.Purchase.class);

    new AlchemistController(service).purchase(() -> "owner", request);

    var order = inOrder(characters, trade);
    order.verify(characters).findLockedByNpcKeyAndNpcTrue(NPC_KEY);
    order.verify(characters).findLockedByIdAndOwnerAndNpcFalse("id", "owner");
    order.verify(trade).exchange(new PotionTrade.Trade(buyer, seller, GUL_MENNON));
  }

  @Test
  void missingOrUnownedBuyerCannotTrade() {
    when(characters.findLockedByNpcKeyAndNpcTrue(NPC_KEY)).thenReturn(Optional.of(seller));
    assertThatThrownBy(() -> service.purchase("other", "id", GUL_MENNON))
        .isInstanceOf(CharacterNotFoundException.class);
    verifyNoInteractions(trade, events);
  }
}
