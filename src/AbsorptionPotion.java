public class AbsorptionPotion extends Potion {
    public AbsorptionPotion(String itemId,int amplifier) {
        super(itemId,amplifier);
    }
    
    @Override 
    public void use(Player target) {
        target.addExtraHitPoint(getAmplifier());
    }

    @Override 
    public String getType() {
        return "AbsorptionPotion";
    }
}
