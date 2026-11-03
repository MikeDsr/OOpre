import org.junit.Test;
import static org.junit.Assert.*;

public class EquipmentTest {

    @Test
    public void testNormalCreation() {
        Equipment equipment = new Sword("Epic_Sword", 100, 20);
        assertEquals("Epic_Sword", equipment.getId());
        assertEquals(100, equipment.getDurability());
        assertEquals(20, equipment.getEquipmentValue());
        assertEquals("Sword", equipment.getType());
        assertFalse(equipment instanceof Usable);
    }

    @Test
    public void testTypes() {
        Equipment helmet = new Helmet("H", 1, 1);
        Equipment chestplate = new Chestplate("C", 1, 1);
        Equipment leggings = new Leggings("L", 1, 1);
        Equipment boots = new Boots("B", 1, 1);
        assertEquals("Helmet", helmet.getType());
        assertEquals("Chestplate", chestplate.getType());
        assertEquals("Leggings", leggings.getType());
        assertEquals("Boots", boots.getType());
        assertTrue(helmet instanceof Usable);
        assertTrue(chestplate instanceof Usable);
        assertTrue(leggings instanceof Usable);
        assertTrue(boots instanceof Usable);
    }

    @Test
    public void testDurabilityBoundary() {
        assertEquals(1, new Sword("A", 1, 0).getDurability());
        assertEquals(200000, new Sword("B", 200000, 0).getDurability());
    }

    @Test
    public void testDurabilityTooSmall() {
        try {
            new Sword("A", 0, 0);
            fail();
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testDurabilityTooLarge() {
        try {
            new Helmet("A", 200001, 0);
            fail();
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testEquipmentValueBoundary() {
        assertEquals(0, new Boots("A", 1, 0).getEquipmentValue());
        assertEquals(200000, new Boots("B", 1, 200000).getEquipmentValue());
    }

    @Test
    public void testEquipmentValueTooSmall() {
        try {
            new Chestplate("A", 1, -1);
            fail();
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testEquipmentValueTooLarge() {
        try {
            new Leggings("A", 1, 200001);
            fail();
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testConsumeDurability() {
        Equipment equipment = new Sword("S", 10, 5);
        equipment.consumeDurability(9);
        assertEquals(1, equipment.getDurability());
        assertFalse(equipment.isBroken());
        equipment.consumeDurability(1);
        assertEquals(0, equipment.getDurability());
        assertTrue(equipment.isBroken());
        equipment.consumeDurability(5);
        assertTrue(equipment.isBroken());
    }

    @Test
    public void testUseArmor() {
        Player p = new Player("A", 10, 10, 0, 1);
        Helmet helmet = new Helmet("H", 1, 1);
        Chestplate chestplate = new Chestplate("C", 1, 2);
        Leggings leggings = new Leggings("L", 1, 3);
        Boots boots = new Boots("B", 1, 4);
        p.addItem(helmet);
        p.addItem(chestplate);
        p.addItem(leggings);
        p.addItem(boots);
        helmet.use(p);
        chestplate.use(p);
        leggings.use(p);
        boots.use(p);
        assertNull(p.getMainHandItem());
        assertEquals(4, p.getItemCount());
        assertEquals(10, p.getArmorValue());
    }

    @Test
    public void testUseArmorSwapWithEquipped() {
        Player p = new Player("A", 10, 10, 0, 1);
        Helmet h1 = new Helmet("H1", 1, 1);
        Helmet h2 = new Helmet("H2", 1, 7);
        p.addItem(h1);
        h1.use(p);
        p.addItem(h2);
        h2.use(p);
        assertSame(h1, p.getMainHandItem());
        assertEquals(7, p.getArmorValue());
        assertEquals(2, p.getItemCount());
    }
}
