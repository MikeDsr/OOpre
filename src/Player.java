import java.util.ArrayList;
import java.util.HashSet;

public class Player implements AidObserver {
    private String name;
    private int hitPoint;
    private int maxHitPoint;
    private int extraHitPoint;
    private int baseAttackDamage;
    private int slotId = 0;
    private Inventory inventory = new Inventory();
    private ArrayList<Player> subscribingPlayers = new ArrayList<>();
    
    public Player(String name,int hitPoint,int maxHitPoint,
                  int extraHitPoint,int baseAttackDamage) {
        setName(name);
        setHitPoint(hitPoint);
        setMaxHitPoint(maxHitPoint);
        setExtraHitPoint(extraHitPoint);
        setBaseAttackDamage(baseAttackDamage);
        setSlotId(0);
    }

    public void heal(int amount) {
        hitPoint = Math.min(maxHitPoint, hitPoint + amount);
    }

    public void addExtraHitPoint(int amount) {
        extraHitPoint += amount;
    }

    public boolean damage(int amount) {
        int oldHitPoint = this.hitPoint;

        if (extraHitPoint >= amount) {
            extraHitPoint -= amount;
        } else {
            int remain = amount - extraHitPoint;
            extraHitPoint = 0;
            if (hitPoint > remain) {
                hitPoint -= remain;
            } else {
                hitPoint = 0;
                inventory.clear();
            }
        }

        int newHitPoint = this.hitPoint;
        if (isDead()) {
            this.subscribingPlayers.clear();
        }
        if (newHitPoint > 0 && oldHitPoint * 2 > maxHitPoint && newHitPoint * 2 <= maxHitPoint) {
            return true;
        }
        return false;
    }

    public void addBaseAttackDamage(int amount) {
        baseAttackDamage += amount;
    }

    public int attackDamage(Player target) {
        long a = this.baseAttackDamage;
        long d = getMainHandDamage();
        long v = target.getArmorValue();
        long reduce = Math.min(800, Math.max(8 * v, 40 * v - 20 * d));
        return (int) (((a + d) * (1000 - reduce) + 999) / 1000);
    }

    public boolean canHelp(Player target) {
        HashSet<Player> visited = new HashSet<>();
        return dfs(this,target,visited);
    }

