import org.junit.Test;
import static org.junit.Assert.*;

public class InventoryTest {

    @Test
    public void testEmpty() {
        Inventory inv = new Inventory();
        assertEquals(0, inv.getItemCount());
        assertEquals(0, inv.getTypeCount());
        assertNull(inv.findItem("X"));
        assertNull(inv.removeItem("X"));
        for (int i = 0; i < Inventory.TOTAL_SLOTS; i++) {
            assertNull(inv.getItem(i));
        }
    }

    @Test
    public void testAddFindRemove() {
        Inventory inv = new Inventory();
        Item a = new Sword("A", 10, 1);
        Item b = new HealPotion("B", 10);
        assertEquals(0, inv.addItem(a));
        assertEquals(1, inv.addItem(b));
        assertEquals(2, inv.getItemCount());
        assertSame(b, inv.findItem("B"));
        assertSame(a, inv.getItem(0));
        assertNull(inv.findItem("C"));

        assertNull(inv.removeItem("C"));
        assertEquals(2, inv.getItemCount());
        assertSame(a, inv.removeItem("A"));
        assertNull(inv.getItem(0));
        assertNull(inv.findItem("A"));
        assertEquals(1, inv.getItemCount());

        Item c = new DamagePotion("C", 1);
        assertEquals(0, inv.addItem(c));
    }

    @Test
    public void testFull() {
        Inventory inv = new Inventory();
        for (int i = 0; i < Inventory.NORMAL_SLOT_COUNT; i++) {
            assertEquals(i, inv.addItem(new HealPotion("P" + i, 1)));
        }
        assertEquals(-1, inv.addItem(new HealPotion("X", 1)));
        assertNull(inv.findItem("X"));
        assertEquals(36, inv.getItemCount());
        assertNull(inv.getItem(Inventory.HELMET_SLOT));
    }

    @Test
    public void testTypeCount() {
        Inventory inv = new Inventory();
        inv.addItem(new Sword("E1", 10, 1));
        inv.addItem(new Sword("E2", 10, 1));
        inv.addItem(new HealPotion("H1", 10));
        inv.addItem(new HealPotion("H2", 10));
        inv.addItem(new DamagePotion("D", 10));
        inv.addItem(new AbsorptionPotion("A", 10));
        inv.addItem(new StrengthPotion("S", 10));
        inv.addItem(new Helmet("He", 10, 1));
        inv.addItem(new Chestplate("Ch", 10, 1));
        inv.addItem(new Leggings("Le", 10, 1));
        inv.addItem(new Boots("Bo", 10, 1));
        assertEquals(11, inv.getItemCount());
        assertEquals(9, inv.getTypeCount());
    }

    @Test
    public void testSwap() {
        Inventory inv = new Inventory();
        Item a = new Sword("A", 10, 1);
        Item b = new HealPotion("B", 10);
        inv.addItem(a);
        inv.addItem(b);

        inv.swap(0, 0);
        assertSame(a, inv.getItem(0));

        inv.swap(5, 6);
        assertNull(inv.getItem(5));
        assertNull(inv.getItem(6));

        inv.swap(0, 1);
        assertSame(b, inv.getItem(0));
        assertSame(a, inv.getItem(1));

        inv.swap(0, 10);
        assertNull(inv.getItem(0));
        assertSame(b, inv.getItem(10));

        inv.swap(20, 1);
        assertNull(inv.getItem(1));
        assertSame(a, inv.getItem(20));

        assertSame(a, inv.removeItem("A"));
        assertNull(inv.getItem(20));
        assertSame(b, inv.removeItem("B"));
        assertNull(inv.getItem(10));
        assertEquals(0, inv.getItemCount());
    }

    @Test
    public void testEquip() {
        Inventory inv = new Inventory();
        Item h1 = new Helmet("H1", 10, 1);
        Item h2 = new Helmet("H2", 10, 2);
        inv.addItem(h1);
        inv.addItem(h2);
        inv.equip(h1, Inventory.HELMET_SLOT);
        assertSame(h1, inv.getItem(Inventory.HELMET_SLOT));
        assertNull(inv.getItem(0));

        inv.equip(h2, Inventory.HELMET_SLOT);
        assertSame(h2, inv.getItem(Inventory.HELMET_SLOT));
        assertSame(h1, inv.getItem(1));

        inv.equip(new Boots("Ghost", 1, 1), Inventory.BOOTS_SLOT);
        assertNull(inv.getItem(Inventory.BOOTS_SLOT));
        assertEquals(2, inv.getItemCount());

        assertEquals(0, inv.addItem(new HealPotion("P", 1)));
    }

    @Test
    public void testConsumeDurabilityAtSlot() {
        Inventory inv = new Inventory();
        Equipment sword = new Sword("S", 10, 1);
        inv.addItem(sword);
        inv.addItem(new HealPotion("P", 1));

        inv.consumeDurabilityAtSlot(0, 4);
        assertEquals(6, sword.getDurability());
        assertSame(sword, inv.getItem(0));

        inv.consumeDurabilityAtSlot(1, 100);
        assertNotNull(inv.findItem("P"));

        inv.consumeDurabilityAtSlot(2, 100);
        assertEquals(2, inv.getItemCount());

        inv.consumeDurabilityAtSlot(0, 6);
        assertNull(inv.getItem(0));
        assertNull(inv.findItem("S"));
        assertEquals(1, inv.getItemCount());
    }

    @Test
    public void testBestHealPotion() {
        Inventory inv = new Inventory();
        assertNull(inv.getBestHealPotion());
        inv.addItem(new AbsorptionPotion("A", 100));
        assertNull(inv.getBestHealPotion());
        HealPotion h3 = new HealPotion("H3", 3);
        HealPotion h8a = new HealPotion("H8a", 8);
        HealPotion h8b = new HealPotion("H8b", 8);
        inv.addItem(h3);
        inv.addItem(h8a);
        inv.addItem(h8b);
        assertSame(h8a, inv.getBestHealPotion());
        inv.swap(2, 20);
        assertSame(h8b, inv.getBestHealPotion());
        inv.removeItem("H8b");
        assertSame(h8a, inv.getBestHealPotion());
    }

    @Test
    public void testBestAbsorptionPotion() {
        Inventory inv = new Inventory();
        assertNull(inv.getBestAbsorptionPotion());
        inv.addItem(new HealPotion("H", 100));
        assertNull(inv.getBestAbsorptionPotion());
        AbsorptionPotion a1 = new AbsorptionPotion("A1", 1);
        AbsorptionPotion a6a = new AbsorptionPotion("A6a", 6);
        AbsorptionPotion a6b = new AbsorptionPotion("A6b", 6);
        inv.addItem(a1);
        inv.addItem(a6a);
        inv.addItem(a6b);
        assertSame(a6a, inv.getBestAbsorptionPotion());
        inv.swap(2, 35);
        inv.swap(3, 0);
        assertSame(a6b, inv.getBestAbsorptionPotion());
        inv.swap(0, 35);
        assertSame(a6a, inv.getBestAbsorptionPotion());
    }

    @Test
    public void testClear() {
        Inventory inv = new Inventory();
        inv.addItem(new Sword("E", 10, 1));
        Item h = new Helmet("H", 10, 1);
        inv.addItem(h);
        inv.equip(h, Inventory.HELMET_SLOT);
        inv.clear();
        assertEquals(0, inv.getItemCount());
        assertEquals(0, inv.getTypeCount());
        assertNull(inv.findItem("E"));
        assertNull(inv.getItem(Inventory.HELMET_SLOT));
    }
}
