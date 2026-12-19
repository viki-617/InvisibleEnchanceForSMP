# Invisible Armor Enchantment

Minecraft Java Edition **26.4** 的 Fabric 模组。

## 功能

- 添加一个数据驱动的附魔：`invisible_armor:invisibility`（显示名“隐身”），只能附在盔甲上，最高 1 级。
- 只要**穿在身上的四件盔甲**里任意一件带这个附魔，就给玩家应用原版**隐身（Invisibility）**效果。
- 同时隐藏**带附魔的那些盔甲**的装备渲染：
  - 服务端过滤装备数据包，原版客户端也能看到效果。
  - 没装客户端 mod 的观察者：看到的是**原版整体隐身**（头、身体、四肢都不显示），带附魔的盔甲被隐藏；未附魔的盔甲仍可见。
  - 装了同一个 jar 的客户端：通过 Fabric Mod Protocol 自动识别，服务端会把带附魔的盔甲状态单独同步过去；客户端改用**部位隐藏**逻辑：
    - 附魔头盔 → **头**隐藏
    - 附魔胸甲 → **躯干 + 双臂**隐藏
    - 附魔护腿 → **双腿**隐藏
    - 附魔靴子 → 只隐藏靴子物品，**腿不隐藏**
    - 其余身体部位、其余未附魔盔甲保持原样。
- 客户端安装后，只会对“穿着带附魔盔甲”的玩家覆盖整体隐身外观；如果该玩家同时有更长/更强的隐身效果（例如隐身药水），客户端仍保留整体隐身。
- 不会隐藏未带附魔的盔甲；手持物、披风、肩上的鹦鹉等附件目前也不额外隐藏。
- 不会影响盔甲值、耐久、实际附魔效果。
- 目前只处理**穿在身上的盔甲**；拿在手里或放在背包里的附魔盔甲不会触发效果。

## 获取附魔书

- 管理员命令：`/invisiblearmor`（需要管理员权限）。
- 原版 `/give`：
  ```mcfunction
  /give @s minecraft:enchanted_book[minecraft:stored_enchantments={"invisible_armor:invisibility":1}]
  ```
- 它**不会**出现在附魔台、图书管理员交易、随机战利品、钓鱼，或怪物/村民装备的随机附魔里；本模组故意不加入任何自然生成标签。
- 只能通过上面的指令、`/give` 或创造模式物品栏获得。

## 安装

客户端：

- 原版 26.4 客户端可以直接进服，看到整体隐身 + 隐藏附魔盔甲。
- 把同一个 jar 也放进客户端 `mods/`（需要 Fabric Loader 和 Fabric API）。这时对**所有看到的玩家**改用上面的部位隐藏逻辑，包括你自己；没有安装的客户端仍然看到整体隐身。

## 构建

需要 **JDK 25**。在命令行运行前确认 `JAVA_HOME` 或 `PATH` 指向 JDK 25；IDEA 里在 Gradle 设置中把 **Gradle JDK** 选为 25。

注意：Loom 1.19.7 本身要求 Gradle 运行在 Java 25 上；JDK 21 会直接报 `Dependency requires at least JVM runtime version 25`。

```powershell
.\gradlew.bat build
```

产物：`build/libs/invisible_armor-1.0.0.jar`。

IDEA 导入：

1. 以 Gradle 项目打开本目录。
2. Gradle JDK 选择 JDK 25（例如 Microsoft OpenJDK 25 或 Eclipse Temurin 25）。
3. Gradle 版本由仓库里的 wrapper 固定为 9.8.2；Loom 固定为 1.19.7。

## 已知行为

- 隐身效果没有粒子和 HUD 图标。
- 模组用短时长的隐身效果（10 tick）循环刷新，并在刷新前检查当前效果；不会覆盖已有的更长隐身药水效果。
- 服务端只隐藏带附魔的盔甲。若只附魔一件，原版客户端看到玩家身体整体隐身，但其余未附魔的盔甲仍会显示。
- 客户端安装 mod 时，服务端会额外同步带附魔盔甲的数据，让客户端按部位渲染；同步使用 Fabric API 的 Mod Protocol，不强制客户端安装，原版客户端仍可进服。
