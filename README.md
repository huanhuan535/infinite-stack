# 无限堆叠 (Infinite Stack)

一个 Minecraft Fabric 模组：将可堆叠物品的堆叠上限大幅提升，并支持游戏内自定义堆叠数量。

## 特性

- **堆叠上限提升**：所有可堆叠物品（默认 64/16）堆叠上限提升至 9999
- **附魔书 / 药水可堆叠**：完全相同的附魔书、药水可堆叠至 9999
- **装备不受影响**：带耐久的装备保持原有堆叠上限
- **掉落物堆叠**：地上的掉落物也按配置上限堆叠
- **游戏内设置**：ESC 菜单 → 「堆叠设置」，可自定义堆叠数量（1~131071）并开关附魔书/药水堆叠
- **存量重组**：修改上限后，背包中超限的物品自动拆分，放不下的丢到地上
- **首次进服赠书**：新人首次进入自动获得《无限堆叠模组使用指南》

## 支持的 Minecraft 版本

| 目录 | Minecraft 版本 | 构建方式 |
|---|---|---|
| `1.21.1/` | 1.21.1 | `cd 1.21.1 && ./gradlew build` |
| `1.21.4/` | 1.21.4 | `cd 1.21.4 && ./gradlew build` |
| `1.21.11/` | 1.21.11 | `cd 1.21.11 && ./gradlew build` |

## 安装

1. 安装 [Fabric Loader](https://fabricmc.net/use/) 和 [Fabric API](https://modrinth.com/mod/fabric-api)（对应 MC 版本）
2. 将对应版本目录下的 `infinite_stack-1.0.0.jar` 放入 `mods` 文件夹
3. 启动游戏

## 使用说明

- 首次进服会收到一本《无限堆叠模组使用指南》
- 按 `Esc` → 「堆叠设置」可调整堆叠数量（1~131071）和附魔书/药水开关
- 配置保存在 `config/infinite_stack.json`

## 配置

配置文件 `config/infinite_stack.json`：

```json
{
  "maxStackSize": 9999,
  "stackEnchantedBooks": true,
  "stackPotions": true
}
```

## 许可证

[MIT](LICENSE)
