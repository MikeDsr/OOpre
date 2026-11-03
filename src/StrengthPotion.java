public class StrengthPotion extends Potion {
    public StrengthPotion(String itemId,int amplifier) {
        super(itemId,amplifier);
    }
    
    @Override 
    public void use(Player target) {
        target.addBaseAttackDamage(getAmplifier());
    }

    @Override 
    public String getType() {
        return "StrengthPotion";
    }
}
