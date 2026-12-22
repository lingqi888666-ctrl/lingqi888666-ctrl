import numpy as np
import heapq
import math
import matplotlib.pyplot as plt

# ====== 环境参数 ======
GRID_SIZE = 51  # 0~50 inclusive
occ = np.zeros((GRID_SIZE, GRID_SIZE, GRID_SIZE), dtype=bool)

start = (3, 8, 5)
goal = (35, 30, 35)

# 表格中的障碍 (x0,y0,z0,x1,y1,z1)
obstacles = [
    (25, 40, 1, 30, 50, 45),
    (10, 10, 1, 15, 15, 20),
    (20, 20, 1, 30, 30, 35),
    (40, 3, 1, 50, 10, 35),
    (5, 30, 1, 10, 35, 40),
    (40, 20, 1, 50, 30, 25),
    (20, 3, 1, 30, 8, 30)
]

# ====== 构建障碍 ======
for (x0,y0,z0,x1,y1,z1) in obstacles:
    occ[x0:x1+1, y0:y1+1, z0:z1+1] = True

# ====== 工具函数 ======
def heuristic(a,b):
    return math.dist(a,b)

def neighbors(p):
    x,y,z = p
    for dx,dy,dz in [(1,0,0),(-1,0,0),(0,1,0),(0,-1,0),(0,0,1),(0,0,-1)]:
        nx,ny,nz = x+dx, y+dy, z+dz
        if 0 <= nx < GRID_SIZE and 0 <= ny < GRID_SIZE and 0 <= nz < GRID_SIZE:
            yield (nx,ny,nz)

# ---- Bresenham 3D 视线检测 ----
def line_of_sight(a,b,occ):
    x0,y0,z0 = a
    x1,y1,z1 = b
    x0=int(x0); y0=int(y0); z0=int(z0)
    x1=int(x1); y1=int(y1); z1=int(z1)
    dx = abs(x1 - x0)
    dy = abs(y1 - y0)
    dz = abs(z1 - z0)
    sx = 1 if x1 >= x0 else -1
    sy = 1 if y1 >= y0 else -1
    sz = 1 if z1 >= z0 else -1
    if dx >= dy and dx >= dz:
        p1, p2 = 2*dy - dx, 2*dz - dx
        while x0 != x1:
            if occ[x0,y0,z0]: return False
            x0 += sx
            if p1 >= 0: y0 += sy; p1 -= 2*dx
            if p2 >= 0: z0 += sz; p2 -= 2*dx
            p1 += 2*dy; p2 += 2*dz
    elif dy >= dx and dy >= dz:
        p1, p2 = 2*dx - dy, 2*dz - dy
        while y0 != y1:
            if occ[x0,y0,z0]: return False
            y0 += sy
            if p1 >= 0: x0 += sx; p1 -= 2*dy
            if p2 >= 0: z0 += sz; p2 -= 2*dy
            p1 += 2*dx; p2 += 2*dz
    else:
        p1, p2 = 2*dx - dz, 2*dy - dz
        while z0 != z1:
            if occ[x0,y0,z0]: return False
            z0 += sz
            if p1 >= 0: x0 += sx; p1 -= 2*dz
            if p2 >= 0: y0 += sy; p2 -= 2*dz
            p1 += 2*dx; p2 += 2*dy
    return not occ[x1,y1,z1]

# ====== Lazy Theta* ======
def lazy_theta_star(start, goal, occ):
    g = {start:0}
    parent = {start:start}
    open_heap = []
    heapq.heappush(open_heap,(heuristic(start,goal),start))
    closed = set()

    while open_heap:
        _, s = heapq.heappop(open_heap)
        if s in closed:
            continue
        # --- Lazy 检查阶段 ---
        if not line_of_sight(parent[s], s, occ):
            # 父节点与当前点之间无视线，重新选父节点
            best_parent = None
            best_g = float('inf')
            for nb in neighbors(s):
                if nb in g and not occ[nb]:
                    cost = g[nb] + heuristic(nb,s)
                    if cost < best_g:
                        best_g = cost
                        best_parent = nb
            parent[s] = best_parent
            g[s] = best_g
        # --- 目标检测 ---
        if s == goal:
            path = [s]
            while s != parent[s]:
                s = parent[s]
                path.append(s)
            return path[::-1]
        closed.add(s)
        # --- 扩展邻居 ---
        for nb in neighbors(s):
            if occ[nb]:
                continue
            new_g = g[s] + heuristic(s,nb)
            if nb not in g or new_g < g[nb]:
                g[nb] = new_g
                parent[nb] = parent[s]  # 继承父节点（懒检测）
                f = new_g + heuristic(nb, goal)
                heapq.heappush(open_heap,(f, nb))
    return None

# ====== 路径规划 ======
path = lazy_theta_star(start, goal, occ)
print("找到路径:", bool(path), "节点数:", len(path) if path else 0)

# ====== 绘图 ======
fig = plt.figure(figsize=(9,7))
ax = fig.add_subplot(111, projection='3d')

# 绘制障碍
for (x0,y0,z0,x1,y1,z1) in obstacles:
    ax.bar3d(x0,y0,z0, x1-x0, y1-y0, z1-z0, color='black', alpha=0.4, shade=True)

# 起点和目标
ax.scatter(*start, color='white', edgecolor='black', s=70)
ax.text(start[0],start[1],start[2],"Start Node",color='black',fontsize=8)
ax.scatter(*goal, color='white', edgecolor='black', s=70)
ax.text(goal[0],goal[1],goal[2],"Target Node",color='black',fontsize=8)

# 路径
if path:
    ps = np.array(path)
    ax.plot(ps[:,0], ps[:,1], ps[:,2], color='cyan', linewidth=2)

ax.set_xlim(0,50); ax.set_ylim(0,50); ax.set_zlim(0,50)
ax.set_xlabel("x-axis"); ax.set_ylabel("y-axis"); ax.set_zlabel("z-axis")
ax.view_init(elev=90, azim=-50)
plt.tight_layout()
plt.show()