    public boolean dfs(Player player,Player target,HashSet<Player> visited) {
        if (!visited.add(player)) {
            return false;
        }
        if (player == target) {
            return true;
        }
        for (Player follower : player.subscribingPlayers) {
            if (dfs(follower,target,visited)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void onAidEvent(Player target) {
        if (canHelp(target)) {
            aid(target);
        }
    }

    public ArrayList<Player> getSubscribingPlayers() {
        return subscribingPlayers;
    }

    public void aid(Player target) {
        Potion potionToUse = null;
        if (target.getHitPoint() < target.getMaxHitPoint()) {
            potionToUse = this.inventory.getBestHealPotion();
        }
        if (potionToUse == null) {
            potionToUse = this.inventory.getBestAbsorptionPotion();
        }
        if (potionToUse != null) {
            this.inventory.removeItem(potionToUse.getId());
            potionToUse.use(target);
            System.out.println(target.getName() + " (" + target.getHitPoint() + "/"
                    + target.getMaxHitPoint() + " +" + target.getExtraHitPoint()
                    + ") was helped by " + this.getName() + " using \""
                    + potionToUse.getId() + "\" with item type " + potionToUse.getType());
        }
    }

    public void addSubscriber(Player player) {
        subscribingPlayers.add(player);
    }

    public int getSubscribingCount() {
        return subscribingPlayers.size();
    }

    public void clearSubscribeOnDeath() {
        subscribingPlayers.clear();
    }

    public void removeSubscriber(Player player) {
        subscribingPlayers.remove(player);
    }

    public int addItem(Item item) {
        return inventory.addItem(item);
    }

    public Item findItem(String itemId) {
        return inventory.findItem(itemId);
    }

    public Item removeItem(String itemId) {
        return inventory.removeItem(itemId);
    }

    public int getItemCount() {
        return inventory.getItemCount();
    }

    public String getName() {
        return name;
    }

    public int getHitPoint() {
        return hitPoint;
    }

    public int getMaxHitPoint() {
        return maxHitPoint;
    }

    public int getExtraHitPoint() {
        return extraHitPoint;
    }

    public int getBaseAttackDamage() {
        return baseAttackDamage;
    }

    public int getSlotId() {
        return this.slotId;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("玩家名不能为空");
        }
        if (name.length() > 40) {
            throw new IllegalArgumentException("玩家名过长");
        }
        this.name = name;
    }

    public void setHitPoint(int hitPoint) {
        if (hitPoint < 1 || hitPoint > 5000) {
            throw new IllegalArgumentException("玩家属性体力不在给定范围内[1,5000]");
        }
        this.hitPoint = hitPoint;
    }

    public void setMaxHitPoint(int maxHitPoint) {
        if (maxHitPoint < 1 || maxHitPoint > 5000) {
            throw new IllegalArgumentException("玩家最大体力不在给定范围内[1,5000]");
        }
        this.maxHitPoint = maxHitPoint;
    }

    public void setExtraHitPoint(int extraHitPoint) {
        if (extraHitPoint < 0 || extraHitPoint > 5000) {
            throw new IllegalArgumentException("玩家附加体力不在给定范围内[0,5000]");
        }
        this.extraHitPoint = extraHitPoint;
    }

    public void setBaseAttackDamage(int baseAttackDamage) {
        if (baseAttackDamage < 1 || baseAttackDamage > 200000) {
            throw new IllegalArgumentException("玩家基础攻击不在给定范围内[1,200000]");
        }
        this.baseAttackDamage = baseAttackDamage;
    }

    public void setSlotId(int slotId) {
        if (slotId < 0 || slotId > 8) {
            throw new IllegalArgumentException("玩家主槽位不在给定范围内[0,8]");
        }
        this.slotId = slotId;
    }

    public void swapSlots(int slotA, int slotB) {
        inventory.swap(slotA, slotB);
    }

    public void equipItem(Item item, int equipSlot) {
        inventory.equip(item, equipSlot);
    }

    public Item getMainHandItem() {
        return inventory.getItem(slotId);
    }

    public int getMainHandDamage() {
        Item item = getMainHandItem();
        if (item instanceof Sword) {
            Sword sword = (Sword) item;
            return sword.getEquipmentValue();
        }
        return 0;
    }

    public int getArmorValue() {
        int count = 0;
        for (int i = Inventory.HELMET_SLOT;i < Inventory.TOTAL_SLOTS;i++) {
            Item item = inventory.getItem(i);
            if (item instanceof Equipment) {
                Equipment equipment = (Equipment) item;
                count += equipment.getEquipmentValue();
            }
        }
        return count;
    }

    public void consumeMainHandDurability(int amount) {
        inventory.consumeDurabilityAtSlot(slotId, amount);
    }

    public void consumeArmorDurability(int amount) {
        inventory.consumeDurabilityAtSlot(Inventory.HELMET_SLOT, amount);
        inventory.consumeDurabilityAtSlot(Inventory.CHESTPLATE_SLOT, amount);
        inventory.consumeDurabilityAtSlot(Inventory.LEGGINGS_SLOT, amount);
        inventory.consumeDurabilityAtSlot(Inventory.BOOTS_SLOT, amount);
    }

    public String getInfo() {
        if (isDead()) {
            return name + " dead 0/" + maxHitPoint 
                    + " +" + extraHitPoint 
                    + " baseAtk=" + baseAttackDamage 
                    + " with 0 item(s) with 0 type(s)";
        } else {
            return name + " alive " + hitPoint + "/" + maxHitPoint 
                    + " +" + extraHitPoint 
                    + " baseAtk=" + baseAttackDamage 
                    + " with " + getItemCount() + " item(s) with " 
                    + inventory.getTypeCount() + " type(s)";
        }
    }

    public boolean isDead() {
        return hitPoint <= 0;
    }
}
