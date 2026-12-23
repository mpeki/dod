package dk.dodgame.domain.trade;

import static org.assertj.core.api.Assertions.assertThat;

import dk.dodgame.domain.character.CharacterRepository;
import dk.dodgame.domain.item.ItemKey;
import dk.dodgame.domain.item.model.ItemType;
import dk.dodgame.domain.item.model.Potion;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

@DataJpaTest
@Tag("regression")
class AlchemistRepositoryTest {
  @Autowired private CharacterRepository characters;
  @Autowired private TestEntityManager em;

  @Test
  void npcIdentityIsIndependentOfNameAndExcludedFromPlayerAccess() {
    var character = characters.findById("123").orElseThrow();
    assertThat(character.isNpc()).isFalse();
    character.setOwner("owner");
    em.flush();
    em.clear();
    var buyer = characters.findLockedByIdAndOwnerAndNpcFalse("123", "owner").orElseThrow();
    buyer.setNpc(true);
    buyer.setNpcKey(AlchemistInitializer.NPC_KEY);
    buyer.setName("Merchant");
    em.flush();
    em.clear();

    assertThat(characters.findAllByOwner("owner")).isEmpty();
    assertThat(characters.countByOwner("owner")).isZero();
    assertThat(characters.findAllByName("Merchant")).isEmpty();
    assertThat(characters.findByIdAndOwner("123", "owner")).isEmpty();
    assertThat(characters.findLockedByIdAndOwnerAndNpcFalse("123", "owner")).isEmpty();
    characters.deleteByIdAndOwner("123", "owner");
    em.flush();
    em.clear();
    var merchant = characters.findLockedByNpcKeyAndNpcTrue(AlchemistInitializer.NPC_KEY).orElseThrow();
    assertThat(merchant.getId()).isEqualTo("123");
  }

  @Test
  void potionDiscriminatorAndStackKeySurviveReload() {
    String key = PotionTrade.Product.GUL_MENNON.key();
    var potion = Potion.builder().key(ItemKey.toItemKey(key)).weight(0.1).price(1.0).build();
    em.persistAndFlush(potion);
    em.clear();
    var loaded = em.find(Potion.class, potion.getId());
    assertThat(loaded.getItemType()).isEqualTo(ItemType.POTION);
    assertThat(loaded.keyOf()).isEqualTo(key);
  }
}
