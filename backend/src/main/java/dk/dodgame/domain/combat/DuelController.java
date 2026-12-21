package dk.dodgame.domain.combat;

import dk.dodgame.data.combat.DuelState.Condition;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/combat/duels/internal")
public class DuelController {
  private final DuelService duels;

  public DuelController(DuelService duels) {
    this.duels = duels;
  }

  public record Request(@NotBlank @Size(max = 255) String fighterOneId,
                        @NotBlank @Size(max = 255) String fighterTwoId,
                        @NotNull Condition winCondition, boolean woodenWeapons) {
    public Request(String fighterOneId, String fighterTwoId, Condition winCondition) {
      this(fighterOneId, fighterTwoId, winCondition, false);
    }
  }

  @GetMapping("/fighters")
  public List<DuelService.FighterOption> fighters(Principal principal) {
    return duels.fighters(principal.getName());
  }

  @PostMapping
  public DuelResult start(Principal principal, @RequestHeader("Idempotency-Key") UUID key,
                          @Valid @RequestBody Request request) {
    return duels.start(principal.getName(), key.toString(), request);
  }

  @ExceptionHandler({PessimisticLockingFailureException.class, DuplicateKeyException.class})
  public ResponseEntity<Map<String, String>> busy() {
    return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("code", "DUEL_BUSY"));
  }
}
