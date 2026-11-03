public class Chestplate extends Equipment implements Usable {
    public Chestplate(String itemId,int durability,int equipmentValue) {
        super(itemId, durability, equipmentValue);
    }

    @Override
    public void use(Player target) {
        target.equipItem(this, Inventory.CHESTPLATE_SLOT);
    }

    @Override 
    public String getType() {
        return "Chestplate";
    }
}