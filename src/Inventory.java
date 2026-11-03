import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

public class Inventory {
    public static final int NORMAL_SLOT_COUNT = 36;
    public static final int HELMET_SLOT = 36;
    public static final int CHESTPLATE_SLOT = 37;
    public static final int LEGGINGS_SLOT = 38;
    public static final int BOOTS_SLOT = 39;
    public static final int TOTAL_SLOTS = 40;

    private ArrayList<Item> slots = new ArrayList<>();
    private HashMap<String, Integer> idToSlot = new HashMap<>();

    public Inventory() {
        for (int i = 0;i < TOTAL_SLOTS;i++) {
            slots.add(null);
        }
    }

    public int addItem(Item item) {
        for (int i = 0;i < NORMAL_SLOT_COUNT;i++) {
            if (slots.get(i) == null) {
                slots.set(i,item);
                idToSlot.put(item.getId(),i);
                return i;
            }
        }
        return -1;
    }

    public Item findItem(String itemId) {
        Integer slot = idToSlot.get(itemId);
        if (slot != null) {
            return slots.get(slot);
        }
        return null;
    }

    public Item removeItem(String itemId) {
        Integer slot = idToSlot.get(itemId);
        if (slot == null) {
            return null;
        }
        Item removed = slots.get(slot);
        slots.set(slot, null);
        idToSlot.remove(itemId);
        return removed;
    }

    public Item getItem(int slot) {
        return slots.get(slot);
    }

    public void swap(int slotA, int slotB) {
        if (slotA == slotB) {
            return;
        }
        Item itemA = slots.get(slotA);
        Item itemB = slots.get(slotB);
        if (itemA == null && itemB == null) {
            return;
        }

        slots.set(slotA, itemB);
        slots.set(slotB, itemA);

        if (itemA != null) {
            idToSlot.put(itemA.getId(), slotB);
        }
        if (itemB != null) {
            idToSlot.put(itemB.getId(), slotA);
        }
    }

    public void equip(Item item, int equipSlot) {
        Integer current = idToSlot.get(item.getId());
        if (current == null) {
            return;
        }
        swap(current, equipSlot);
    }

    public int getItemCount() {
        int count = 0;
        for (Item item : slots) {
            if (item != null) {
                count++;
            }
        }
        return count;
    }

    public int getTypeCount() {
        HashSet<String> types = new HashSet<>();
        for (Item item : slots) {
            if (item != null) {
                types.add(item.getType());
            }
        }
        return types.size();
    }

    public void consumeDurabilityAtSlot(int slot, int amount) {
        Item item = slots.get(slot);
        if (item instanceof Equipment) {
            Equipment eq = (Equipment) item;
            eq.consumeDurability(amount);
            if (eq.isBroken()) {
                removeItem(eq.getId());
            }
        }
    }

    public HealPotion getBestHealPotion() {
        HealPotion best = null;
        for (int i = 0; i < NORMAL_SLOT_COUNT; i++) {
            Item item = slots.get(i);
            if (item instanceof HealPotion) {
                HealPotion potion = (HealPotion) item;
                if (best == null) {
                    best = potion;
                } else {
                    if (potion.getAmplifier() > best.getAmplifier()) {
                        best = potion;
                    }
                    //第二关键字：槽位编号更小
                    //从前往后遍历，如果 amplifier 相等，前面遇到的槽位一定更小，故直接保留best
                }
            }
        }
        return best;
    }

    public AbsorptionPotion getBestAbsorptionPotion() {
        AbsorptionPotion best = null;
        for (int i = 0; i < NORMAL_SLOT_COUNT; i++) {
            Item item = slots.get(i);
            if (item instanceof AbsorptionPotion) {
                AbsorptionPotion potion = (AbsorptionPotion) item;
                if (best == null || potion.getAmplifier() > best.getAmplifier()) {
                    best = potion;
                }
            }
        }
        return best;
    }

    public void clear() {
        for (int i = 0; i < TOTAL_SLOTS; i++) {
            slots.set(i, null);
        }
        idToSlot.clear();
    }
}
