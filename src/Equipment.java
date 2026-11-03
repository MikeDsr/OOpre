public abstract class Equipment extends Item {
    private int durability;
    private int equipmentValue;

    public Equipment(String itemId,int durability,int equipmentValue) {
        super(itemId);
        setDurability(durability);
        setEquipmentValue(equipmentValue);
    }

    public void setDurability(int durability) {
        if (durability < 1 || durability > 200000) {
            throw new IllegalArgumentException("装备耐久度不在给定范围内[1,200000]");
        }
        this.durability = durability;
    }

    public void setEquipmentValue(int equipmentValue) {
        if (equipmentValue < 0 || equipmentValue > 200000) {
            throw new IllegalArgumentException("装备主属性不在给定范围内[0,200000]");
        }
        this.equipmentValue = equipmentValue;
    }

    public int getDurability() {
        return this.durability;
    }

    public int getEquipmentValue() {
        return this.equipmentValue;
    }

    public void consumeDurability(int amount) {
        this.durability -= amount;
    }

    public boolean isBroken() {
        return durability <= 0;
    }
}
