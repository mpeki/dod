package dk.dodgame.domain.inventory;

import static org.assertj.core.api.Assertions.*;
import dk.dodgame.domain.character.CharacterRepository;
import dk.dodgame.domain.character.model.*;
import dk.dodgame.domain.character.model.body.*;
import dk.dodgame.domain.item.ItemKey;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:item-action-test;DB_CLOSE_DELAY=-1;NON_KEYWORDS=value")
@Tag("regression")
class ItemActionIntegrationTest {
  @Autowired CharacterRepository characters;
  @Autowired ItemActionService actions;
  @Autowired PlatformTransactionManager transactions;

  @Test
  void onlyOneConcurrentRequestConsumesTheLastDose() throws Exception {
    var tx = new TransactionTemplate(transactions);
    tx.executeWithoutResult(status -> {
      var character = characters.findById("123").orElseThrow();
      character.setOwner("consumer");
      character.setState(CharacterState.READY_TO_PLAY);
      character.getBody().setTotal(new BodyPart(20, 1));
      character.getItems().clear();
      character.getItems().put("dose", CharacterItem.builder().itemName("dose")
          .itemKey(new ItemKey("gul.mennon")).quantity(1).build());
    });
    var start = new java.util.concurrent.CountDownLatch(1);
    try (var executor = java.util.concurrent.Executors.newFixedThreadPool(2)) {
      var one = executor.submit(() -> consume(start));
      var two = executor.submit(() -> consume(start));
      start.countDown();
      assertThat(one.get() + two.get()).isEqualTo(1);
    }
    tx.executeWithoutResult(status -> {
      var character = characters.findById("123").orElseThrow();
      assertThat(character.getItems()).doesNotContainKey("dose");
      assertThat(character.getBody().getTotal().getCurrentHP()).isBetween(2, 7);
    });
  }

  private int consume(java.util.concurrent.CountDownLatch start) throws Exception {
    start.await();
    try {
      actions.execute("consumer", "123", new ItemAction.Request("dose", ItemAction.CONSUME));
      return 1;
    } catch (org.springframework.web.server.ResponseStatusException conflict) {
      assertThat(conflict.getStatusCode().value()).isEqualTo(409);
      return 0;
    } catch (org.springframework.dao.ConcurrencyFailureException conflict) { return 0; }
  }
}
