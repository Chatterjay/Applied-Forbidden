# Applied Forbidden

**Applied Forbidden** 是一个 NeoForge 1.21.1 模组，将 [Applied Energistics 2](https://github.com/AppliedEnergistics/Applied-Energistics-2) 的网络自动化能力与 [Forbidden Arcanus](https://www.curseforge.com/minecraft/mc-mods/forbidden-arcanus) 的魔法机器深度整合。

让禁忌魔法的锻炉与基座接入 ME 网络，实现自动化仪式、资源管理与结构建造。

---

## 特性

### 自动化基座 (Automated Pedestal)
- 接入 AE2 网络，作为 ME 存储对外接口
- 自动从网络提取/存入物品
- 可配置通道占用与扫描频率

### 应用锻炉 (Applied Forge) — 5 个等级
每个等级解锁更多自动化能力：

| 等级 | 特性 |
|------|------|
| **Tier 1** | AE2 网络连接，基础存储暴露 |
| **Tier 2** | 仪式产物自动输出到 AE 网络 |
| **Tier 3** | 材料充足时自动触发仪式 |
| **Tier 4** | 精华消耗缩减（默认 25%） |
| **Tier 5** | 精华返还缓存 + 全 AE2 合成处理器支持 |

其他特性：
- **时间加速** — 仪式速度随等级提升（Tier 5 可达 2 倍速）
- **精华返还** — 仪式结束后按比例返回精华到缓存池，自动回充
- **升级系统** — 在机器内放入指定物品与精华即可升级
- **数据持久化** — 破坏后保留精华数据（可配置）

### 结构自动建造 (Structure Auto-Builder)
- 使用 **木棍 + 无线终端** 右键触发方块自动建造预设结构
- 结构蓝图以 JSON 格式配置（`config/applied_forbidden/structures.json`）
- 支持自定义触发方块与锚点偏移
- 优先从 AE 网络取物，兜底使用玩家背包
- 创造模式不消耗物品
- `/reload` 热加载蓝图配置

### 锻炉控制器 (Forge Controller)
- AE2 风格附着方块，用于装饰与网络标注

### 集成支持
| 模组 | 支持内容 |
|------|----------|
| **AE2** | 核心网络集成，ME 存储、频道、合成 |
| **EMI / JEI** | 锻炉仪式配方查看 |
| **Jade / WTHIT** | 方块信息显示（网络状态、物品、电力） |
| **Curios** | 无线终端饰品槽佩戴支持 |
| **KubeJS** | 自定义事件与全局 API（见下文） |

---

## 方块与物品

| 名称 | 描述 |
|------|------|
| Automated Pedestal | 自动化基座，AE 网络物品接口 |
| Applied Forge (Tier 1-5) | 应用锻炉，5 个等级 |
| Forge Controller | 锻炉控制器，装饰/标注 |
| Forge Catalyst Placeholder | 催化剂占位符（开发用） |
| Arcane Monitor | 右击锻炉查看详细状态信息 |
| Debug Fill Block | 开发调试方块（填充精华） |

---

## 使用方法

### 快速开始
1. 放置 **Automated Pedestal** 并接入 AE2 网络
2. 放置 **Applied Forge** 并接入同一网络
3. 在基座上放入仪式材料
4. （Tier 3+）锻炉会自动检测并触发仪式

### 升级锻炉
在锻炉主物品槽放入指定升级材料：
- Tier 1→2：`arcane_crystal_dust` + 500 元灵/10 灵魂/6000 血
- Tier 2→3：`dark_matter` + 1000 元灵/50 灵魂/9000 血
- Tier 3→4：`enchanted_soul` + 2000 元灵/100 灵魂/12000 血
- Tier 4→5：`aquatic_dragon_scale` + 5000 元灵/500 灵魂/20000 血

### 自动建造结构
1. 背包里带一个 **无线终端**（支持 Curios 饰品槽）
2. 手持 **木棍** 右键点击蓝图配置的触发方块
3. 结构会自动从 AE 网络提取方块建造

---

## 配置

主配置文件：`config/applied_forbidden.toml`

```toml
[pedestal]
enabled = true          # 启用 AE2 集成
channel_usage = 1       # 通道占用 (1-8)
scan_interval = 80      # 扫描间隔/刻 (20=1秒)

[forge]
enabled = true          # 启用 AE2 集成
channel_usage = 1       # 通道占用
auto_trigger_enabled = true  # 自动触发仪式（Tier 3+）

[time_reduction]
enabled = true
multipliers = [1.0, 0.95, 0.85, 0.70, 0.50]

[consumption_reduction]
enabled = true
rate = 0.25
apply_from_level = 4

[regeneration]
enabled = true
ritual_return_rate = 0.1   # 返还比例 (10%)
max_cache_per_resource = 5000

[persistence]
preserve_forge_data = true  # 破坏后保留精华数据
```

结构蓝图：`config/applied_forbidden/structures.json`

每项结构支持：
- `trigger` — 点击触发此结构的方块列表
- `anchor` — 自定义锚点偏移 `[x, y, z]`
- 支持 `/reload` 热加载

---

## KubeJS 集成

### 监听事件

```js
// 仪式开始（可取消）
onEvent('applied_forbidden.ritualStart', event => {
    console.log('仪式开始: ' + event.getPos());
    if (event.getForgeTier() < 3) event.cancel();
});

// 仪式完成
onEvent('applied_forbidden.ritualComplete', event => {
    console.log('产物: ' + event.getResult());
    console.log('消耗精华: ' + event.getConsumedEssences());
});

// 锻炉升级（可取消）
onEvent('applied_forbidden.forgeUpgrade', event => {
    console.log('升级: ' + event.getCurrentTier());
});

// 基座物品变化
onEvent('applied_forbidden.pedestalItemChanged', event => {
    console.log('基座: ' + event.getOldItem() + ' → ' + event.getNewItem());
});
```

### 全局 API

```js
// 查询锻炉
const forge = AppliedForbiddenAPI.getForgeAt(level, pos);
if (forge) {
    console.log('等级: ' + forge.getForgeTier());
    console.log('精华: ' + forge.getEssence('AUREAL'));
    forge.setEssence('AUREAL', 1000);
}

// 查询基座
const pedestal = AppliedForbiddenAPI.getPedestalAt(level, pos);
if (pedestal) {
    console.log('物品: ' + pedestal.getStoredItem());
}
```

---

## 对模组开发者的 API

依赖 `api/` 包即可，无需 KubeJS：

```java
// 通过 BlockEntity 获取接口
if (blockEntity instanceof IAppliedForge forge) {
    int tier = forge.getForgeTier();
    int aureal = forge.getEssence(EssenceType.AUREAL);
    forge.setEssence(EssenceType.AUREAL, 500);
}

// 监听事件
NeoForge.EVENT_BUS.register(new Object() {
    @SubscribeEvent
    void onRitualStart(ForgeEvents.RitualStartingEvent event) {
        if (event.getForgeLevel() < 3) {
            event.setCanceled(true);
        }
    }
});
```

---

## 依赖

| 依赖 | 必需 | 说明 |
|------|------|------|
| NeoForge 21.1.230+ | 是 | |
| Applied Energistics 2 19.0.24+ | 是 | |
| Forbidden Arcanus 2.6.1+ | 是 | |
| Valhelsia Core 1.1.5+ | 是 | |
| Curios 9.5.1+ | 否 | 无线终端饰品槽 |
| EMI 1.1.23+ | 否 | 配方查看器 |
| JEI | 否 | 催化剂配方注册 |
| KubeJS 2101.7.2+ | 否 | 脚本自定义 |

---

## 构建

```bash
./gradlew build
./gradlew runClient  # 启动游戏
```

---

## 许可

MIT
