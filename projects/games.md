# 游戏与交互开发

[返回个人主页](../README.md)

<a id="guihang"></a>

## 归航站 · Harborbound

在六个港口关卡中，用短指令训练机器人返航，观察地面上的 Q 值变化，再冻结 Q 表检查训练出的策略。团队已完成 Godot 版和浏览器版。我参与强化学习教学内容、任务引导和交互设计。

**[在线试玩](https://mcp.kou.wiki/)** · [团队仓库（需权限）](https://github.com/kkkkkkooy/Theme-Product)

打开第一关 **Blind Bay**，输入 `step()`，按 **Ctrl + Enter** 执行，观察机器人选了哪个方向、获得了多少奖励。第二关可以运行 `train(2, fast=False)` 逐步查看两次训练，再运行 `evaluate()` 查看冻结策略的结果。

| 关卡 | 实验内容 |
| --- | --- |
| 1 · Blind Bay | 观察即时奖励与下一步动作的关系 |
| 2 · Dark Transit Bay | 权衡探索预算，检查路线能否复现 |
| 3 · Short-Sighted | 调整折扣因子，比较近处和远处的收益 |
| 4 · Overreacting | 调整学习率，观察一次阵风对估值的影响 |
| 5 · Reward Hacking | 修改奖励，避免机器人绕信标刷分 |
| 6 · Full Recovery | 综合调参，用四次冻结评估检验返航策略 |

有仓库权限后，可以用 Godot 4.7.2 导入 `game/project.godot`，按 **F5** 启动。**F8** 切换中英文，**F9** 切换关卡内的 Q 值标记。团队仓库的 `guihang/` 另外提供 Python 环境和命令行工具。

在同一 Git 版本中，可以沿着[指令解析器](https://github.com/kkkkkkooy/Theme-Product/blob/c40d3416b60e5915e918f1c8e152e27f021cc83f/game/scripts/prototype/proto_code_runner.gd)、[学习状态更新](https://github.com/kkkkkkooy/Theme-Product/blob/c40d3416b60e5915e918f1c8e152e27f021cc83f/game/scripts/prototype/proto_campaign_core.gd)和[棋盘渲染](https://github.com/kkkkkkooy/Theme-Product/blob/c40d3416b60e5915e918f1c8e152e27f021cc83f/game/scripts/prototype/proto_campaign_board.gd)追踪第二至第六关的指令执行过程。这些源文件需要团队仓库权限。

<a id="dodge-ball"></a>
## Dodge Ball / Don't Crash!! 躲避游戏

**类型：Java / Processing 课程作品｜交付：可运行二维游戏与开发报告**

以玩家保持在画面中心、障碍物相对移动的方式，实现方向键控制的躲避游戏。

- **完整流程：** 开始、帮助、游戏中与结束状态，包含难度选择、分数、生命与关卡推进。
- **面向对象实现：** 通过 Ball 基类与不同运动方式的子类组织障碍，使用集合管理生成与移除；输入、资源、玩家与界面分工明确。
- **交互与效果：** 碰撞检测、受击爆炸动画、方向图像变化与背景资源。
- **数据保存：** 通过文件读写记录最高分，保留跨次游戏的成绩。
- **技术栈：** Java、Processing、继承与多态、状态机、文件 I/O。
- **成果说明：** 同类游戏的不同迭代合并展示，避免把多个版本重复计为独立项目。

<a id="simple-frustration"></a>
## Simple Frustration 桌游模拟器

**类型：软件设计与架构课程作品｜交付：Java 控制台游戏、验收场景与回归测试**

把桌游的棋盘、掷骰、移动、碰撞与终点规则拆分为可独立替换的对象，支持多个玩法组合。

- **游戏功能：** 双人 / 四人、不同棋盘、单骰 / 双骰、精确到达终点、碰撞送回起点及撤销。
- **架构组织：** Game 统一入口；棋盘、骰子、规则和展示分离，采用 Strategy、Factory、Observer、Facade 与 Prototype 快照等设计思路。
- **可测试性：** 固定骰子序列可复现 A1–A10 验收场景，验证规则组合与撤销后的状态恢复。
- **交互处理：** 控制台菜单、手动骰子输入、范围和格式验证，避免非法输入直接中断流程。
- **测试材料：** 项目保存有自动化回归与十项确定性验收记录，覆盖边界、生命周期、规则和状态复制。
- **技术栈：** Java 17、Maven、JUnit、面向对象设计与设计模式。

<a id="oasis-guard"></a>
## 绿洲守卫 Oasis Guard

六人 Green Tech 黑客松团队开发的浏览器塔防游戏。玩家保护生态核心、清理污染并解锁建造位。[团队仓库（需权限）](https://github.com/YangXinyi105/Oasis-Guard)

**我的分工是地图与建造位。** 我定义敌人路线和建造点坐标，通过路径插值向移动模块提供位置，并实现地图渲染、点位查询与建造合法性判断。地图模块读取共享游戏状态，污染清理和位置占用变化后，界面和建造规则可以使用同一份状态。

有仓库权限后，使用 Node.js 22.12 至 22.x 和 npm 10，从团队仓库的 `codex/a-game-integration` 分支运行 `npm ci` 和 `npm run dev`。选择一个污染点，清理后在解锁的固定位置建塔，再沿地图路线观察敌人移动。

该版本的地图源码分为[路线与点位配置](https://github.com/YangXinyi105/Oasis-Guard/blob/ea71113577708e917b851e70a3db7754113bbb63/src/map/config.ts)、[路径插值与建造判定](https://github.com/YangXinyi105/Oasis-Guard/blob/ea71113577708e917b851e70a3db7754113bbb63/src/map/logic.ts)及[地图渲染](https://github.com/YangXinyi105/Oasis-Guard/blob/ea71113577708e917b851e70a3db7754113bbb63/src/map/renderer.ts)。源文件需要团队仓库权限。

[返回个人主页](../README.md)
