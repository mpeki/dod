package dk.dodgame.domain.trade;

import dk.dodgame.data.CharacterDTO;
import dk.dodgame.domain.character.CharacterFactory;
import dk.dodgame.domain.character.CharacterRepository;
import dk.dodgame.domain.character.model.DODCharacter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Called once the profession, skill mappings and potion catalogue are available. */
@Service
@RequiredArgsConstructor
public class AlchemistInitializer {
  static final String NPC_KEY = "town.alchemist";
  private static final String SYSTEM_OWNER = "system:npc";

  private final CharacterRepository characters;
  private final CharacterFactory factory;

  /** Server-side seed data only. The profile runs only for a new character. */
  public interface Profile {
    CharacterDTO startingCharacter();

    /** Finish creation and assign equipment, coins and starting potion stacks. */
    void prepareForTrade(CharacterDTO character);
  }

  @Transactional
  public void ensurePresent(Profile profile) {
    if (characters.findByNpcKeyAndNpcTrue(NPC_KEY).isPresent()) {
      return;
    }
    CharacterDTO character = profile.startingCharacter();
    character.setProfession("alchemist");
    CharacterDTO initialized = factory.createCharacterDTO(character);
    profile.prepareForTrade(initialized);
    DODCharacter npc = factory.createDODCharacter(initialized, SYSTEM_OWNER);
    npc.setNpc(true);
    npc.setNpcKey(NPC_KEY);
    characters.save(npc);
  }
}
