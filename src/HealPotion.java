public class HealPotion extends Potion {
    public HealPotion(String itemId,int amplifier) {
        super(itemId,amplifier);
    }
    
    @Override 
    public void use(Player target) {
        target.heal(getAmplifier());
    }

    @Override 
    public String getType() {
        return "HealPotion";
    }
}
