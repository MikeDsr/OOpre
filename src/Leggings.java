public class Leggings extends Equipment implements Usable {
    public Leggings(String itemId,int durability,int equipmentValue) {
        super(itemId, durability, equipmentValue);
    }

    @Override
    public void use(Player target) {
        target.equipItem(this, Inventory.LEGGINGS_SLOT);
    }

    @Override 
    public String getType() {
        return "Leggings";
    }
}