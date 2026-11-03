import java.util.Scanner;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

public class GameSystem {
    private ArrayList<Player> playerList = new ArrayList<>();

    public void run() {
        Scanner scanner = new Scanner(System.in);
        int n = Integer.parseInt(scanner.nextLine().trim());

        for (int i = 0; i < n; i++) {
            execute(scanner.nextLine());
        }
        scanner.close();
    }

    public void execute(String line) {
        String[] tokens = line.trim().split("\\s+");
        String type = tokens[0];

        switch (type) {
            case "add_player":
                addPlayer(tokens[1],Integer.parseInt(tokens[2]),
                          Integer.parseInt(tokens[3]),
                          Integer.parseInt(tokens[4]),
                          Integer.parseInt(tokens[5]));
                break;
            case "add_potion":
                addPotion(tokens[1],tokens[2],tokens[3],
                          Integer.parseInt(tokens[4]));
                break;
            case "add_equipment":
                addEquipment(tokens[1],tokens[2],tokens[3],
                             Integer.parseInt(tokens[4])
                            ,Integer.parseInt(tokens[5]));
                break;
            case "remove_item":
                removeItem(tokens[1],tokens[2]);
                break;
            case "use_item":
                useItem(tokens[1],tokens[2]);
                break;
            case "query":
                Player player = findPlayer(tokens[1]);
                System.out.println(player.getInfo());
                break;
            case "change_slot":
                changeSlot(tokens[1],Integer.parseInt(tokens[2]));
                break;
            case "attack":
                attack(tokens[1],tokens[2]);
                break;
            case "swap":
                swapSlots(tokens[1],Integer.parseInt(tokens[2]),Integer.parseInt(tokens[3]));
                break;
            case "add_subscribe":
                addSubscribe(tokens[1],tokens[2]);
                break;
            case "remove_subscribe":
                removeSubscribe(tokens[1],tokens[2]);
                break;
            case "load_subscribe":
                String structure = line.substring(tokens[0].length()).trim();
                loadSubscribe(structure);
                break;
            default:
                // 未知指令，忽略或报错
                break;
        }
    }

    public void triggerAidEvent(Player target) {
        HashMap<Player, ArrayList<Player>> reverse = new HashMap<>();
        for (Player player : playerList) {
            for (Player sub : player.getSubscribingPlayers()) {
                reverse.computeIfAbsent(sub, k -> new ArrayList<>()).add(player);
            }
        }
        HashSet<Player> helpers = new HashSet<>();
        ArrayDeque<Player> queue = new ArrayDeque<>();
        helpers.add(target);
        queue.add(target);
        while (!queue.isEmpty()) {
            Player cur = queue.poll();
            for (Player from : reverse.getOrDefault(cur, new ArrayList<>())) {
                if (helpers.add(from)) {
                    queue.add(from);
                }
            }
        }
        for (Player player : playerList) {
            if (helpers.contains(player)) {
                player.aid(target);
            }
        }
    }

    public Player findPlayer(String name) {
        for (Player player : playerList) {
            if (player.getName().equals(name)) {
                return player;
            }
        }
        return null;
    }

    private void addPlayer(String name,int hitPoint,int maxHitPoint,
                           int extraHitPoint,int baseAttackDamage) {
        Player player = new Player(name,hitPoint,maxHitPoint,extraHitPoint,baseAttackDamage);
        playerList.add(player);
    }

    private void addPotion(String name,String itemId,String potionType,int amplifier) {
        Player player = findPlayer(name);
        if (player == null || player.isDead()) {
            if (player != null && player.isDead()) {
                System.out.println(name + " is dead!");
            }
            return;
        }
        Potion potion;
        switch (potionType) {
            case "HealPotion":
                potion = new HealPotion(itemId,amplifier);
                break;
            case "AbsorptionPotion":
                potion = new AbsorptionPotion(itemId,amplifier);
                break;
            case "DamagePotion":
                potion = new DamagePotion(itemId,amplifier);
                break;
            case "StrengthPotion":
                potion = new StrengthPotion(itemId,amplifier);
                break;
            default:
                throw new IllegalArgumentException("Unknown potion type: " + potionType);
        }

        int slot = player.addItem(potion);
        if (slot >= 0) {
            System.out.println(slot);
        } else {
            System.out.println(name + " failed to get item " + itemId 
                    + " because they have a full inventory");
        }
    }

    private void addEquipment(String name,String itemId,String equipmentType,
                              int equipmentValue,int durability) {
        Player player = findPlayer(name);
        if (player == null || player.isDead()) {
            if (player != null && player.isDead()) {
                System.out.println(name + " is dead!");
            }
            return;
        }
        Equipment equipment;
        switch (equipmentType) {
            case "Helmet":
                equipment = new Helmet(itemId,durability,equipmentValue);
                break;
            case "Chestplate":
                equipment = new Chestplate(itemId,durability,equipmentValue);
                break;
            case "Leggings":
                equipment = new Leggings(itemId,durability,equipmentValue);
                break;
            case "Boots":
                equipment = new Boots(itemId,durability,equipmentValue);
                break;
            case "Sword":
                equipment = new Sword(itemId,durability,equipmentValue);
                break;
            default:
                throw new IllegalArgumentException("Unknown equipment type: " + equipmentType);
        }

        int slot = player.addItem(equipment);
        if (slot >= 0) {
            System.out.println(slot);
        } else {
            System.out.println(name + " failed to get item " + itemId 
                    + " because they have a full inventory");
        }
    }

