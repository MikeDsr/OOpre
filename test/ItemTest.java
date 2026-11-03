import org.junit.Test;
import static org.junit.Assert.*;

public class ItemTest {

    @Test
    public void testValidId() {
        Item item = new Sword("Sword", 10, 1);
        assertEquals("Sword", item.getId());
        item.setId("Shield");
        assertEquals("Shield", item.getId());
    }

    @Test
    public void testIdLengthBoundary() {
        String id40 = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
        assertEquals(id40, new Sword(id40, 1, 1).getId());
    }

    @Test
    public void testNullId() {
        try {
            new Sword(null, 10, 1);
            fail();
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testBlankId() {
        try {
            new HealPotion("   ", 10);
            fail();
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testTooLongId() {
        try {
            new Helmet("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", 10, 1);
            fail();
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }
}
