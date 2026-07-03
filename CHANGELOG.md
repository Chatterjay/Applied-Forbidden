# Changelog

## 1.1.0 - 2026-05-29

### 新增
- 蓝图构筑棍（Ritual Placer）：新的自动建造触发器物品
- 蓝图构筑棍合成配方

### 变更
- 自动建造触发器由木棍改为蓝图构筑棍

## 1.0.1 - 2026-05-18

### 新增
- 方尖碑扫描：自动从附近的水晶奥术方尖碑获取元灵质
- 支持 /reload 热加载蓝图

### 变更
- 移除 EMI 配方查看器兼容
- 调整升级配方成本

## 1.0.0

### 初始化
- NeoForge 模组骨架搭建
- 自动化基座与锻炉的 AE2 网络集成
- 方块实体持久化（NBT 保存/恢复）
- 性能优化：可配置的扫描间隔与日志控制

### 锻炉 1-5 级系统
- 5 个等级的自动锻炉方块及对应模型
- 等级升级系统：消耗物品与精华升级
- 精华消耗缩减（Tier 4+）
- 仪式时间加速（等级越高越快）
- Tier 5 仪式返还系统（自动回收）
- 自动输出产物到 AE 网络（Tier 2+）
- 自动触发仪式（Tier 3+）

### EMI 配方查看器兼容
- 注册锻炉仪式配方分类
- 配方原料与产物可视化
- 修复配方数据槽同步崩溃
- 修复数据缓存序列化崩溃

### 仪式自动建造
- 结构蓝图系统（JSON 配置）
- 木棍 + 无线终端触发自动建造
- 自定义触发方块与锚点
- 支持 /reload 热加载蓝图
- 放置粒子特效与音效
- 创造模式不消耗物品
- 背包物品兜底

### KubeJS 集成与公共 API
- 开放 IAppliedForge / IAppliedPedestal / IResourceCache 接口
- NeoForge 事件：RitualStartingEvent、RitualCompletedEvent、ForgeUpgradeEvent、PedestalItemChangedEvent
- KubeJS 事件组：AppliedForbiddenEvents
- KubeJS 全局 API：AppliedForbiddenAPI
