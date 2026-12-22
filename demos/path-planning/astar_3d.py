import numpy as np
import matplotlib.pyplot as plt
from mpl_toolkits.mplot3d.art3d import Poly3DCollection
import heapq


# 定义A*算法
def astar_3d(start, goal, obstacles, grid_size):
    def heuristic(a, b):
        return np.linalg.norm(np.array(a) - np.array(b))

    neighbors = [(1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)]
    open_set = []
    heapq.heappush(open_set, (0 + heuristic(start, goal), 0, start))
    came_from = {}
    g_score = {start: 0}

    while open_set:
        _, cost, current = heapq.heappop(open_set)
        if current == goal:
            path = [current]
            while current in came_from:
                current = came_from[current]
                path.append(current)
            return path[::-1]

        for dx, dy, dz in neighbors:
            neighbor = (current[0] + dx, current[1] + dy, current[2] + dz)
            if not (0 <= neighbor[0] < grid_size and 0 <= neighbor[1] < grid_size and 0 <= neighbor[2] < grid_size):
                continue
            if neighbor in obstacles:
                continue
            tentative_g = cost + 1
            if neighbor not in g_score or tentative_g < g_score[neighbor]:
                g_score[neighbor] = tentative_g
                f_score = tentative_g + heuristic(neighbor, goal)
                heapq.heappush(open_set, (f_score, tentative_g, neighbor))
                came_from[neighbor] = current
    return None


# 初始化参数
grid_size = 50
start = (3, 8, 5)
goal = (35, 30, 35)

# 定义障碍物范围
obstacle_ranges = [
    ((25, 40, 1), (30, 50, 45)),
    ((10, 10, 1), (15, 15, 20)),
    ((20, 20, 1), (30, 30, 35)),
    ((40, 3, 1), (50, 10, 35)),
    ((5, 30, 1), (10, 35, 40)),
    ((40, 20, 1), (50, 30, 25)),
    ((20, 3, 1), (30, 8, 30))
]

# 构造障碍物体素集合
obstacles = set()
for (x1, y1, z1), (x2, y2, z2) in obstacle_ranges:
    for x in range(x1, x2 + 1):
        for y in range(y1, y2 + 1):
            for z in range(z1, z2 + 1):
                obstacles.add((x, y, z))

# 执行A*路径搜索
path = astar_3d(start, goal, obstacles, grid_size)

# 绘制结果
fig = plt.figure()
ax = fig.add_subplot(111, projection='3d')

# 绘制障碍物
for (x1, y1, z1), (x2, y2, z2) in obstacle_ranges:
    r = [x1, x2]
    X, Y = np.meshgrid(r, r)
    ax.bar3d(x1, y1, z1, x2 - x1, y2 - y1, z2 - z1, color='black', alpha=0.4)

# 绘制路径
if path:
    xs, ys, zs = zip(*path)
    ax.plot(xs, ys, zs, color='red', linewidth=2, label='A* Path')

# 绘制起点与终点
ax.scatter(*start, color='blue', s=80, label='Start')
ax.scatter(*goal, color='green', s=80, label='Goal')

ax.view_init(elev=90, azim=-60)
ax.set_box_aspect([1,1,0.8])
ax.grid(True)

ax.set_xlabel('X-axis')
ax.set_ylabel('Y-axis')
ax.set_zlabel('Z-axis')
ax.legend()
plt.show()
