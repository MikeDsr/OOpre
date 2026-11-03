public class Sword extends Equipment {
    public Sword(String itemId,int durability,int equipmentValue) {
        super(itemId, durability, equipmentValue);
    }

    @Override 
    public String getType() {
        return "Sword";
    }
}