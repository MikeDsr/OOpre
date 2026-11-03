public abstract class Item {
    private String id;

    public Item(String itemId) {
        setId(itemId);
    }

    public String getId() {
        return id;
    }

    public void setId(String itemId) {
        if (itemId == null || itemId.trim().isEmpty()) {
            throw new IllegalArgumentException("属性标识符不能为空");
        }
        if (itemId.length() > 40) {
            throw new IllegalArgumentException("属性标识符过长");
        }
        this.id = itemId;
    }

    public abstract String getType();
}
