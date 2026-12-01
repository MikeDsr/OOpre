# OOpre 
——北航2026年面向对象先导课作业

## 作业形式
2026年北航面向对象先导课由七次课下作业和一次课上纸质测试组成，其中课下作业部分第一次和第四次是java代码bug修复，其他均为一个小游戏项目的迭代开发。

## 可视化游戏
以最终版作业代码为游戏引擎，制作的回合制小游戏，支持对局、联机
https://mikedsr.github.io/OOpre_Game/

## 仓库导览
本仓库包含README，LICENSE，以及src和test，其中src是MikeDsr的项目源码文件，test是junit测试文件。项目树结构如下：
```text
OOpre/
├── src/
│   ├── MainClass.java
│   ├── GameSystem.java
│   ├── Lexer.java
│   ├── Parser.java
│   ├── Player.java
│   ├── Inventory.java
│   ├── Item.java
│   ├── Usable.java
│   ├── AidObserver.java
│   ├── Potion.java
│   ├── HealPotion.java
│   ├── AbsorptionPotion.java
│   ├── DamagePotion.java
│   ├── StrengthPotion.java
│   ├── Equipment.java
│   ├── Sword.java
│   ├── Helmet.java
│   ├── Chestplate.java
│   ├── Leggings.java
│   └── Boots.java
└── test/
    ├── GameSystemTest.java
    ├── PlayerTest.java
    ├── InventoryTest.java
    ├── ItemTest.java
    ├── PotionTest.java
    ├── EquipmentTest.java
    ├── AidTest.java
    ├── LexerTest.java
    └── ParserTest.java
```

## 最终完整题面

### 一、 游戏概述
这是一个基于 Java 面向对象思想构建的回合制、多玩家互动文字 RPG 游戏系统。系统包含完善的玩家状态管理、固定槽位的背包体系、多态伤害结算（物理与魔法）、以及基于有向图的事件驱动援助系统。

### 二、 玩家状态 (Player)
每个玩家拥有以下属性：
*   **`name`**：玩家名（不超过 40 字符）。
*   **`hitPoint` (当前体力) / `maxHitPoint` (最大体力)**：初始值区间 `[1, 5000]`。
*   **`extraHitPoint` (附加体力)**：护盾值，无上限，初始值区间 `[0, 5000]`。
*   **`baseAttackDamage` (基础攻击)**：初始值区间 `[1, 200000]`。
*   **`slotId` (主手槽位)**：表示玩家当前手持物品的快捷栏编号，取值 `[0, 8]`，初始为 `0`。
*   **`subscribingPlayers` (关注列表)**：包含且只包含正在关注的玩家集合。
*   **背包 (Inventory)**：玩家拥有 40 个槽位（详见下文）。

**生存与死亡**：
*   当 `hitPoint` 降至 `0` 时，玩家死亡，不再存活。
*   玩家死亡时，**立刻失去背包中的所有物品**，其**关注集合立刻清空**，且所有关注他的玩家也会将他从自己的关注集合中移除。

### 三、 背包与物品系统 (Inventory & Items)

#### 1. 背包结构
背包包含 40 个固定槽位：
*   **快捷栏**：编号 `[0, 8]`
*   **背包栏**：编号 `[9, 35]`
*   **装备栏**：头盔栏(36)、胸甲栏(37)、护腿栏(38)、靴子栏(39)。
*   **主手物品**：指当前 `slotId` 对应槽位上的物品，可能为空。

#### 2. 物品通用规则
*   所有物品具有 `ID`（全局唯一）和 `类型`。
*   **获得物品**：只会放入 `[0, 35]` 的空槽位中。若 36 个格子全满，则无法获得。
*   **交换物品**：若 `i == j` 或两槽皆空则无操作；若一空一非空，则移动；若两非空，则交换。
*   **耐久度**：若物品耐久度被消耗至不高于 `0`，该物品立刻消失，玩家失去它。

