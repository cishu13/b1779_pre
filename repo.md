# SurvivalHard Minecraft Plugin

## Repo简介

**SurvivalHard** 是一个基于 Java 开发的 Minecraft Spigot/Paper 插件，为生存模式提供进阶游戏体验。

**目标**：增强 Minecraft 生存模式，添加技能系统、自定义物品、动态难度和特殊事件。

**主要功能**：
- **动态难度系统**：怪物根据玩家技能等级自动调整强度
- **技能进阶系统**：多种技能影响游戏机制（战斗、酿造、附魔、钓鱼等）
- **自定义物品**：工具、武器、消耗品和盔甲，各具独特属性
- **法力系统**：支持特殊能力如二段跳
- **自定义事件**：流星雨等自然事件
- **自定义盔甲**：使用自定义属性替代原版防御

**技术栈**：
- **语言**：Java 22
- **框架**：Spigot/Paper API
- **构建工具**：Apache Maven 3.9.9
- **目标版本**：Minecraft Java Edition 1.21.5

**项目结构**：
- `src/main/java/SurvivalHard/` - 主要插件代码
  - `commands/` - 游戏命令
  - `items/` - 自定义物品（武器、工具、盔甲、消耗品）
  - `listeners/` - 事件监听器
  - `managers/` - 各类管理器
  - `utils/` - 工具类
- `server/` - 测试服务器文件
- `pom.xml` - Maven 配置

## 题目Prompt

add the logic for actually throwing the boomerang. when thrown it should be a rotating stick on an invisible armor stand.

## PR链接

待创建
