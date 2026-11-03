import org.junit.Test;
import static org.junit.Assert.*;

public class AidTest {

    @Test
    public void testSubscribeCount() {
        Player a = new Player("A", 10, 10, 0, 1);
        Player b = new Player("B", 10, 10, 0, 1);
        Player c = new Player("C", 10, 10, 0, 1);
        assertEquals(0, a.getSubscribingCount());
        a.addSubscriber(b);
        a.addSubscriber(c);
        assertEquals(2, a.getSubscribingCount());
        a.removeSubscriber(b);
        assertEquals(1, a.getSubscribingCount());
        a.clearSubscribeOnDeath();
        assertEquals(0, a.getSubscribingCount());
    }

    @Test
    public void testCanHelp() {
        Player a = new Player("A", 10, 10, 0, 1);
        Player b = new Player("B", 10, 10, 0, 1);
        Player c = new Player("C", 10, 10, 0, 1);
        Player d = new Player("D", 10, 10, 0, 1);
        a.addSubscriber(b);
        b.addSubscriber(c);
        c.addSubscriber(b);
        assertTrue(a.canHelp(a));
        assertTrue(a.canHelp(b));
        assertTrue(a.canHelp(c));
        assertTrue(c.canHelp(b));
        assertFalse(c.canHelp(a));
        assertFalse(b.canHelp(a));
        assertFalse(a.canHelp(d));
        assertFalse(d.canHelp(a));
    }

    @Test
    public void testDamageTrigger() {
        Player p = new Player("A", 20, 20, 0, 1);
        assertFalse(p.damage(9));
        assertEquals(11, p.getHitPoint());
        assertTrue(p.damage(1));
        assertEquals(10, p.getHitPoint());
        assertFalse(p.damage(5));
        p.addExtraHitPoint(100);
        assertFalse(p.damage(50));
        assertFalse(p.damage(1000));
        assertTrue(p.isDead());
    }

    @Test
    public void testDamageTriggerOddMax() {
        Player p = new Player("A", 21, 21, 0, 1);
        assertFalse(p.damage(10));
        assertEquals(11, p.getHitPoint());
        assertTrue(p.damage(1));
        assertEquals(10, p.getHitPoint());
    }

    @Test
    public void testDeathClearsSubscribing() {
        Player a = new Player("A", 10, 10, 0, 1);
        Player b = new Player("B", 10, 10, 0, 1);
        a.addSubscriber(b);
        a.damage(100);
        assertTrue(a.isDead());
        assertEquals(0, a.getSubscribingCount());
    }

    @Test
    public void testAidUseBestHeal() {
        Player helper = new Player("H", 10, 10, 0, 1);
        Player target = new Player("T", 5, 20, 0, 1);
        helper.addSubscriber(target);
        helper.addItem(new HealPotion("h3", 3));
        helper.addItem(new HealPotion("h5a", 5));
        helper.addItem(new HealPotion("h5b", 5));
        helper.addItem(new AbsorptionPotion("abs", 9));
        helper.onAidEvent(target);
        assertEquals(10, target.getHitPoint());
        assertEquals(0, target.getExtraHitPoint());
        assertNull(helper.findItem("h5a"));
        assertNotNull(helper.findItem("h5b"));
        assertNotNull(helper.findItem("h3"));
        assertNotNull(helper.findItem("abs"));
        assertEquals(3, helper.getItemCount());
    }

    @Test
    public void testAidFullHpUseAbsorption() {
        Player helper = new Player("H", 10, 10, 0, 1);
        Player target = new Player("T", 20, 20, 0, 1);
        helper.addSubscriber(target);
        helper.addItem(new HealPotion("heal", 5));
        helper.addItem(new AbsorptionPotion("a2", 2));
        helper.addItem(new AbsorptionPotion("a7", 7));
        helper.onAidEvent(target);
        assertEquals(20, target.getHitPoint());
        assertEquals(7, target.getExtraHitPoint());
        assertNotNull(helper.findItem("heal"));
        assertNull(helper.findItem("a7"));
    }

    @Test
    public void testAidNoHealUseAbsorption() {
        Player helper = new Player("H", 10, 10, 0, 1);
        Player target = new Player("T", 5, 20, 0, 1);
        helper.addSubscriber(target);
        helper.addItem(new DamagePotion("dmg", 5));
        helper.addItem(new AbsorptionPotion("a4", 4));
        helper.onAidEvent(target);
        assertEquals(5, target.getHitPoint());
        assertEquals(4, target.getExtraHitPoint());
        assertEquals(1, helper.getItemCount());
    }

