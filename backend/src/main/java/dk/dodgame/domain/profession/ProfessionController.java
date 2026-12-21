package dk.dodgame.domain.profession;

import dk.dodgame.data.ProfessionDTO;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/profession")
public class ProfessionController {
  private final ProfessionService professions;

  @GetMapping
  public List<ProfessionDTO> list() {
    return professions.list();
  }
}
