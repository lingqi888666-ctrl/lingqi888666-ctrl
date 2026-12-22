import numpy as np
import matplotlib.pyplot as plt
from mpl_toolkits.mplot3d import Axes3D
import heapq


# ==========================
# Line of Sight 检查函数
# ==========================
def line_of_sight(a, b, obstacles):
    """
    判断两点之间是否有障碍物阻挡
    使用三维 Bresenham 算法近似检测
    """
    x1, y1, z1 = a
    x2, y2, z2 = b
    x1, y1, z1 = int(x1), int(y1), int(z1)
    x2, y2, z2 = int(x2), int(y2), int(z2)

    dx, dy, dz = abs(x2 - x1), abs(y2 - y1), abs(z2 - z1)
    xs = 1 if x2 > x1 else -1
    ys = 1 if y2 > y1 else -1
    zs = 1 if z2 > z1 else -1

    # 初始化
    if dx >= dy and dx >= dz:
        p1, p2 = 2 * dy - dx, 2 * dz - dx
        while x1 != x2:
            x1 += xs
            if p1 >= 0:
                y1 += ys
                p1 -= 2 * dx
            if p2 >= 0:
                z1 += zs
                p2 -= 2 * dx
            p1 += 2 * dy
            p2 += 2 * dz
            if (x1, y1, z1) in obstacles:
                return False
    elif dy >= dx and dy >= dz:
        p1, p2 = 2 * dx - dy, 2 * dz - dy
        while y1 != y2:
            y1 += ys
            if p1 >= 0:
                x1 += xs
                p1 -= 2 * dy
            if p2 >= 0:
                z1 += zs
                p2 -= 2 * dy
            p1 += 2 * dx
            p2 += 2 * dz
            if (x1, y1, z1) in obstacles:
                return False
    else:
        p1, p2 = 2 * dy - dz, 2 * dx - dz
        while z1 != z2:
            z1 += zs
            if p1 >= 0:
                y1 += ys
                p1 -= 2 * dz
            if p2 >= 0:
                x1 += xs
                p2 -= 2 * dz
            p1 += 2 * dy
            p2 += 2 * dx
            if (x1, y1, z1) in obstacles:
                return False
    return True


# ==========================
# Theta* 算法实现
# ==========================
def theta_star(start, goal, obstacles, grid_size):
    def heuristic(a, b):
        return np.linalg.norm(np.array(a) - np.array(b))

    neighbors = [(1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)]
    open_set = []
    heapq.heappush(open_set, (heuristic(start, goal), start))
    g = {start: 0}
    parent = {start: start}

    while open_set:
        _, current = heapq.heappop(open_set)
        if current == goal:
            # 回溯路径
            path = [current]
            while current != parent[current]:
                current = parent[current]
                path.append(current)
            return path[::-1]

        for dx, dy, dz in neighbors:
            neighbor = (current[0] + dx, current[1] + dy, current[2] + dz)
            if not (0 <= neighbor[0] < grid_size and 0 <= neighbor[1] < grid_size and 0 <= neighbor[2] < grid_size):
                continue
            if neighbor in obstacles:
                continue

            # Theta* 关键逻辑
            if line_of_sight(parent[current], neighbor, obstacles):
                new_g = g[parent[current]] + heuristic(parent[current], neighbor)
                if neighbor not in g or new_g < g[neighbor]:
                    g[neighbor] = new_g
                    parent[neighbor] = parent[current]
                    heapq.heappush(open_set, (new_g + heuristic(neighbor, goal), neighbor))
            else:
                new_g = g[current] + heuristic(current, neighbor)
                if neighbor not in g or new_g < g[neighbor]:
                    g[neighbor] = new_g
                    parent[neighbor] = current
                    heapq.heappush(open_set, (new_g + heuristic(neighbor, goal), neighbor))
    return None


# ==========================
# 构建三维环境
# ==========================
grid_size = 50
start = (3, 8, 5)
goal = (35, 30, 35)
obstacle_ranges = [
    ((25, 40, 1), (30, 50, 45)),
    ((10, 10, 1), (15, 15, 20)),
    ((20, 20, 1), (30, 30, 35)),
    ((40, 3, 1), (50, 10, 35)),
    ((5, 30, 1), (10, 35, 40)),
    ((40, 20, 1), (50, 30, 25)),
    ((20, 3, 1), (30, 8, 30))
]

obstacles = set()
for (x1, y1, z1), (x2, y2, z2) in obstacle_ranges:
    for x in range(x1, x2 + 1):
        for y in range(y1, y2 + 1):
            for z in range(z1, z2 + 1):
                obstacles.add((x, y, z))

# ==========================
# 执行 Theta* 算法
# ==========================
path = theta_star(start, goal, obstacles, grid_size)

# ==========================
# 绘制结果
# ==========================
fig = plt.figure()
ax = fig.add_subplot(111, projection='3d')

# 绘制障碍物
for (x1, y1, z1), (x2, y2, z2) in obstacle_ranges:
    ax.bar3d(x1, y1, z1, x2 - x1, y2 - y1, z2 - z1, color='black', alpha=0.4)

# 绘制路径
if path:
    xs, ys, zs = zip(*path)
    ax.plot(xs, ys, zs, color='red', linewidth=2, label='Theta* Path')

# 绘制起点与终点
ax.scatter(*start, color='blue', s=80, label='Start')
ax.scatter(*goal, color='green', s=80, label='Goal')



ax.set_xlabel('X-axis')
ax.set_ylabel('Y-axis')
ax.set_zlabel('Z-axis')
ax.legend()
plt.show()
