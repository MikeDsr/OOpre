import org.junit.Test;
import static org.junit.Assert.*;

public class PlayerTest {

    @Test
    public void testInit() {
        Player p = new Player("Alice", 50, 100, 10, 5);
        assertEquals("Alice", p.getName());
        assertEquals(50, p.getHitPoint());
        assertEquals(100, p.getMaxHitPoint());
        assertEquals(10, p.getExtraHitPoint());
        assertEquals(5, p.getBaseAttackDamage());
        assertEquals(0, p.getItemCount());
        assertEquals(0, p.getSlotId());
        assertFalse(p.isDead());
    }

    @Test
    public void testSetterBoundary() {
        Player p = new Player("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", 1, 1, 0, 1);
        p.setHitPoint(5000);
        p.setMaxHitPoint(5000);
        p.setExtraHitPoint(5000);
        p.setBaseAttackDamage(200000);
        assertEquals(5000, p.getHitPoint());
        assertEquals(200000, p.getBaseAttackDamage());
    }

    @Test
    public void testNullName() {
        try {
            new Player(null, 1, 1, 0, 1);
            fail();
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testBlankName() {
        try {
            new Player("  ", 1, 1, 0, 1);
            fail();
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testLongName() {
        try {
            new Player("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", 1, 1, 0, 1);
            fail();
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testHitPointTooSmall() {
        try {
            new Player("A", 0, 1, 0, 1);
            fail();
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testHitPointTooLarge() {
        try {
            new Player("A", 5001, 1, 0, 1);
            fail();
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testMaxHitPointTooSmall() {
        try {
            new Player("A", 1, 0, 0, 1);
            fail();
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testMaxHitPointTooLarge() {
        try {
            new Player("A", 1, 5001, 0, 1);
            fail();
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testExtraTooSmall() {
        try {
            new Player("A", 1, 1, -1, 1);
            fail();
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testExtraTooLarge() {
        try {
            new Player("A", 1, 1, 5001, 1);
            fail();
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testAtkTooSmall() {
        try {
            new Player("A", 1, 1, 0, 0);
            fail();
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testAtkTooLarge() {
        try {
            new Player("A", 1, 1, 0, 200001);
            fail();
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testHeal() {
        Player p = new Player("A", 50, 100, 0, 1);
        p.heal(20);
        assertEquals(70, p.getHitPoint());
        p.heal(1000);
        assertEquals(100, p.getHitPoint());
    }

    @Test
    public void testAddExtraAndAtk() {
        Player p = new Player("A", 50, 100, 0, 1);
        p.addExtraHitPoint(5);
        p.addBaseAttackDamage(9);
        assertEquals(5, p.getExtraHitPoint());
        assertEquals(10, p.getBaseAttackDamage());
    }

    @Test
    public void testDamageOnlyExtra() {
        Player p = new Player("A", 50, 100, 20, 1);
        p.damage(20);
        assertEquals(0, p.getExtraHitPoint());
        assertEquals(50, p.getHitPoint());
    }

    @Test
    public void testDamageExtraAndHp() {
        Player p = new Player("A", 50, 100, 20, 1);
        p.damage(30);
        assertEquals(0, p.getExtraHitPoint());
        assertEquals(40, p.getHitPoint());
        assertFalse(p.isDead());
    }

    @Test
    public void testDamageToDeathClearsInventory() {
        Player p = new Player("A", 50, 100, 20, 1);
        p.addItem(new Sword("E", 1, 1));
        p.damage(70);
        assertEquals(0, p.getHitPoint());
        assertTrue(p.isDead());
        assertEquals(0, p.getItemCount());
    }

    @Test
    public void testItems() {
        Player p = new Player("A", 50, 100, 0, 1);
        Item e = new Sword("E", 1, 1);
        p.addItem(e);
        assertEquals(1, p.getItemCount());
        assertSame(e, p.findItem("E"));
        assertNull(p.findItem("X"));
        assertSame(e, p.removeItem("E"));
        assertNull(p.removeItem("E"));
        assertEquals(0, p.getItemCount());
    }

    @Test
    public void testGetInfoAlive() {
        Player p = new Player("A", 50, 100, 10, 5);
        p.addItem(new Sword("E1", 1, 1));
        p.addItem(new Sword("E2", 1, 1));
        p.addItem(new HealPotion("H", 1));
        assertEquals("A alive 50/100 +10 baseAtk=5 with 3 item(s) with 2 type(s)", p.getInfo());
    }

    @Test
    public void testGetInfoDead() {
        Player p = new Player("A", 10, 100, 0, 5);
        p.damage(100);
        assertEquals("A dead 0/100 +0 baseAtk=5 with 0 item(s) with 0 type(s)", p.getInfo());
    }

    @Test
    public void testSlotId() {
        Player p = new Player("A", 1, 1, 0, 1);
        p.setSlotId(8);
        assertEquals(8, p.getSlotId());
        p.setSlotId(0);
        assertEquals(0, p.getSlotId());
    }

    @Test
    public void testSlotIdTooSmall() {
        Player p = new Player("A", 1, 1, 0, 1);
        try {
            p.setSlotId(-1);
            fail();
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testSlotIdTooLarge() {
        Player p = new Player("A", 1, 1, 0, 1);
        try {
            p.setSlotId(9);
            fail();
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testDamageExactlyHp() {
        Player p = new Player("A", 50, 100, 20, 1);
        p.damage(19);
        assertEquals(1, p.getExtraHitPoint());
        assertEquals(50, p.getHitPoint());
        p.damage(50);
        assertEquals(0, p.getExtraHitPoint());
        assertEquals(1, p.getHitPoint());
        p.damage(1);
        assertEquals(0, p.getHitPoint());
        assertTrue(p.isDead());
    }

    @Test
    public void testMainHandAndSwap() {
        Player p = new Player("A", 50, 100, 0, 1);
        assertNull(p.getMainHandItem());
        assertEquals(0, p.getMainHandDamage());
        Item potion = new HealPotion("P", 1);
        Item sword = new Sword("S", 10, 7);
        p.addItem(potion);
        p.addItem(sword);
        assertSame(potion, p.getMainHandItem());
        assertEquals(0, p.getMainHandDamage());
        p.setSlotId(1);
        assertSame(sword, p.getMainHandItem());
        assertEquals(7, p.getMainHandDamage());
        p.swapSlots(0, 1);
        assertSame(potion, p.getMainHandItem());
        p.swapSlots(1, 8);
        assertNull(p.getMainHandItem());
        p.setSlotId(8);
        assertSame(potion, p.getMainHandItem());
        assertEquals(2, p.getItemCount());
    }

    @Test
    public void testEquipAndArmorValue() {
        Player p = new Player("A", 50, 100, 0, 1);
        assertEquals(0, p.getArmorValue());
        Item helmet = new Helmet("H", 10, 1);
        Item chestplate = new Chestplate("C", 10, 2);
        Item leggings = new Leggings("L", 10, 3);
        Item boots = new Boots("B", 10, 4);
        p.addItem(helmet);
        p.addItem(chestplate);
        p.addItem(leggings);
        p.addItem(boots);
        p.addItem(new Sword("S", 10, 100));
        assertEquals(0, p.getArmorValue());
        p.equipItem(helmet, Inventory.HELMET_SLOT);
        p.equipItem(chestplate, Inventory.CHESTPLATE_SLOT);
        p.equipItem(leggings, Inventory.LEGGINGS_SLOT);
        p.equipItem(boots, Inventory.BOOTS_SLOT);
        assertEquals(10, p.getArmorValue());
        assertEquals(5, p.getItemCount());
        p.equipItem(new Helmet("Ghost", 10, 50), Inventory.HELMET_SLOT);
        assertEquals(10, p.getArmorValue());
    }

    @Test
    public void testAttackDamageBare() {
        Player a = new Player("A", 50, 100, 0, 5);
        Player b = new Player("B", 50, 100, 0, 5);
        assertEquals(5, a.attackDamage(b));
    }

    @Test
    public void testAttackDamageMaxReduction() {
        Player a = new Player("A", 50, 100, 0, 5);
        Player b = new Player("B", 50, 100, 0, 5);
        Item sword = new Sword("S", 10, 5);
        a.addItem(sword);
        Item helmet = new Helmet("H", 10, 25);
        b.addItem(helmet);
        b.equipItem(helmet, Inventory.HELMET_SLOT);
        assertEquals(2, a.attackDamage(b));
    }

    @Test
    public void testAttackDamagePartialReduction() {
        Player a = new Player("A", 50, 100, 0, 10);
        Player b = new Player("B", 50, 100, 0, 5);
        a.addItem(new Sword("S", 10, 100));
        Item boots = new Boots("Bo", 10, 10);
        b.addItem(boots);
        b.equipItem(boots, Inventory.BOOTS_SLOT);
        assertEquals(102, a.attackDamage(b));

        Player c = new Player("C", 50, 100, 0, 10);
        c.addItem(new HealPotion("P", 1));
        assertEquals(6, c.attackDamage(b));
    }

    @Test
    public void testConsumeMainHandDurability() {
        Player p = new Player("A", 50, 100, 0, 1);
        Equipment sword = new Sword("S", 10, 1);
        p.addItem(sword);
        p.addItem(new HealPotion("P", 1));
        p.consumeMainHandDurability(3);
        assertEquals(7, sword.getDurability());
        p.consumeMainHandDurability(7);
        assertNull(p.getMainHandItem());
        assertNull(p.findItem("S"));
        p.setSlotId(1);
        p.consumeMainHandDurability(100);
        assertNotNull(p.findItem("P"));
        p.setSlotId(2);
        p.consumeMainHandDurability(100);
        assertEquals(1, p.getItemCount());
    }

    @Test
    public void testConsumeArmorDurability() {
        Player p = new Player("A", 50, 100, 0, 1);
        Equipment helmet = new Helmet("H", 5, 1);
        Equipment chestplate = new Chestplate("C", 10, 2);
        Equipment leggings = new Leggings("L", 3, 3);
        Equipment boots = new Boots("B", 20, 4);
        p.addItem(helmet);
        p.addItem(chestplate);
        p.addItem(leggings);
        p.addItem(boots);
        p.equipItem(helmet, Inventory.HELMET_SLOT);
        p.equipItem(chestplate, Inventory.CHESTPLATE_SLOT);
        p.equipItem(leggings, Inventory.LEGGINGS_SLOT);
        p.consumeArmorDurability(5);
        assertNull(p.findItem("H"));
        assertNull(p.findItem("L"));
        assertEquals(5, chestplate.getDurability());
        assertEquals(20, boots.getDurability());
        assertEquals(2, p.getArmorValue());
        assertEquals(2, p.getItemCount());
    }
}
