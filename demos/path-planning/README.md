# 三维路径规划

三个独立脚本使用各自预设的三维网格和障碍。从终端运行后，可以旋转路径图观察起点、目标与障碍的位置关系。

```sh
python -m pip install -r requirements.txt
python astar_3d.py
python theta_star_3d.py
python lazy_theta_star_3d.py
```

这些脚本对应早期的静态路径搜索实验。学习型 MPC 对照数据见[持续研究](../../projects/ongoing.md#uav-control)。
