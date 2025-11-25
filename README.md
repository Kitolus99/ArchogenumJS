# ArchogenumJS × KubeJS API 文档

## 概览

- **模组名称**：ArchogenumJS（桥接模组）
- **Mod ID**：`archogenumjs`
- **主类**：`dev.obscuria.archogenumjs.ArchogenumJS`
- **KubeJS 插件类**：`dev.obscuria.archogenumjs.kubejs.ArchogenumKubeJSPlugin`
- **KubeJS 全局对象**：`archogenum`

## 类型约定（脚本侧）

- `player`
  - KubeJS 中的玩家对象，一般来自 `event.player`。
- `entity`
  - 任意实体对象，来自 `event.entity` / `event.target` / `event.player` 等，只要是 `LivingEntity` 即可。
- `geneId`
  - 基因 ID 字符串，例如：
    - `"archogenum:aquatic_lungs"`
    - `"archogenum:feather_growth"`
- `tagId`
  - 自定义标签 ID 字符串，例如：
    - `"archogenum:fire_resistant"`

所有接口都通过 KubeJS 脚本中的 **全局对象** `archogenum` 访问。

---

## 一、当前基因拥有情况（身体上的基因）

这些接口读取的是实体当前身体上实际存在的基因（基于 Xenotype + ProfileXenotypes）。

### 1. `archogenum.hasGene(entity, geneId)`

**签名**：

```js
boolean archogenum.hasGene(entity, geneId)
```

**说明**：

- 检查实体是否拥有某个具体基因。

**参数**：

- `entity`：任意 `LivingEntity`（玩家或生物）。
- `geneId`：基因 ID 字符串（如 `"archogenum:feather_growth"`）。

**返回**：

- `true`：拥有该基因。
- `false`：没有该基因，或参数非法。

**示例**：

```js
if (archogenum.hasGene(player, 'archogenum:aquatic_lungs')) {
  player.tell('你拥有 aquatic_lungs 基因！');
}
```

---

### 2. `archogenum.hasAnyGene(entity, ...geneIds)`

**签名**：

```js
boolean archogenum.hasAnyGene(entity, ...geneIds)
```

**说明**：

- 只要实体拥有给定列表中的**任意一个**基因，即返回 `true`。

**参数**：

- `entity`：`LivingEntity`。
- `...geneIds`：一个或多个基因 ID 字符串。

**返回**：

- `true`：至少拥有一个基因。
- `false`：一个都不拥有，或参数非法。

**示例**：

```js
if (archogenum.hasAnyGene(
  player,
  'archogenum:aquatic_lungs',
  'archogenum:feather_growth'
)) {
  player.tell('你拥有水肺 / 羽毛生长中的一个基因！');
}
```

---

### 3. `archogenum.getGenes(entity)`

**签名**：

```js
string[] archogenum.getGenes(entity)
```

**说明**：

- 获取实体当前**所有激活基因**的 ID 列表。

**返回**：

- `string[]`，形如：
  - `['archogenum:aquatic_lungs', 'archogenum:feather_growth', ...]`

**示例**：

```js
const genes = archogenum.getGenes(player);
if (genes.length === 0) {
  player.tell('你目前没有激活的基因。');
} else {
  player.tell('当前基因: ' + genes.join(', '));
}
```

---

## 二、基因文本信息（显示名 / 描述 / 类别）

这些接口基于**当前拥有的基因**返回更友好的文本信息，方便聊天输出和自定义 GUI。

> 下列三个方法与 `getGenes(entity)` 返回的顺序一一对应。

---

### 1. `archogenum.getGeneDisplayNames(entity)`

**签名**：

```js
string[] archogenum.getGeneDisplayNames(entity)
```

**说明**：

- 返回当前实体所有基因的**本地化显示名**（`Component#getString()`）。

**示例**：

```js
const ids   = archogenum.getGenes(player);
const names = archogenum.getGeneDisplayNames(player);

for (let i = 0; i < ids.length; i++) {
  player.tell(`${names[i] ?? ids[i]} (${ids[i]})`);
}
```

---

### 2. `archogenum.getGeneDescriptions(entity)`

**签名**：

```js
string[] archogenum.getGeneDescriptions(entity)
```

**说明**：

- 返回当前实体所有基因的**描述文本**。

**示例**：

```js
const ids   = archogenum.getGenes(player);
const names = archogenum.getGeneDisplayNames(player);
const descs = archogenum.getGeneDescriptions(player);

for (let i = 0; i < ids.length; i++) {
  const name = names[i] ?? ids[i];
  const desc = descs[i] ?? '';
  player.tell(`${name}: ${desc}`);
}
```

---

### 3. `archogenum.getGeneCategories(entity)`

**签名**：

```js
string[] archogenum.getGeneCategories(entity)
```

**说明**：

- 返回每个基因的类别字符串（来自 `GeneCategory`）：
  - `"beneficial"`：有益
  - `"harmful"`：有害
  - `"cosmetic"`：装饰性

**示例**：

```js
const ids  = archogenum.getGenes(player);
const cats = archogenum.getGeneCategories(player);

for (let i = 0; i < ids.length; i++) {
  player.tell(`[${cats[i] ?? 'unknown'}] ${ids[i]}`);
}
```

