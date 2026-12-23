package dk.dodgame.domain.trade;

import static org.assertj.core.api.Assertions.*;
import dk.dodgame.domain.character.CharacterRepository;
import dk.dodgame.domain.character.model.CharacterState;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.PlatformTransactionManager;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:alchemist-trade-test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE;NON_KEYWORDS=value")
@Tag("regression")
class TownAlchemistIntegrationTest {
  @Autowired CharacterRepository characters;
  @Autowired dk.dodgame.domain.character.CharacterService creation;
  @Autowired AlchemistService shop;
  @Autowired AlchemistInitializer initializer;
  @Autowired TownAlchemistProfile profile;
  @Autowired PlatformTransactionManager transactions;

  @Test
  void fullNpcAndPurchasePersistWithoutRestocking() {
    initializer.ensurePresent(profile);
    var tx = new TransactionTemplate(transactions);
    tx.executeWithoutResult(status -> {
      var npc = characters.findByNpcKeyAndNpcTrue("town.alchemist").orElseThrow();
      assertThat(npc.getSkills()).isNotEmpty();
      assertThat(npc.getBody()).isNotNull();
      assertThat(npc.getBaseTraits()).isNotEmpty();
      assertThat(npc.getState()).isEqualTo(CharacterState.READY_TO_PLAY);
      var buyer = characters.findById("123").orElseThrow();
      buyer.setOwner("shop-test");
      buyer.setState(CharacterState.READY_TO_PLAY);
      buyer.getItems().clear();
      buyer.getItems().put("silver", dk.dodgame.domain.character.model.CharacterItem.builder()
          .itemName("silver").itemKey(new dk.dodgame.domain.item.ItemKey("silver")).quantity(100).build());
    });
    int before = shop.offers().getFirst().quantity();
    shop.purchase("shop-test", "123", PotionTrade.Product.GUL_MENNON);
    initializer.ensurePresent(profile);
    assertThat(shop.offers().getFirst().quantity()).isEqualTo(before - 1);
    var second = creation.createCharacter(dk.dodgame.data.CharacterDTO.builder().name("Second buyer")
        .race(new dk.dodgame.data.RaceDTO("human")).build(), "second-owner");
    tx.executeWithoutResult(status -> {
      var npc = characters.findByNpcKeyAndNpcTrue("town.alchemist").orElseThrow();
      npc.getItems().values().stream().filter(i -> i.getItemKey().getKeyValue().equals("gul.mennon"))
          .forEach(i -> i.setQuantity(1));
      var buyer = characters.findById(second.getId()).orElseThrow();
      buyer.setState(CharacterState.READY_TO_PLAY);
      buyer.getItems().clear();
      buyer.getItems().put("silver", dk.dodgame.domain.character.model.CharacterItem.builder()
          .itemName("silver").itemKey(new dk.dodgame.domain.item.ItemKey("silver")).quantity(100).build());
    });
    var start = new java.util.concurrent.CountDownLatch(1);
    try (var pool = java.util.concurrent.Executors.newFixedThreadPool(2)) {
      var one = pool.submit(() -> race(start, "shop-test", "123"));
      var two = pool.submit(() -> race(start, "second-owner", second.getId()));
      start.countDown();
      assertThat(one.get() + two.get()).isEqualTo(1);
    } catch (Exception failure) { throw new AssertionError(failure); }
    assertThat(shop.offers().getFirst().quantity()).isZero();

    tx.executeWithoutResult(status -> {
      var buyer = characters.findById("123").orElseThrow();
      assertThat(buyer.getItems().values().stream().filter(i -> i.getItemKey().getKeyValue().equals("gul.mennon"))
          .mapToInt(i -> i.getQuantity()).sum()).isBetween(1, 2);
    });
  }
  private int race(java.util.concurrent.CountDownLatch start, String owner, String id) throws Exception {
    start.await();
    try {
      shop.purchase(owner, id, PotionTrade.Product.GUL_MENNON);
      return 1;
    } catch (OutOfStockException | org.springframework.dao.ConcurrencyFailureException conflict) {
      return 0;
    }
  }
}
