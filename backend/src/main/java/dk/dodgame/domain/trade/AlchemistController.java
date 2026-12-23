package dk.dodgame.domain.trade;

import dk.dodgame.domain.character.CharacterNotFoundException;
import dk.dodgame.domain.item.InsufficientFundsException;
import dk.dodgame.domain.trade.PotionTrade.Offer;
import dk.dodgame.domain.trade.PotionTrade.Product;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.security.Principal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/alchemist")
@RequiredArgsConstructor
@ConditionalOnProperty(name = "dodgame.alchemist.enabled", havingValue = "true", matchIfMissing = true)
public class AlchemistController {
  private final AlchemistService service;

  public record Purchase(@NotBlank @Size(max = 255) String buyerId, @NotNull Product itemKey) {}

  @GetMapping("/offers")
  public List<Offer> offers() {
    return service.offers();
  }

  @PostMapping("/trades")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void purchase(Principal principal, @Valid @RequestBody Purchase request) {
    service.purchase(principal.getName(), request.buyerId(), request.itemKey());
  }

  @ExceptionHandler(CharacterNotFoundException.class)
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public void unavailable() {}

  @ExceptionHandler({ConcurrencyFailureException.class, OutOfStockException.class})
  @ResponseStatus(HttpStatus.CONFLICT)
  public void refreshStock() {}

  @ExceptionHandler(InsufficientFundsException.class)
  @ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
  public void insufficientFunds() {}
}