    @Test
    public void testAidNothingToUse() {
        Player helper = new Player("H", 10, 10, 0, 1);
        Player target = new Player("T", 5, 20, 0, 1);
        helper.addSubscriber(target);
        helper.addItem(new StrengthPotion("s", 5));
        helper.addItem(new Sword("sw", 5, 5));
        helper.onAidEvent(target);
        assertEquals(5, target.getHitPoint());
        assertEquals(0, target.getExtraHitPoint());
        assertEquals(2, helper.getItemCount());
    }

    @Test
    public void testAidCannotHelp() {
        Player stranger = new Player("S", 10, 10, 0, 1);
        Player target = new Player("T", 5, 20, 0, 1);
        stranger.addItem(new HealPotion("heal", 5));
        stranger.onAidEvent(target);
        assertEquals(5, target.getHitPoint());
        assertEquals(1, stranger.getItemCount());
    }

    @Test
    public void testAidSelf() {
        Player p = new Player("P", 5, 20, 0, 1);
        p.addItem(new HealPotion("heal", 3));
        p.onAidEvent(p);
        assertEquals(8, p.getHitPoint());
        assertEquals(0, p.getItemCount());
    }

    @Test
    public void testCommandSubscribe() {
        GameSystem gs = new GameSystem();
        gs.execute("add_player A 20 20 0 1");
        gs.execute("add_player B 20 20 0 1");
        gs.execute("add_player C 20 20 0 1");
        Player a = gs.findPlayer("A");
        Player b = gs.findPlayer("B");
        gs.execute("add_subscribe A B");
        gs.execute("add_subscribe A C");
        gs.execute("add_subscribe B A");
        assertEquals(2, a.getSubscribingCount());
        assertEquals(1, b.getSubscribingCount());
        gs.execute("remove_subscribe A B");
        assertEquals(1, a.getSubscribingCount());
        assertFalse(a.canHelp(b));
        assertTrue(a.canHelp(gs.findPlayer("C")));
        gs.execute("add_subscribe Nobody A");
        gs.execute("add_subscribe A Nobody");
        gs.execute("remove_subscribe Nobody A");
        gs.execute("remove_subscribe A Nobody");
        assertEquals(1, a.getSubscribingCount());
    }

    @Test
    public void testCommandSubscribeDead() {
        GameSystem gs = new GameSystem();
        gs.execute("add_player A 20 20 0 1");
        gs.execute("add_player B 20 20 0 1");
        gs.execute("add_player C 20 20 0 1");
        Player a = gs.findPlayer("A");
        Player c = gs.findPlayer("C");
        gs.execute("add_subscribe A C");
        gs.execute("add_subscribe C A");
        gs.execute("add_potion B doom DamagePotion 100");
        gs.execute("use_item B C");
        assertTrue(c.isDead());
        assertEquals(0, a.getSubscribingCount());
        assertEquals(0, c.getSubscribingCount());
        gs.execute("add_subscribe A C");
        gs.execute("add_subscribe C A");
        gs.execute("remove_subscribe A C");
        gs.execute("remove_subscribe C A");
        assertEquals(0, a.getSubscribingCount());
        assertEquals(0, c.getSubscribingCount());
    }

    @Test
    public void testDeathByAttackRemovesSubscribe() {
        GameSystem gs = new GameSystem();
        gs.execute("add_player A 20 20 0 1");
        gs.execute("add_player B 5 20 0 1");
        gs.execute("add_player C 20 20 0 100");
        Player a = gs.findPlayer("A");
        gs.execute("add_subscribe A B");
        gs.execute("attack C B");
        assertTrue(gs.findPlayer("B").isDead());
        assertEquals(0, a.getSubscribingCount());
    }

