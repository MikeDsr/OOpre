public class DamagePotion extends Potion {
    public DamagePotion(String itemId,int amplifier) {
        super(itemId,amplifier);
    }
    
    @Override 
    public void use(Player target) {
        target.damage(getAmplifier());
    }

    @Override 
    public String getType() {
        return "DamagePotion";
    }
}
