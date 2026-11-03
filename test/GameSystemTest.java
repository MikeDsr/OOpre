import org.junit.Test;
import static org.junit.Assert.*;

public class GameSystemTest {

    @Test
    public void testFindPlayer() {
        GameSystem gs = new GameSystem();
        assertNull(gs.findPlayer("A"));
        gs.execute("add_player A 20 20 0 1");
        assertNotNull(gs.findPlayer("A"));
        assertNull(gs.findPlayer("B"));
    }

    @Test
    public void testAddAndRemove() {
        GameSystem gs = new GameSystem();
        gs.execute("add_player   A   50 100 0 5");
        gs.execute("add_potion A h HealPotion 10");
        gs.execute("add_potion A a AbsorptionPotion 10");
        gs.execute("add_potion A d DamagePotion 10");
        gs.execute("add_potion A s StrengthPotion 10");
        gs.execute("add_equipment A e1 Helmet 1 100");
        gs.execute("add_equipment A e2 Chestplate 1 100");
        gs.execute("add_equipment A e3 Leggings 1 100");
        gs.execute("add_equipment A e4 Boots 1 100");
        gs.execute("add_equipment A e5 Sword 1 100");
        gs.execute("query A");
        Player a = gs.findPlayer("A");
        assertEquals("A alive 50/100 +0 baseAtk=5 with 9 item(s) with 9 type(s)", a.getInfo());
        assertTrue(a.findItem("e5") instanceof Sword);
        gs.execute("remove_item A h");
        assertEquals(8, a.getItemCount());
        assertNull(a.findItem("h"));
        gs.execute("remove_item A notExist");
        assertEquals(8, a.getItemCount());
        gs.execute("add_potion A h2 HealPotion 10");
        assertSame(a.findItem("h2"), a.getMainHandItem());
        gs.execute("remove_item Nobody e");
        gs.execute("add_potion Nobody x HealPotion 1");
        gs.execute("add_equipment Nobody y Sword 1 1");
        gs.execute("unknown_command foo");
        assertEquals(9, a.getItemCount());
    }

