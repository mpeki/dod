package dk.dodgame.domain.inventory;

import jakarta.validation.Valid;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@ConditionalOnProperty(name = "dodgame.item-actions.enabled", havingValue = "true", matchIfMissing = true)
public class ItemActionController {
  private final ItemActionService service;

  @PostMapping("/api/char/{id}/items/actions")
  public ItemAction.Result execute(Principal principal, @PathVariable String id,
                                   @Valid @RequestBody ItemAction.Request request) {
    return service.execute(principal.getName(), id, request);
  }

  @ExceptionHandler(ConcurrencyFailureException.class)
  @ResponseStatus(HttpStatus.CONFLICT)
  public void inventoryConflict() {}
}
