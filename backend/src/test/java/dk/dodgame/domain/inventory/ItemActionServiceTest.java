package dk.dodgame.domain.inventory;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import dk.dodgame.domain.character.CharacterRepository;
import dk.dodgame.domain.character.model.*;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.web.server.ResponseStatusException;

@Tag("regression")
class ItemActionServiceTest {
  private final CharacterRepository repository = mock(CharacterRepository.class);
  private final ItemAction.Handler handler = mock(ItemAction.Handler.class);
  private final ApplicationEventPublisher events = mock(ApplicationEventPublisher.class);
  private final ItemActionService service = new ItemActionService(repository, handler, events);
  private final ItemAction.Request request = new ItemAction.Request("stack-2", ItemAction.DROP);

  @Test
  void rejectsUnownedBusyAndMissingStacksBeforeInvokingHandler() {
    var character = new DODCharacter();
    character.setState(CharacterState.IN_PLAY);
    character.setItems(Map.of("stack-1", new CharacterItem()));
    when(repository.findLockedByIdAndOwnerAndNpcFalse("id", "owner")).thenReturn(Optional.of(character));
    assertThatThrownBy(() -> service.execute("other", "id", request)).isInstanceOf(ResponseStatusException.class);
    assertThatThrownBy(() -> service.execute("owner", "id", request)).isInstanceOf(ResponseStatusException.class);
    character.setState(CharacterState.READY_TO_PLAY);
    assertThatThrownBy(() -> service.execute("owner", "id", request)).isInstanceOf(ResponseStatusException.class);
    verifyNoInteractions(handler, events);
  }

  @Test
  void passesOnlyTheSelectedStackToTheHandler() {
    var character = new DODCharacter();
    var selected = new CharacterItem();
    character.setState(CharacterState.READY_TO_PLAY);
    character.setItems(Map.of("stack-1", new CharacterItem(), "stack-2", selected));
    when(repository.findLockedByIdAndOwnerAndNpcFalse("id", "owner")).thenReturn(Optional.of(character));
    var result = new ItemAction.Result("stack-2", 0, 0);
    when(handler.apply(same(character), same(selected), eq(ItemAction.DROP))).thenReturn(result);
    assertThat(service.execute("owner", "id", request)).isEqualTo(result);
  }
}