    @Test
    public void testFullInventory() {
        GameSystem gs = new GameSystem();
        gs.execute("add_player A 50 100 0 5");
        for (int i = 0; i < 36; i++) {
            gs.execute("add_potion A p" + i + " HealPotion 1");
        }
        Player a = gs.findPlayer("A");
        gs.execute("add_potion A x HealPotion 1");
        assertNull(a.findItem("x"));
        gs.execute("add_equipment A y Sword 1 1");
        assertNull(a.findItem("y"));
        assertEquals(36, a.getItemCount());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUnknownPotionType() {
        GameSystem gs = new GameSystem();
        gs.execute("add_player A 50 100 0 5");
        gs.execute("add_potion A x MagicPotion 10");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUnknownEquipmentType() {
        GameSystem gs = new GameSystem();
        gs.execute("add_player A 50 100 0 5");
        gs.execute("add_equipment A x Shield 10 10");
    }

    @Test
    public void testUsePotions() {
        GameSystem gs = new GameSystem();
        gs.execute("add_player A 50 100 0 5");
        gs.execute("add_player B 50 100 0 5");
        gs.execute("add_potion A h HealPotion 10");
        gs.execute("add_potion A a AbsorptionPotion 10");
        gs.execute("add_potion A s StrengthPotion 10");
        gs.execute("add_potion A d DamagePotion 15");
        Player a = gs.findPlayer("A");
        Player b = gs.findPlayer("B");
        gs.execute("use_item A B");
        assertEquals(60, b.getHitPoint());
        assertNull(a.findItem("h"));
        gs.execute("change_slot A 1");
        gs.execute("use_item A B");
        assertEquals(10, b.getExtraHitPoint());
        gs.execute("change_slot A 2");
        gs.execute("use_item A B");
        assertEquals(15, b.getBaseAttackDamage());
        gs.execute("change_slot A 3");
        gs.execute("use_item A B");
        assertEquals(0, b.getExtraHitPoint());
        assertEquals(55, b.getHitPoint());
        assertEquals(0, a.getItemCount());
        gs.execute("use_item A B");
        assertEquals(55, b.getHitPoint());
    }

    @Test
    public void testUseEquipment() {
        GameSystem gs = new GameSystem();
        gs.execute("add_player A 50 100 0 5");
        gs.execute("add_player B 50 100 0 5");
        gs.execute("add_equipment A sw Sword 10 100");
        gs.execute("add_equipment A he Helmet 10 100");
        Player a = gs.findPlayer("A");
        gs.execute("use_item A B");
        assertEquals(2, a.getItemCount());
        assertSame(a.findItem("sw"), a.getMainHandItem());
        gs.execute("swap A 0 1");
        gs.execute("use_item A A");
        assertEquals("A alive 50/100 +0 baseAtk=5 with 2 item(s) with 2 type(s)", a.getInfo());
        assertEquals(10, a.getArmorValue());
        assertNull(a.getMainHandItem());
        assertNotNull(a.findItem("sw"));
    }

    @Test
    public void testUseItemMissingPlayers() {
        GameSystem gs = new GameSystem();
        gs.execute("add_player A 50 100 0 5");
        gs.execute("add_potion A h HealPotion 10");
        gs.execute("use_item Nobody A");
        gs.execute("use_item A Nobody");
        assertEquals(1, gs.findPlayer("A").getItemCount());
    }

    @Test
    public void testChangeSlotAndSwap() {
        GameSystem gs = new GameSystem();
        gs.execute("add_player A 50 100 0 5");
        gs.execute("add_potion A h HealPotion 10");
        gs.execute("add_potion A d DamagePotion 10");
        Player a = gs.findPlayer("A");
        gs.execute("change_slot A 1");
        assertEquals(1, a.getSlotId());
        assertSame(a.findItem("d"), a.getMainHandItem());
        gs.execute("swap A 0 1");
        assertSame(a.findItem("h"), a.getMainHandItem());
        gs.execute("swap A 1 35");
        assertNull(a.getMainHandItem());
        gs.execute("swap A 35 35");
        gs.execute("swap A 20 21");
        gs.execute("change_slot Nobody 3");
        gs.execute("swap Nobody 0 1");
        assertEquals(2, a.getItemCount());
    }

    @Test
    public void testAttack() {
        GameSystem gs = new GameSystem();
        gs.execute("add_player A 20 20 0 5");
        gs.execute("add_player B 20 20 3 2");
        gs.execute("add_equipment A sw Sword 5 20");
        Player a = gs.findPlayer("A");
        Player b = gs.findPlayer("B");
        gs.execute("attack A B");
        assertEquals("B alive 13/20 +0 baseAtk=2 with 0 item(s) with 0 type(s)", b.getInfo());
        assertEquals(10, ((Equipment) a.findItem("sw")).getDurability());
        gs.execute("attack A Nobody");
        gs.execute("attack Nobody A");
        assertEquals(20, a.getHitPoint());
        gs.execute("attack B A");
        assertEquals("A alive 18/20 +0 baseAtk=5 with 1 item(s) with 1 type(s)", a.getInfo());
        gs.execute("attack A B");
        assertEquals(3, b.getHitPoint());
        assertNull(a.findItem("sw"));
        gs.execute("attack A B");
        assertEquals("B dead 0/20 +0 baseAtk=2 with 0 item(s) with 0 type(s)", b.getInfo());
    }

    @Test
    public void testDeadPlayer() {
        GameSystem gs = new GameSystem();
        gs.execute("add_player A 50 100 0 5");
        gs.execute("add_player B 10 100 0 5");
        gs.execute("add_equipment B be Sword 1 1");
        gs.execute("add_potion A d DamagePotion 100");
        gs.execute("add_potion A d2 DamagePotion 1");
        gs.execute("add_potion A h HealPotion 1");
        gs.execute("use_item A B");
        Player a = gs.findPlayer("A");
        Player b = gs.findPlayer("B");
        assertTrue(b.isDead());
        assertEquals(0, b.getItemCount());
        gs.execute("query B");
        assertEquals("B dead 0/100 +0 baseAtk=5 with 0 item(s) with 0 type(s)", b.getInfo());
        gs.execute("add_potion B x HealPotion 1");
        gs.execute("add_equipment B y Sword 1 1");
        gs.execute("remove_item B x");
        gs.execute("use_item B A");
        gs.execute("change_slot A 1");
        gs.execute("use_item A B");
        gs.execute("change_slot B 1");
        gs.execute("swap B 0 1");
        gs.execute("attack B A");
        gs.execute("attack A B");
        assertEquals(0, b.getItemCount());
        assertEquals(0, b.getSlotId());
        assertEquals(2, a.getItemCount());
        assertEquals(50, a.getHitPoint());
    }

    @Test
    public void testLoadSubscribeCommand() {
        GameSystem gs = new GameSystem();
        gs.execute("add_player Alice 20 20 0 1");
        gs.execute("add_player Bob 20 20 0 1");
        gs.execute("add_player Carol 20 20 0 1");
        
        gs.execute("load_subscribe   Alice ( Bob , Carol )   ");
        
        Player alice = gs.findPlayer("Alice");
        assertTrue(alice.canHelp(gs.findPlayer("Bob")));
        assertTrue(alice.canHelp(gs.findPlayer("Carol")));
        
        gs.execute("add_potion Alice heal HealPotion 10");
        gs.execute("add_player Dave 20 20 0 10");
        gs.execute("attack Dave Carol");
    }

    @Test
    public void testSample() {
        GameSystem gs = new GameSystem();
        gs.execute("add_player Alice 20 20 0 5");
        gs.execute("add_player Bob 20 20 0 2");
        Player alice = gs.findPlayer("Alice");
        Player bob = gs.findPlayer("Bob");
        gs.execute("add_equipment Bob helmet Helmet 25 2");
        gs.execute("use_item Bob Bob");
        assertEquals("Bob alive 20/20 +0 baseAtk=2 with 1 item(s) with 1 type(s)", bob.getInfo());
        gs.execute("add_equipment Alice sword Sword 5 2");
        gs.execute("attack Alice Bob");
        assertEquals("Bob alive 18/20 +0 baseAtk=2 with 0 item(s) with 0 type(s)", bob.getInfo());
        gs.execute("query Alice");
        assertEquals("Alice alive 20/20 +0 baseAtk=5 with 0 item(s) with 0 type(s)", alice.getInfo());
        gs.execute("add_potion Alice shield AbsorptionPotion 5");
        gs.execute("add_potion Alice bomb DamagePotion 20");
        gs.execute("use_item Alice Alice");
        assertEquals("Alice alive 20/20 +5 baseAtk=5 with 1 item(s) with 1 type(s)", alice.getInfo());
        gs.execute("change_slot Alice 1");
        gs.execute("swap Alice 0 1");
        gs.execute("attack Alice Bob");
        assertEquals("Bob alive 13/20 +0 baseAtk=2 with 0 item(s) with 0 type(s)", bob.getInfo());
        gs.execute("change_slot Alice 0");
        gs.execute("use_item Alice Bob");
        assertEquals("Bob dead 0/20 +0 baseAtk=2 with 0 item(s) with 0 type(s)", bob.getInfo());
        gs.execute("attack Alice Bob");
        gs.execute("query Alice");
        assertEquals("Alice alive 20/20 +5 baseAtk=5 with 0 item(s) with 0 type(s)", alice.getInfo());
    }

    @Test
    public void testMainClass() {
        assertNotNull(new MainClass());
    }
}