#### 3. 物品分类
**药水 (Potion)**（均实现 `Usable` 接口，使用后消耗）：
*   **`HealPotion`**：增加 `amplifier` 点当前体力，不能超过最大体力。
*   **`AbsorptionPotion`**：增加 `amplifier` 点附加体力（无上限）。
*   **`DamagePotion`**：对目标造成 `amplifier` 点魔法伤害。
*   **`StrengthPotion`**：增加 `amplifier` 点基础攻击。

**装备 (Equipment)**（具有 `durability` 耐久度和 `equipmentValue` 主属性值）：
*   **`Helmet` / `Chestplate` / `Leggings` / `Boots`**：实现 `Usable`。使用时，将自身与目标玩家对应的装备栏进行交换。
*   **`Sword`**：不可使用。物理攻击时，若主手持有剑，提供 `equipmentValue` 点额外伤害（记为 \(d\)）。

### 四、 战斗与伤害结算 (Combat & Damage)

#### 1. 造成伤害
当玩家受到 `damage` 点伤害时，**先扣除附加体力，再扣除当前体力**。当前体力扣至 `0` 即死亡，不会扣成负数。

#### 2. 物理攻击
玩家可对另一名存活玩家发动物理攻击（不能打自己）。

**伤害公式**：
$$D = \lceil (a + d) \cdot \min(1, 1 - \min(0.8, \max(0.008v, 0.04v - 0.02d))) \rceil$$
*   \(a\)：攻击者的 `baseAttackDamage`。
*   \(d\)：攻击者主手物品提供的增伤（若主手是剑则为剑的属性值，否则为 0）。
*   \(v\)：被攻击者四个装备栏的护甲值（主属性）之和。

**耐久度扣除**：
攻击结算后，即使 \(D\) 大于目标剩余总血量，也需按 \(D\) 点扣除耐久：
1. 攻击者主手物品若有耐久度，扣除 \(D\) 点。
2. 被攻击者四个装备栏若有护甲，每件分别扣除 \(D\) 点。

#### 3. 魔法攻击
只有 `DamagePotion` 能造成魔法伤害。伤害值和施法者的基础攻击力、目标护甲均无关。

### 五、 社交与援助系统 (Social & Aid)

#### 1. 关注关系
*   关注关系是一个**有向图**。若 A 关注 B，记为 \(A \to B\)。
*   援助具有传递性：玩家总是可以援助自己；若存在关注链 \(A \to \dots \to B\)，则 A 能够援助 B。

#### 2. 援助触发 (半血事件)
当玩家 A 受到伤害，体力发生变化后，**若满足以下所有条件**，触发全服广播援助：
1. A 仍然存活（新体力 `> 0`）。
2. 旧体力 `> maxHitPoint / 2`。
3. 新体力 `<= maxHitPoint / 2`。

#### 3. 援助执行顺序与规则
当触发援助事件时，所有能够援助 A 的玩家，**严格按照玩家添加顺序**依次尝试：
*   若 A 当前体力未满，且援助者有 `HealPotion`，使用 `amplifier` 最大的（若同级，使用槽位最靠前的）。
*   否则，若援助者有 `AbsorptionPotion`，使用 `amplifier` 最大的（若同级，使用槽位最靠前的）。
*   否则，不援助。
*   每次援助结束立刻输出援助信息，且**实时更新** A 的状态供下一位援助者参考。药水使用后消耗。

### 六、 指令集 (Commands)
第一行为指令总数 \(n\)。之后每行一条指令。

