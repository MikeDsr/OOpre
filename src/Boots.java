public class Boots extends Equipment implements Usable {
    public Boots(String itemId,int durability,int equipmentValue) {
        super(itemId, durability, equipmentValue);
    }

    @Override
    public void use(Player target) {
        target.equipItem(this, Inventory.BOOTS_SLOT);
    }

    @Override 
    public String getType() {
        return "Boots";
    }
}