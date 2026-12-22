# 项目图廊

[作品集首页](../README.md) · [完整项目索引](index.md)

## 归航站 · Harborbound

![归航站首关中，机器人执行 step 后，面板和地图显示即时奖励及 Q 值变化](../assets/portfolio/harborbound-play.jpg)

在港口地图里观察 Q 值，训练 Rover 01，然后冻结策略验证返航路线。试玩可以从第一关的 `step()` 开始。

**[在线试玩](https://mcp.kou.wiki/)** · [六关说明](games.md#guihang)

## NEXUS GEAR · 全栈拍卖

![NEXUS GEAR 桌面版的拍卖商品浏览界面](../assets/portfolio/nexus-app.jpg)

用两个测试账户走完一次交易流程。卖家发布测试商品，买家出价，再打开商品详情查看竞价历史。

**[源码与启动命令](../demos/nexus-gear/)** · [项目说明](web-backend.md#nexus-gear)

## 无人机控制 · 对照实验

![两种学习型控制模型在十个固定场景验证检查点的成功率曲线](../assets/portfolio/uav.png)

固定场景比较基线与条件式代价模型。横轴是训练步数，纵轴是验证成功率。完整实验设计记录了训练种子与场景数量。

**[实验说明](ongoing.md#uav-control)** · [运行早期三维规划示例](../demos/path-planning/)

## 视频高光 · 裁剪校验

![校验样例的合成帧及通过边界检查的 9 比 16 裁剪框](../assets/portfolio/video-validation.png)

校验脚本从视频读取帧数和分辨率，再依据目标画幅检查预测框。样例可直接看到合法裁剪框通过校验。

**[运行预测校验样例](../demos/video-validation/)** · [复赛交付说明](ai-robotics.md#video-highlights)
