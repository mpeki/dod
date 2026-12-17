package dk.dodgame.domain.character.model;

import static dk.dodgame.util.BaseTestUtil.TEST_OWNER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dk.dodgame.domain.character.model.body.HumanoidBody;
import dk.dodgame.domain.race.model.Race;
import dk.dodgame.domain.skill.SkillKey;
import dk.dodgame.util.RandomObjectFiller;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("regression")
class BeingTest {

  RandomObjectFiller rof = new RandomObjectFiller();

  @Test
  void testConstructors() {
    HumanoidBody humanoidBody = new HumanoidBody();
    Race race = new Race();
    assertThrows(NullPointerException.class, () -> new DODCharacter(null, TEST_OWNER, race, humanoidBody));
    assertThrows(NullPointerException.class, () -> new DODCharacter("test", TEST_OWNER, null, humanoidBody));
  }

  @Test
  void testRequiredArgsConstructor() {
    DODCharacter newChar = new DODCharacter("Peter", TEST_OWNER, new Race(null, "human", SkillKey.toSkillKey("common"), null), new HumanoidBody());
    assertNotNull(newChar);
    assertEquals("Peter", newChar.getName());
  }

  @Test
  void testExpectedNullPointers() throws Exception {
    DODCharacter firstObject = new DODCharacter();
    assertThrows(NullPointerException.class, () -> {
      firstObject.setRace(null);
    });
  }

  @Test
  void testEquals() throws Exception {
    DODCharacter firstObject = rof.createAndFill(DODCharacter.class);
    DODCharacter secondObject = rof.createAndFill(DODCharacter.class);
    assertNotEquals(firstObject, secondObject);
    DODCharacter copied = characterWithSameIdentity(firstObject);
    assertEquals(firstObject, copied);
    copied.setName("abe");
    assertNotEquals(firstObject, copied);
  }

  @Test
  void testEqualsNull() throws Exception {
    DODCharacter firstObject = rof.createAndFill(DODCharacter.class);
    assertFalse(firstObject.equals(null)); //NOSONAR
  }

  @Test
  void testEqualsSame() throws Exception {
    DODCharacter firstObject = rof.createAndFill(DODCharacter.class);
    assertEquals(firstObject, firstObject);
  }

  @Test
  void testHashCode() throws Exception {
    DODCharacter firstObject = rof.createAndFill(DODCharacter.class);
    DODCharacter secondObject = rof.createAndFill(DODCharacter.class);
    assertNotEquals(firstObject.hashCode(), secondObject.hashCode());
    DODCharacter copied = characterWithSameIdentity(firstObject);
    assertEquals(firstObject.hashCode(), copied.hashCode());
    copied.setName("Heman");
    assertNotEquals(firstObject.hashCode(), copied.hashCode());
  }

  @Test
  void testToString() throws Exception {
    DODCharacter firstObject = rof.createAndFill(DODCharacter.class);
    assertTrue(firstObject.toString().contains("id="));
    assertTrue(firstObject.toString().contains("name="));
  }

  private static DODCharacter characterWithSameIdentity(DODCharacter character) {
    DODCharacter copy = new DODCharacter(character.getName(), TEST_OWNER, character.getRace(), character.getBody());
    copy.setId(character.getId());
    return copy;
  }
}
