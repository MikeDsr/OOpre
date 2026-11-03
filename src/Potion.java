public abstract class Potion extends Item implements Usable {
    private int amplifier;

    public Potion(String itemId,int amplifier) {
        super(itemId);
        setAmplifier(amplifier);
    }

    public int getAmplifier() {
        return amplifier;
    }

    public void setAmplifier(int amplifier) {
        if (amplifier < 1 || amplifier > 5000) {
            throw new IllegalArgumentException("药水效果等级不在给定范围内[1,5000]");
        }
        this.amplifier = amplifier;
    }
}
