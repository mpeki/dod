package dk.dodgame.domain.trade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import dk.dodgame.data.ItemDTO;
import dk.dodgame.domain.changerequest.model.*;
import dk.dodgame.domain.item.*;
import dk.dodgame.domain.item.model.ItemType;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.kie.api.KieServices;
import org.kie.api.builder.Message;
import org.kie.internal.io.ResourceFactory;

@Tag("regression")
class PotionCatalogueTest {
  @Test
  void catalogueCannotCreatePotionsThroughAnyPurchaseType() {
    var kie = KieServices.get();
    var files = kie.newKieFileSystem();
    files.write(ResourceFactory.newClassPathResource("rules/item/PotionCatalogueRules.drl"));
    var build = kie.newKieBuilder(files).buildAll();
    assertThat(build.getResults().getMessages(Message.Level.ERROR)).isEmpty();
    var container = kie.newKieContainer(build.getKieModule().getReleaseId());
    var items = mock(ItemService.class);
    when(items.findItemByKey("gul.mennon")).thenReturn(ItemDTO.builder().itemType(ItemType.POTION).build());
    for (var type : new ChangeType[]{ChangeType.NEW_ITEM, ChangeType.NEW_ITEM_INIT_COMPLETE, ChangeType.NEW_ITEM_PAYMENT}) {
      var session = container.newKieSession();
      try {
        session.setGlobal("itemService", items);
        var request = ChangeRequest.builder().changeType(type).changeKey(new ItemKey("gul.mennon")).modifier(1).build();
        session.insert(request);
        session.getAgenda().getAgendaGroup("new-item").setFocus();
        session.fireAllRules();
        assertThat(request.getStatus()).isEqualTo(ChangeStatus.REJECTED);
        assertThat(request.getStatusLabel()).isEqualTo(ChangeStatusLabel.ITEM_REQUIRES_TRADE);
      } finally {
        session.dispose();
      }
    }
    container.dispose();
  }
}
