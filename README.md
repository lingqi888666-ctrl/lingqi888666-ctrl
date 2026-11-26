<div align="center">

# 毛婧怡 · Jingyi Mao

**湖北大学曼城联合学院 · 软件工程本科**  
AI 算法 · 机器人与智能控制 · 软件开发

关注算法如何落地为可运行的系统，也重视接口设计、测试验证与用户体验。

[AI 与机器人](#ai-与机器人) · [Web 与后端](#web-与后端) · [游戏开发](#游戏开发) · [系统与体系结构](#系统与体系结构) · [建模与软件工程](#建模与软件工程)

</div>

## 关于我

我是软件工程本科生，具有 AI 应用、机器人竞赛、全栈开发、Java 后端和数据分析项目经历。目前持续开展无人机自主路径规划与强化学习控制研究，希望寻找 **AI 算法、机器人与智能控制、软件开发相关实习机会**。

这里是我的**简历项目展示页**，集中介绍项目目标、实现内容、技术栈与成果。项目详情以展示说明为主，完整源码、模型权重及原始数据不在本仓库发布。团队项目的系统功能与团队奖项均按团队成果表述。

## 代表成果

| 方向 | 代表项目 | 成果与亮点 |
| --- | --- | --- |
| 机器人竞赛 | [Aelos 机器人挑战赛](projects/ai-robotics.md#aelos) | 第二十八届中国机器人及人工智能大赛 **全国总决赛二等奖** |
| AI 应用 | [齿视 AI](projects/ai-robotics.md#dental-ai) | 第十九届中国大学生计算机设计大赛 **中南地区赛一等奖** |
| 全栈开发 | [NEXUS GEAR 硬件拍卖平台](projects/web-backend.md#nexus-gear) | 注册登录、商品发布、竞价、问答、收藏与响应式界面 |
| Java 后端 | [电商 RESTful Web Service](projects/web-backend.md#ecommerce-api) | Clean Architecture；交付记录中 **93 项自动化测试通过** |
| 数据分析 | [全球电商客户行为分析](projects/ai-robotics.md#ecommerce-analysis) | **10 万条记录**，覆盖回归、分类、聚类三类任务 |

## 项目目录

以下按方向归类，覆盖已完成的课程交付、竞赛作品、算法实现及可运行原型。原型和设计类项目在详情中说明交付范围；持续研究与开发的项目单列于后。

### AI 与机器人

| 项目 | 实现与交付 | 技术栈 |
| --- | --- | --- |
| [齿视 AI：口腔三维智能辅助诊疗系统](projects/ai-robotics.md#dental-ai) | 五视角图像输入、三维模型重建与展示、辅助分析和报告导出；团队竞赛作品 | Python · FastAPI · 图像处理 · 三维重建 |
| [Aelos 机器人挑战赛（树莓派版本）](projects/ai-robotics.md#aelos) | 视觉感知、目标定位与动作控制相结合的团队机器人竞赛实践 | Python · OpenCV · ROS · 树莓派 |
| [通用视频高光剪辑与智能构图](projects/ai-robotics.md#video-highlights) | 本地模型推理流程、关键帧与构图框输出、赛事格式检查及复现包 | Python · Qwen3-VL · Grounding DINO · SAM 2.1 |
| [三维路径规划与可视化](projects/ai-robotics.md#path-planning) | A*、Theta*、Lazy Theta*，三维障碍环境、视线检测与路径展示 | Python · NumPy · Matplotlib |
| [全球电商客户行为分析](projects/ai-robotics.md#ecommerce-analysis) | 数据清洗、特征工程、购买金额预测、回头客分类与客户分群 | pandas · scikit-learn · Jupyter |

### Web 与后端

| 项目 | 实现与交付 | 技术栈 |
| --- | --- | --- |
| [NEXUS GEAR 硬件拍卖平台](projects/web-backend.md#nexus-gear) | 前后端业务闭环、图片发布、竞价历史、问答、收藏与草稿 | Vue 3 · Node.js · Express · SQLite |
| [电商 RESTful Web Service](projects/web-backend.md#ecommerce-api) | 商品、购物篮、优惠、模拟支付与订单；分层架构及接口测试 | Java 17 · Spring Boot · Maven · JUnit |
| [Mike's Motorboats 船艇租赁数据库](projects/web-backend.md#motorboats) | ER 建模、关系模式、建表与测试数据、租赁维护查询及报表 | SQL · MySQL · ERD · UML |
| [ClipAgent：AI 视频剪辑方案原型](projects/web-backend.md#clipagent) | 需求输入 → 后端调用大模型 → 结构化剪辑建议与时间线展示 | HTML/CSS/JavaScript · Express · 大模型 API |

### 游戏开发

| 项目 | 实现与交付 | 技术栈 |
| --- | --- | --- |
| [Dodge Ball / Don't Crash!! 躲避游戏](projects/games.md#dodge-ball) | 游戏状态机、多种障碍、难度与关卡、碰撞动画、最高分保存 | Java · Processing · OOP |
| [Simple Frustration 桌游模拟器](projects/games.md#simple-frustration) | 可组合规则、双人/四人模式、撤销、确定性验收场景 | Java 17 · Maven · 设计模式 |

### 系统与体系结构

| 项目 | 实现与交付 | 技术栈 |
| --- | --- | --- |
| [Linux P2P 聊天程序](projects/systems.md#linux-p2p) | 点对点通信与图形交互界面 | C · Linux · Socket |
| [CPU 仿真与 RISC-V 汇编](projects/systems.md#cpu-riscv) | CPU 电路与指令执行仿真、测试程序及汇编实现 | Logisim · RISC-V · RARS |
| [8086 汇编与学生成绩管理](projects/systems.md#assembly-8086) | 成绩管理综合程序，以及字符串、集合和中断处理实践 | 8086 Assembly · MASM · DOSBox |

### 建模与软件工程

| 项目 | 实现与交付 | 方法与工具 |
| --- | --- | --- |
| [无线电干扰源定位与搜索清除](projects/modeling-engineering.md#radio-search) | 定位建模、多目标搜索调度、离线仿真、接口适配与实验分析 | MATLAB · Python · 计算几何 · 路线优化 |
| [Steel Shore Adventure 数字化方案](projects/modeling-engineering.md#steel-shore) | 需求与架构分析、Scrum 交付规划、甘特图、风险与质量方案 | UML · Scrum · 项目规划 |

## 持续研究与开发

| 项目 | 当前工作 | 状态 |
| --- | --- | --- |
| [无人机自主路径规划与智能控制](projects/ongoing.md#uav-control) | 强化学习与 AC-MPC、代价参数调节、动态障碍与实验评估 | 在研；已有阶段性实现与实验 |
| [归航站：强化学习交互式教学游戏](projects/ongoing.md#guihang) | Godot 桌面游戏、Python 学习核心、首关交互与教学设计 | 团队开发中；已有可运行首关 |

## 技术能力

| 领域 | 项目中使用的技术与方法 |
| --- | --- |
| 编程 | Python · Java · C · JavaScript · SQL · Assembly |
| AI 与算法 | PyTorch · scikit-learn · OpenCV · 强化学习 · MPC · 路径规划 |
| Web 与后端 | Vue · Node.js / Express · Spring Boot · REST API · 关系型数据库 |
| 架构与质量 | 面向对象设计 · Clean Architecture · 依赖注入 · JUnit / Mockito / MockMvc · Postman |
| 工具与协作 | Git / GitHub · Linux · Maven · Jupyter · UML · MATLAB · Processing · Godot |

---

*项目展示整理于 2026 年 11 月。测试数量来自对应项目已保存的交付验证记录；竞赛奖项为团队成果。*