    private void removeItem(String name,String itemId) {
        Player player = findPlayer(name);
        if (player == null) {
            return;
        }
        
        if (player.isDead()) {
            System.out.println(name + " is dead!");
            return;
        }
        
        Item item = player.removeItem(itemId);
        if (item != null) {
            System.out.printf("%d %s\n", player.getItemCount(), item.getType());
        }
    }

    private void useItem(String userName,String targetName) {
        Player user = findPlayer(userName);
        Player target = findPlayer(targetName);
        if (user == null || target == null) {
            return;
        }

        if (user.isDead()) {
            System.out.println(userName + " is dead!");
            return;
        }
        if (target.isDead()) {
            System.out.println(targetName + " is dead!");
            return;
        }

        Item item = user.getMainHandItem();
    
        if (item == null) {
            System.out.println(userName + " has nothing on hand");
            return;
        }

        String itemId = item.getId();


        if (!(item instanceof Usable)) {
            System.out.println(userName + " failed to use " + itemId + " to "
                    + targetName + " because it is not Usable");
            return;
        }
        
        if (item instanceof DamagePotion) {
            int amount = ((DamagePotion) item).getAmplifier();
            boolean triggered = target.damage(amount);
            
            if (target.isDead()) {
                handleDeath(target);
            } else if (triggered) {
                triggerAidEvent(target);
            }
            
            user.removeItem(item.getId());  
        } else {
            Usable usable = (Usable) item;
            usable.use(target);
            if (item instanceof Potion) {
                user.removeItem(item.getId());
            }
        }

        System.out.println(target.getInfo());
    }

    private void changeSlot(String name,int slotId) {
        Player player = findPlayer(name);
        if (player == null) {
            return;
        }
        if (player.isDead()) {
            System.out.println(name + " is dead!");
            return;
        }
        player.setSlotId(slotId);
    }

    private void attack(String attackerName,String targetName) {
        Player attacker = findPlayer(attackerName);
        Player target = findPlayer(targetName);
        if (attacker == null || target == null) {
            return;
        }

        if (attacker.isDead()) {
            System.out.println(attackerName + " is dead!");
            return;
        }
        if (target.isDead()) {
            System.out.println(targetName + " is dead!");
            return;
        }

        int amount = attacker.attackDamage(target);

        attacker.consumeMainHandDurability(amount);
        target.consumeArmorDurability(amount);

        boolean trigger = target.damage(amount);
        if (target.isDead()) {
            handleDeath(target);
        } else if (trigger) {
            triggerAidEvent(target);
        }

        System.out.println(target.getInfo());
    }

    private void swapSlots(String name,int slotA,int slotB) {
        Player player = findPlayer(name);
        if (player == null) {
            return;
        }
        if (player.isDead()) {
            System.out.println(name + " is dead!");
            return;
        }
        player.swapSlots(slotA, slotB);
    }

    private void addSubscribe(String nameA,String nameB) {
        Player playerA = findPlayer(nameA);
        Player playerB = findPlayer(nameB);
        if (playerA == null || playerB == null) {
            return;
        }
        if (playerA.isDead()) {
            System.out.println(nameA + " is dead!");
            return;
        } else if (playerB.isDead()) {
            System.out.println(nameB + " is dead!");
            return;
        }

        playerA.addSubscriber(playerB);
        System.out.println(playerA.getName() + " is now subscribing " + playerB.getName()
                + " with " + playerA.getSubscribingCount() + " subscribing players");
    }

    private void removeSubscribe(String nameA,String nameB) {
        Player playerA = findPlayer(nameA);
        Player playerB = findPlayer(nameB);
        if (playerA == null || playerB == null) {
            return;
        }
        if (playerA.isDead()) {
            System.out.println(nameA + " is dead!");
            return;
        } else if (playerB.isDead()) {
            System.out.println(nameB + " is dead!");
            return;
        }

        playerA.removeSubscriber(playerB);
        System.out.println(playerA.getName() + " is now not subscribing " + playerB.getName()
                + " with " + playerA.getSubscribingCount() + " subscribing players");
    }

    private void loadSubscribe(String structure) {
        Lexer lexer = new Lexer(structure);
        Parser parser = new Parser(lexer, this);
        parser.parseStructure();
    }

    private void handleDeath(Player deadPlayer) {
        deadPlayer.clearSubscribeOnDeath();
        for (Player player : playerList) {
            player.removeSubscriber(deadPlayer);
        }
    }
}