---

## 三、Xenotype 状态（Archogene / 自定义 Tag）

这些接口针对 Xenotype 层级做状态判断。

---

### 1. `archogenum.hasArchogene(entity)`

**签名**：

```js
boolean archogenum.hasArchogene(entity)
```

**说明**：

- 遍历实体所有 Xenotype，只要任一 Xenotype 的 `hasArchogene()` 为真就返回 `true`。

**示例**：

```js
if (!archogenum.hasArchogene(player)) {
  player.tell('你还没有 Archogene。');
}
```

---

### 2. `archogenum.hasCustomTag(entity, tagId)`

**签名**：

```js
boolean archogenum.hasCustomTag(entity, tagId)
```

**说明**：

- 将 `tagId` 解析为 `ResourceLocation`。
- 对所有 Xenotype 调用 `xenotype.hasCustomTag(tag)`，任一为真即返回 `true`。

**示例**：

```js
if (archogenum.hasCustomTag(player, 'archogenum:fire_resistant')) {
  player.tell('你的基因让你对火焰更加耐受。');
}
```

---

## 四、“已发现基因”（研究进度 / ProfileDiscoveries）

这组接口针对玩家的基因**研究进度**，对应 `GeneticProfile.discoveries()`：

- “已发现（known）” ≠ “当前拥有（active）”
- 适合用作：
  - 科技树 / 研究系统前置条件
  - 基因图鉴解锁进度
  - 任务奖励等

建议主要对 **玩家对象** 使用。

---

### 4.1 只读接口

#### `archogenum.knowsGene(entity, geneId)`

**签名**：

```js
boolean archogenum.knowsGene(entity, geneId)
```

**说明**：

- 检查玩家是否已经“认识/研究过”给定基因 ID。

**示例**：

```js
if (archogenum.knowsGene(player, 'archogenum:deathless_echo')) {
  player.tell('你已经研究过 deathless_echo，可以解锁对应科技。');
}
```

---

#### `archogenum.getKnownGenes(entity)`

**签名**：

```js
string[] archogenum.getKnownGenes(entity)
```

**说明**：

- 返回玩家当前所有“已发现基因”的 ID 列表。

**示例**：

```js
const known = archogenum.getKnownGenes(player);
if (known.length === 0) {
  player.tell('你还没有研究过任何基因。');
} else {
  player.tell('你研究过的基因: ' + known.join(', '));
}
```

---

### 4.2 写接口（研究进度）

> **注意：高级操作**  
> 这些接口会修改玩家的“已发现基因”列表，仅影响 `knowsGene/getKnownGenes` 的结果，
> 不会直接改变身体上的基因效果。

所有写接口同时支持 `entity` / `player` 两种重载。

---

#### `archogenum.discoverGene(entity, geneId)`

**签名**：

```js
boolean archogenum.discoverGene(entity, geneId)
boolean archogenum.discoverGene(player, geneId)
```

**说明**：

- 将给定 `geneId` 加入玩家的“已发现基因”列表。
- 内部会更新 `ProfileDiscoveries` 并在可能的情况下调用 `ServerGeneticProfile.sync()`。

**返回**：

- `true`：成功新增（之前未存在）。
- `false`：已存在或操作失败。

**示例**：

```js
if (archogenum.discoverGene(player, 'archogenum:aquatic_lungs')) {
  player.tell('你成功研究了 aquatic_lungs！');
}
```

---

#### `archogenum.forgetGene(entity, geneId)`

**签名**：

```js
boolean archogenum.forgetGene(entity, geneId)
boolean archogenum.forgetGene(player, geneId)
```

**说明**：

- 将给定 `geneId` 从“已发现基因”列表中移除。

**返回**：

- `true`：成功移除。
- `false`：该基因原本就不在列表中，或操作失败。

**示例**：

```js
if (archogenum.forgetGene(player, 'archogenum:aquatic_lungs')) {
  player.tell('你已遗忘关于 aquatic_lungs 的研究。');
}
```

---

#### `archogenum.clearKnownGenes(entity)`

**签名**：

```js
boolean archogenum.clearKnownGenes(entity)
boolean archogenum.clearKnownGenes(player)
```

**说明**：

- 清空玩家的所有“已发现基因”。

**返回**：

- `true`：成功清空。
- `false`：操作失败。

**示例**：

```js
if (archogenum.clearKnownGenes(player)) {
  player.tell('你的所有基因研究记录已被清空。');
}
```

---

## 五、接口分组总览

| 功能类别           | 接口列表                                                                                       |
|--------------------|------------------------------------------------------------------------------------------------|
| 当前基因拥有       | `hasGene`, `hasAnyGene`, `getGenes`                                                            |
| 文本信息（显示）   | `getGeneDisplayNames`, `getGeneDescriptions`, `getGeneCategories`                              |
| Xenotype 状态      | `hasArchogene`, `hasCustomTag`                                                                 |
| 研究进度（只读）   | `knowsGene`, `getKnownGenes`                                                                   |
| 研究进度（可写）   | `discoverGene`, `forgetGene`, `clearKnownGenes`                                               |