| 指令格式 | 规则说明 | 输出要求 |
| :--- | :--- | :--- |
| `add_player {name} {hp} {maxHp} {extraHp} {atk}` | 创建玩家，顺序即添加顺序 | 无 |
| `add_potion {name} {itemId} {type} {amp}` | 给玩家添加药水 | 成功输出槽位编号，满包输出 `{name} failed to get item {itemId} because they have a full inventory` |
| `add_equipment {name} {id} {type} {value} {dur}` | 给玩家添加装备 | 同上 |
| `remove_item {name} {itemId}` | 删除玩家背包内的特定物品 | 输出 `{剩余物品数量} {被删物品类型}` |
| `use_item {name} {targetName}` | 玩家对目标使用主手物品 | 成功则输出目标基本信息；若主手为空输出 `{name} has nothing on hand`；不可用输出 `{name} failed to use {itemId} to {targetName} because it is not Usable`。若触发援助，先输出援助信息再输出目标信息。 |
| `attack {attacker} {target}` | 物理攻击 | 若触发援助，先输出援助信息；最后输出目标信息。 |
| `change_slot {name} {slotId}` | 改变主手槽位编号 | 无 |
| `swap {name} {slotA} {slotB}` | 交换背包 0~35 槽位 | 无 |
| `query {name}` | 查询玩家状态 | 输出玩家基本信息 |
| `add_subscribe {A} {B}` | A 关注 B | 输出 `{A} is now subscribing {B} with {A的关注数} subscribing players` |
| `remove_subscribe {A} {B}` | A 取关 B | 输出 `{A} is now not subscribing {B} with {A的关注数} subscribing players` |
| `load_subscribe {structure}` | 批量加载关注图 | 无 |

**注意**：凡要求“存活”的指令，若玩家死亡，输出 `{name} is dead!` 且不产生任何效果。涉及多人的指令，优先输出参数靠前者的死亡信息。

### 七、 load_subscribe 的文法规则
允许利用树形结构批量导入关系，例如 `A(B,C(D))` 表示 A 关注 B, C；C 关注 D。
*   结构必定有效且不重复添加。
*   结构中的玩家必然存在且存活。
*   括号与逗号间允许存在任意空白字符。
*   **文法定义**：
    *   `<结构> → <玩家>`
    *   `<玩家> → 标识符 [ '(' <被关注者> ')' ]`
    *   `<被关注者> → <玩家> { ',' <玩家> }`

### 八、 玩家基本信息格式
*   **存活**：`{name} alive {hitPoint}/{maxHitPoint} +{extraHitPoint} baseAtk={baseAttackDamage} with {itemCount} item(s) with {itemTypes} type(s)`
*   **死亡**：`{name} dead 0/{maxHitPoint} +{extraHitPoint} baseAtk={baseAttackDamage} with 0 item(s) with 0 type(s)`
*   **援助信息**：`{targetName} ({hitPoint}/{maxHitPoint} +{extraHitPoint}) was helped by {helperName} using "{itemId}" with item type {itemType}`

*(注意：`itemTypes` 指不同的具体物品类型数，上限为 9，死亡后清空。)*

### 九、 数据约束
*   玩家名、物品 ID 仅含字母数字下划线，长度 \(\le 40\)。
*   所有新增/修改的实体在操作执行时 ID 全局唯一。
*   指令涉及的除 `add_player` 外的玩家必然已存在。
*   `change_slot` 取值 `[0, 8]`；`swap` 取值 `[0, 35]`。

---

## 设计模式与核心算法总结

在本次面向对象课程（OOPre）的迭代中，我们经历了从简单的业务逻辑堆砌，到利用经典设计模式和算法优化架构的演进过程。以下是对三大核心知识点（工厂模式、观察者模式、递归下降）的深度总结，以及它们在游戏系统中的应用体现。

### 一、 工厂模式 (Factory Pattern)

#### 1. 核心概念
工厂模式是一种**创建型设计模式**。它的核心思想是**将对象的“创建”与“使用”分离**。客户端不需要知道具体要实例化哪个类，只需要告诉工厂“我需要什么”，工厂就会返回对应的对象。

#### 2. 在本项目中的应用
在 `GameSystem` 处理 `add_potion` 和 `add_equipment` 指令时，我们需要根据输入的字符串（如 `"HealPotion"`、`"Sword"`）来创建具体的子类对象。

```java
// 简单工厂的体现（位于 GameSystem 中）
Potion potion;
switch (potionType) {
    case "HealPotion":
        potion = new HealPotion(itemId, amplifier);
        break;
    case "AbsorptionPotion":
        potion = new AbsorptionPotion(itemId, amplifier);
        break;
    // ...
}
player.addItem(potion);
```

#### 3. 为什么使用它？
*   **解耦**：业务代码不需要到处写 `new HealPotion()`，而是统一在一个地方集中管理对象的创建。
*   **面向接口编程**：工厂返回的是父类（`Item` 或 `Potion`），后续玩家使用 `player.addItem()` 时，系统完全不需要关心它具体是什么药水，直接存入多态容器中。