    @Test
    public void testSampleAid() {
        GameSystem gs = new GameSystem();
        gs.execute("add_player Alice 20 20 0 1");
        gs.execute("add_player Bob 20 20 0 1");
        gs.execute("add_player Carol 20 20 0 1");
        gs.execute("add_player Dave 20 20 0 6");
        gs.execute("add_subscribe Alice Bob");
        gs.execute("add_subscribe Bob Carol");
        gs.execute("add_potion Alice alice_heal HealPotion 5");
        gs.execute("add_potion Alice alice_abs AbsorptionPotion 2");
        gs.execute("add_potion Bob bob_heal HealPotion 10");
        gs.execute("add_potion Bob bob_abs AbsorptionPotion 3");
        gs.execute("add_potion Carol carol_abs AbsorptionPotion 4");
        Player alice = gs.findPlayer("Alice");
        Player bob = gs.findPlayer("Bob");
        Player carol = gs.findPlayer("Carol");
        gs.execute("attack Dave Carol");
        assertEquals("Carol alive 14/20 +0 baseAtk=1 with 1 item(s) with 1 type(s)",
                carol.getInfo());
        gs.execute("attack Dave Carol");
        assertEquals("Carol alive 20/20 +4 baseAtk=1 with 0 item(s) with 0 type(s)",
                carol.getInfo());
        assertNull(alice.findItem("alice_heal"));
        assertNull(bob.findItem("bob_heal"));
        gs.execute("attack Dave Carol");
        gs.execute("attack Dave Carol");
        assertEquals("Carol alive 12/20 +0 baseAtk=1 with 0 item(s) with 0 type(s)",
                carol.getInfo());
        gs.execute("attack Dave Carol");
        assertEquals("Carol alive 6/20 +5 baseAtk=1 with 0 item(s) with 0 type(s)",
                carol.getInfo());
        assertEquals(0, alice.getItemCount());
        assertEquals(0, bob.getItemCount());
        gs.execute("add_potion Dave doom DamagePotion 20");
        gs.execute("use_item Dave Carol");
        assertEquals("Carol dead 0/20 +0 baseAtk=1 with 0 item(s) with 0 type(s)",
                carol.getInfo());
        assertEquals(0, bob.getSubscribingCount());
        gs.execute("add_subscribe Bob Dave");
        assertEquals(1, bob.getSubscribingCount());
        gs.execute("remove_subscribe Alice Bob");
        assertEquals(0, alice.getSubscribingCount());
    }

    @Test
    public void testAidByDamagePotion() {
        GameSystem gs = new GameSystem();
        gs.execute("add_player A 20 20 0 1");
        gs.execute("add_player B 20 20 0 1");
        gs.execute("add_potion A heal HealPotion 3");
        gs.execute("add_potion B dmg DamagePotion 12");
        Player a = gs.findPlayer("A");
        gs.execute("use_item B A");
        assertEquals(11, a.getHitPoint());
        assertEquals(0, a.getItemCount());
        assertEquals(0, gs.findPlayer("B").getItemCount());
    }

    @Test
    public void testDiamondHelpOnce() {
        GameSystem gs = new GameSystem();
        gs.execute("add_player A 20 20 0 1");
        gs.execute("add_player B 20 20 0 1");
        gs.execute("add_player C 20 20 0 1");
        gs.execute("add_player D 20 20 0 1");
        gs.execute("add_player E 20 20 0 15");
        gs.execute("add_subscribe A B");
        gs.execute("add_subscribe A C");
        gs.execute("add_subscribe B D");
        gs.execute("add_subscribe C D");
        gs.execute("add_potion A h1 HealPotion 1");
        gs.execute("add_potion A h2 HealPotion 1");
        Player a = gs.findPlayer("A");
        Player d = gs.findPlayer("D");
        gs.execute("attack E D");
        assertEquals(6, d.getHitPoint());
        assertEquals(1, a.getItemCount());
        assertNull(a.findItem("h1"));
    }

    @Test
    public void testNoAidWhenNotCrossing() {
        GameSystem gs = new GameSystem();
        gs.execute("add_player A 8 20 0 1");
        gs.execute("add_player B 20 20 0 3");
        gs.execute("add_potion A heal HealPotion 3");
        Player a = gs.findPlayer("A");
        gs.execute("attack B A");
        assertEquals(5, a.getHitPoint());
        assertEquals(1, a.getItemCount());
    }

    @Test
    public void testTriggerAidEvent() {
        GameSystem gs = new GameSystem();
        gs.execute("add_player A 20 20 0 1");
        gs.execute("add_player B 5 20 0 1");
        gs.execute("add_player C 20 20 0 1");
        gs.execute("add_subscribe A B");
        gs.execute("add_potion A heal HealPotion 4");
        gs.execute("add_potion C heal2 HealPotion 4");
        Player b = gs.findPlayer("B");
        gs.triggerAidEvent(b);
        assertEquals(9, b.getHitPoint());
        assertEquals(1, gs.findPlayer("C").getItemCount());
    }
}
