package dk.dodgame.domain.combat;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dk.dodgame.data.CharacterDTO;
import dk.dodgame.data.CharacterItemDTO;
import dk.dodgame.data.combat.DuelState;
import dk.dodgame.data.combat.DuelState.EventType;
import dk.dodgame.data.combat.Fight;
import dk.dodgame.data.combat.Fighter;
import dk.dodgame.domain.character.CharacterRepository;
import dk.dodgame.domain.character.model.CharacterState;
import dk.dodgame.domain.character.model.DODCharacter;
import dk.dodgame.domain.character.model.FavoriteHand;
import dk.dodgame.domain.character.model.ItemLocation;
import dk.dodgame.domain.character.model.body.BodyPart;
import dk.dodgame.domain.character.model.body.BodyPartName;
import dk.dodgame.domain.character.model.body.HumanoidBody;
import dk.dodgame.domain.item.ItemNotFoundException;
import dk.dodgame.domain.item.ItemService;
import dk.dodgame.domain.item.model.HandGrip;
import dk.dodgame.domain.item.model.ItemType;
import dk.dodgame.util.character.CharacterMapper;
import dk.dodgame.util.character.CharacterUtil;
import dk.dodgame.util.rules.FightRules;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.cache.CacheManager;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DuelService {
  private final CharacterRepository characters;
  private final ItemService items;
  private final AutoCombatService combat;
  private final EntityManager entityManager;
  private final JdbcTemplate jdbc;
  private final CacheManager caches;
  private final CharacterMapper characterMapper = new CharacterMapper();
  private final ObjectMapper resultMapper = new ObjectMapper();

  public DuelService(CharacterRepository characters, ItemService items, AutoCombatService combat,
                     EntityManager entityManager, JdbcTemplate jdbc, CacheManager caches) {
    this.characters = characters;
    this.items = items;
    this.combat = combat;
    this.entityManager = entityManager;
    this.jdbc = jdbc;
    this.caches = caches;
  }

  public record FighterOption(String id, String weapon, String ineligibleReason) {}

  private record StoredResult(DuelController.Request request, DuelResult result) {}

  @Transactional(readOnly = true)
  public List<FighterOption> fighters(String owner) {
    return characters.findAllByOwner(owner).stream().map(character -> {
      if (character.getState() != CharacterState.READY_TO_PLAY) {
        return new FighterOption(character.getId(), null, character.getState().name());
      }
      CharacterDTO fighter = prepareCharacter(character);
      CharacterItemDTO weapon = FightRules.getPrimaryWeapon(fighter);
      String reason = ineligibleReason(fighter, weapon);
      return new FighterOption(character.getId(), weapon == null ? null : weaponKey(weapon), reason);
    }).toList();
  }

  @Transactional(isolation = Isolation.READ_COMMITTED)
  public DuelResult start(String owner, String key, DuelController.Request request) {
    if (request.woodenWeapons() && request.winCondition() != DuelState.Condition.FIRST_STRIKE
        && request.winCondition() != DuelState.Condition.THREE_STRIKES) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wooden weapons require a strike win condition");
    }
    if (request.fighterOneId().equalsIgnoreCase(request.fighterTwoId())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose two different fighters");
    }
    DuelResult previous = replay(owner, key, request);
    if (previous != null) {
      return previous;
    }

    List<String> ids = List.of(request.fighterOneId(), request.fighterTwoId());
    for (String id : ids.stream().sorted(String.CASE_INSENSITIVE_ORDER).toList()) {
      lockCharacter(owner, id);
    }
    previous = replay(owner, key, request);
    if (previous != null) {
      return previous;
    }

    List<DODCharacter> records = ids.stream().map(id -> characters.findByIdAndOwner(id, owner)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND))).toList();
    Map<String, Fighter> fighters = new LinkedHashMap<>();
    for (DODCharacter fighterRecord : records) {
      if (fighterRecord.getState() != CharacterState.READY_TO_PLAY) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "A fighter is no longer ready");
      }
      CharacterDTO character = prepareCharacter(fighterRecord);
      if (ineligibleReason(character, FightRules.getPrimaryWeapon(character)) != null) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "A fighter cannot take part");
      }
      if (request.woodenWeapons()) {
        // Copy both objects so cached definitions and owned inventory remain independent.
        CharacterItemDTO original = FightRules.getPrimaryWeapon(character);
        CharacterItemDTO borrowed = new CharacterItemDTO();
        org.springframework.beans.BeanUtils.copyProperties(original, borrowed);
        var definition = new dk.dodgame.data.ItemDTO();
        org.springframework.beans.BeanUtils.copyProperties(original.getItem(), definition);
        definition.setDamage("1T3");
        borrowed.setItem(definition);
        for (BodyPartName arm : List.of(BodyPartName.LEFT_ARM, BodyPartName.RIGHT_ARM)) {
          var equipment = character.getItemsIn(arm);
          if (equipment.remove(original)) equipment.add(borrowed);
        }
      }
      character.setState(CharacterState.IN_PLAY);
      fighters.put(character.getId(), Fighter.builder()
          .character(character).state(Fighter.State.IN_CLOSE_COMBAT)
          .downed(character.getBodyParts().get(BodyPartName.LEFT_LEG).getCurrentHP() <= 0
              || character.getBodyParts().get(BodyPartName.RIGHT_LEG).getCurrentHP() <= 0)
          .build());
    }

    DuelState duel = new DuelState(request.winCondition(), List.copyOf(fighters.keySet()), request.woodenWeapons());
    Fight fight = Fight.builder().fighters(fighters).duel(duel).build();
    combat.beginAutoFight(fight);

    List<DuelResult.FighterSummary> summaries = records.stream()
        .map(fighterRecord -> saveOutcome(fighterRecord, fighters.get(fighterRecord.getId()).getCharacter(), duel))
        .toList();
    DuelResult result = new DuelResult(fight.getRef(), duel.getCondition(), duel.getWinnerId(), duel.getReason(),
        fight.getTurns().size(), duel.getScores(), summaries, duel.getEvents(), request.woodenWeapons());
    saveResult(owner, key, request, result);
    TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
      @Override
      public void afterCommit() {
        var cache = caches.getCache("characters");
        if (cache != null) {
          cache.clear();
        }
      }
    });
    return result;
  }

  private void lockCharacter(String owner, String id) {
    try {
      if (jdbc.queryForList("SELECT id FROM dodcharacter WHERE id = ? AND owner = ? FOR UPDATE NOWAIT",
          String.class, id, owner).isEmpty()) {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
      }
    } catch (DataAccessException exception) {
      // MySQL reports a NOWAIT conflict as ER_LOCK_NOWAIT rather than a lock timeout.
      if (exception.getMostSpecificCause() instanceof java.sql.SQLException sql && sql.getErrorCode() == 3572) {
        throw new PessimisticLockingFailureException("Fighter is busy", exception);
      }
      throw exception;
    }
  }

  private CharacterDTO prepareCharacter(DODCharacter fighterRecord) {
    CharacterDTO character = characterMapper.map(fighterRecord, CharacterDTO.class);
    loadCarriedItems(fighterRecord, character);
    equipMeleeWeapon(character);
    return character;
  }

  private void loadCarriedItems(DODCharacter fighterRecord, CharacterDTO character) {
    fighterRecord.getItems().forEach((name, ownedItem) -> {
      CharacterItemDTO item = character.getItems().get(name);
      if (item == null || item.getQuantity() <= 0 || item.getLocation() == ItemLocation.STORED) {
        return;
      }
      try {
        item.setItem(items.findItemByKey(ownedItem.getValue()));
      } catch (ItemNotFoundException _) {
        // A legacy inventory entry without an item definition cannot be used in combat.
      }
    });
  }

  private static void equipMeleeWeapon(CharacterDTO character) {
    boolean leftUsable = character.getBodyParts().get(BodyPartName.LEFT_ARM).getCurrentHP() > 0;
    boolean rightUsable = character.getBodyParts().get(BodyPartName.RIGHT_ARM).getCurrentHP() > 0;
    if (!leftUsable && !rightUsable) {
      return;
    }
    character.getItems().values().stream()
        .filter(item -> item.getQuantity() > 0 && item.getLocation() != ItemLocation.STORED
            && item.getItem() != null && item.getItem().getItemType() == ItemType.MELEE_WEAPON
            && item.getItem().getDamage() != null
            && (leftUsable && rightUsable || !HandGrip.TWO_HANDED.name().equals(item.getItem().getHandGrip())))
        .sorted(Comparator.comparing(CharacterItemDTO::getItemName))
        .max(Comparator.comparingInt(item -> FightRules.getItemFV(item, character)))
        .ifPresent(weapon -> {
          boolean wieldLeft = leftUsable && (!rightUsable || character.getFavoriteHand() == FavoriteHand.LEFT);
          character.setFavoriteHand(wieldLeft ? FavoriteHand.LEFT : FavoriteHand.RIGHT);
          character.getItemsIn(wieldLeft ? BodyPartName.LEFT_ARM : BodyPartName.RIGHT_ARM).add(weapon);
        });
  }

  private static String ineligibleReason(CharacterDTO character, CharacterItemDTO weapon) {
    CharacterState state = CharacterUtil.determineCharacterState(character);
    if (state != CharacterState.IN_PLAY) {
      return state.name();
    }
    return weapon == null ? "NO_WEAPON" : null;
  }

  private DuelResult.FighterSummary saveOutcome(DODCharacter fighterRecord, CharacterDTO character, DuelState duel) {
    var state = character.getState() == CharacterState.IN_PLAY ? CharacterState.READY_TO_PLAY : character.getState();
    fighterRecord.setState(state);
    // Damage can change only the body row. Advance the character version as well to reject stale saves.
    entityManager.lock(fighterRecord, LockModeType.OPTIMISTIC_FORCE_INCREMENT);
    HumanoidBody body = (HumanoidBody) fighterRecord.getBody();
    Map<BodyPartName, BodyPart> parts = Map.of(
        BodyPartName.TOTAL, body.getTotal(), BodyPartName.HEAD, body.getHead(),
        BodyPartName.CHEST, body.getChest(), BodyPartName.STOMACH, body.getStomach(),
        BodyPartName.LEFT_ARM, body.getLeftArm(), BodyPartName.RIGHT_ARM, body.getRightArm(),
        BodyPartName.LEFT_LEG, body.getLeftLeg(), BodyPartName.RIGHT_LEG, body.getRightLeg());
    character.getBodyParts().forEach((part, damage) -> {
      BodyPart persisted = parts.get(part);
      persisted.setCurrentHP(damage.getCurrentHP());
      persisted.setPercentLeft(damage.getPercentLeft());
    });

    List<String> lost = duel.getEvents().stream()
        .filter(event -> !duel.isWoodenWeapons())
        .filter(event -> event.type() == EventType.WEAPON_LOST && event.actorId().equals(fighterRecord.getId()))
        .map(DuelState.Event::itemName)
        .map(name -> {
          var owned = fighterRecord.getItems().get(name);
          String itemKey = owned.getValue();
          if (owned.getQuantity() == 1) {
            fighterRecord.getItems().remove(name);
          } else {
            owned.setQuantity(owned.getQuantity() - 1);
          }
          return itemKey;
        }).toList();
    fighterRecord.getSkills().forEach((key, persisted) -> {
      var resolved = character.getSkills().get(key);
      if (resolved != null && resolved.getLastUsed() != null) {
        persisted.setExperience(resolved.getExperience() == null ? 0 : resolved.getExperience());
        persisted.setLastUsed(resolved.getLastUsed());
      }
    });
    var total = character.getBodyParts().get(BodyPartName.TOTAL);
    List<DuelResult.Wound> wounds = character.getBodyParts().entrySet().stream()
        .filter(entry -> entry.getKey() != BodyPartName.TOTAL)
        .map(entry -> new DuelResult.Wound(entry.getKey(), entry.getValue().getCurrentHP(),
            entry.getValue().getMaxHP(), entry.getValue().getPercentLeft()))
        .filter(wound -> wound.hp() < wound.maxHP() || wound.percentLeft() < 100)
        .toList();
    return new DuelResult.FighterSummary(fighterRecord.getId(), fighterRecord.getName(), state.name(),
        total.getCurrentHP(), total.getMaxHP(), wounds, lost);
  }

  private DuelResult replay(String owner, String key, DuelController.Request request) {
    var results = jdbc.queryForList("SELECT result_json FROM internal_duel WHERE owner = ? AND request_key = ?",
        String.class, owner, key);
    if (results.isEmpty()) {
      return null;
    }
    try {
      StoredResult stored = resultMapper.readValue(results.getFirst(), StoredResult.class);
      if (!stored.request().equals(request)) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "Request key already used for a different duel");
      }
      return stored.result();
    } catch (JsonProcessingException e) {
      throw new IllegalStateException("Could not read the saved duel", e);
    }
  }

  private void saveResult(String owner, String key, DuelController.Request request, DuelResult result) {
    try {
      jdbc.update("INSERT INTO internal_duel (owner, request_key, result_json) VALUES (?, ?, ?)",
          owner, key, resultMapper.writeValueAsString(new StoredResult(request, result)));
    } catch (JsonProcessingException e) {
      throw new IllegalStateException("Could not save the duel result", e);
    }
  }

  private static String weaponKey(CharacterItemDTO weapon) {
    return weapon.getItem().getItemKey().getKeyValue();
  }
}
