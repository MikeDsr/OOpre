public class Helmet extends Equipment implements Usable {
    public Helmet(String itemId,int durability,int equipmentValue) {
        super(itemId, durability, equipmentValue);
    }

    @Override
    public void use(Player target) {
        target.equipItem(this, Inventory.HELMET_SLOT);
    }

    @Override 
    public String getType() {
        return "Helmet";
    }
}
