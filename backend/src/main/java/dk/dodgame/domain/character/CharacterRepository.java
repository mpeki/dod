package dk.dodgame.domain.character;

import dk.dodgame.domain.character.model.DODCharacter;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface CharacterRepository extends CrudRepository<DODCharacter, String> {

  @Query("select c from DODCharacter c where c.name = ?1 and c.npc = false")
  List<DODCharacter> findAllByName(String name);

  @Query("select c from DODCharacter c where c.owner = ?1 and c.npc = false")
  List<DODCharacter> findAllByOwner(String owner);

  @Query("select c from DODCharacter c where c.id = ?1 and c.owner = ?2 and c.npc = false")
  Optional<DODCharacter> findByIdAndOwner(String id, String owner);

  @Override
  List<DODCharacter> findAll();

  default void deleteByIdAndOwner(String characterId, String owner) {
    deleteByIdAndOwnerAndNpcFalse(characterId, owner);
  }

  void deleteByIdAndOwnerAndNpcFalse(String characterId, String owner);

  @Query("select count(c) from DODCharacter c where c.owner = ?1 and c.npc = false")
  int countByOwner(String owner);

  Optional<DODCharacter> findByNpcKeyAndNpcTrue(String key);

  // Force a version change even when only a child CharacterItem quantity changes.
  @Lock(LockModeType.PESSIMISTIC_FORCE_INCREMENT)
  Optional<DODCharacter> findLockedByNpcKeyAndNpcTrue(String key);

  @Lock(LockModeType.PESSIMISTIC_FORCE_INCREMENT)
  Optional<DODCharacter> findLockedByIdAndOwnerAndNpcFalse(String id, String owner);
}