---

### 二、 观察者模式 (Observer Pattern)

#### 1. 核心概念
观察者模式是一种**行为型设计模式**。它定义了一种一对多的依赖关系，当一个对象（被观察者/Subject）的状态发生改变时，所有依赖它的对象（观察者/Observer）都会收到通知并自动更新。

#### 2. 在本项目中的应用与变体
项目中的**半血援助系统**完美契合观察者模式。当玩家血量跨越半数（触发事件）时，需要通知所有能够援助他的玩家。
由于关注关系是复杂的**有向图**，且援助需要**按照玩家添加顺序**执行，我们采用了**“事件总线（Event Bus）广播”**的变体：

*   **观察者接口**：`AidObserver`，声明 `onAidEvent(Player target)` 方法。
*   **具体观察者**：`Player` 实现该接口，包含具体的援助逻辑（找药、吃药）。
*   **事件中心**：`GameSystem` 维护全服玩家列表（天然保证顺序），并充当广播塔。

```java
// 事件广播（位于 GameSystem 中）
public void triggerAidEvent(Player target) {
    for (Player player : playerList) { // 天然满足添加顺序
        player.onAidEvent(target);     // 通知每个玩家（观察者）
    }
}

// 响应逻辑（位于 Player 中）
@Override
public void onAidEvent(Player target) {
    if (!canHelp(target)) return; // 基于图可达性判断
    // 寻找最佳药水并实施援助...
}
```

#### 3. 为什么使用它？
*   **解耦被观察者**：受伤的玩家不需要知道是谁在关注他，也不需要维护复杂的粉丝列表。
*   **解耦事件处理**：完美避开了原版观察者模式在面对图结构时的“反向查找”噩梦，同时天然满足了题目严苛的顺序要求。

---

### 三、 递归下降 (Recursive Descent)

#### 1. 核心概念
递归下降是一种**自顶向下的语法分析方法**，常用于编译原理中。其本质思想是：**将文法规则直接翻译成代码。**
*   每个非终结符（如 `<表达式>`）对应一个独立的方法。
*   规则中的选择（`|`）对应代码的 `if` 或 `switch`。
*   规则中的重复（`{}`）对应代码的 `while` 循环。
*   规则中的嵌套调用对应方法内的**递归**。

#### 2. 在本项目中的应用
项目最后的 `load_subscribe` 指令需要解析复杂的嵌套关注关系（如 `A(B,C(D))`）。我们通过 `Lexer`（词法）和 `Parser`（语法）两阶段完成。

*   **词法分析 (Lexer)**：负责将字符串拆解成一个个 Token（标识符、`(`、`)`、`,`），并过滤空格。
*   **语法分析 (Parser)**：根据文法定义，利用流式读取（`peek` 和 `next`）逐层下降。

```java
// Parser 中的核心递归下降逻辑
private void parsePlayer(Player parent) {
    String name = lexer.peek();          // 1. 获取当前玩家名
    Player current = system.findPlayer(name);
    if (parent != null) {
        parent.addSubscriber(current);   // 2. 建立父子(关注)关系
    }
    lexer.next();                        // 3. 吃掉玩家名

    if ("(".equals(lexer.peek())) {      // 4. 检查是否有子节点
        lexer.next();                    // 吃掉左括号
        parsePlayer(current);            // 递归解析第一个孩子
        
        while (",".equals(lexer.peek())) { // 循环解析后续孩子
            lexer.next();                // 吃掉逗号
            parsePlayer(current);
        }
        lexer.next();                    // 吃掉右括号，退出当前层
    }
}
```

#### 3. 为什么使用它？
*   **高度模块化**：将复杂的字符串解析拆解为独立的函数，代码可读性极强。
*   **结构清晰**：解析代码与文法定义一一对应，改文法只需改对应的方法（如改优先级或扩展新语法）。
*   **不用建树**：对于这种只需提取关系（图）而不需要计算或修改AST（抽象语法树）的场景，流式递归下降极为轻量和高效。