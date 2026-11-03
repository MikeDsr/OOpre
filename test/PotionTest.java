import org.junit.Test;
import static org.junit.Assert.*;

public class PotionTest {

    private Player newPlayer() {

        return new Player("Target", 50, 100, 10, 5);
    }

    @Test
    public void testAmplifierAndBoundary() {
        Potion p = new HealPotion("P1", 1);
        assertEquals(1, p.getAmplifier());
        p.setAmplifier(5000);
        assertEquals(5000, p.getAmplifier());
        assertEquals("P1", p.getId());
        assertTrue(p instanceof Usable);
    }

    @Test
    public void testAmplifierTooSmall() {
        try {
            new HealPotion("P", 0);
            fail();
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testAmplifierTooLarge() {
        try {
            new DamagePotion("P", 5001);
            fail();
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testHealPotion() {
        Player t = newPlayer();
        HealPotion p = new HealPotion("H", 30);
        assertEquals("HealPotion", p.getType());
        p.use(t);
        assertEquals(80, t.getHitPoint());
        p.use(t);
        assertEquals(100, t.getHitPoint());
    }

    @Test
    public void testAbsorptionPotion() {
        Player t = newPlayer();
        AbsorptionPotion p = new AbsorptionPotion("A", 20);
        assertEquals("AbsorptionPotion", p.getType());
        p.use(t);
        assertEquals(30, t.getExtraHitPoint());
    }

    @Test
    public void testDamagePotion() {
        Player t = newPlayer();
        DamagePotion p = new DamagePotion("D", 15);
        assertEquals("DamagePotion", p.getType());
        p.use(t);
        assertEquals(0, t.getExtraHitPoint());
        assertEquals(45, t.getHitPoint());
    }

    @Test
    public void testDamagePotionIgnoresAttack() {
        Player t = newPlayer();
        t.addBaseAttackDamage(1000);
        new DamagePotion("D", 5).use(t);
        assertEquals(5, t.getExtraHitPoint());
        assertEquals(50, t.getHitPoint());
    }

    @Test
    public void testStrengthPotion() {
        Player t = newPlayer();
        StrengthPotion p = new StrengthPotion("S", 7);
        assertEquals("StrengthPotion", p.getType());
        p.use(t);
        assertEquals(12, t.getBaseAttackDamage());
    }
}
