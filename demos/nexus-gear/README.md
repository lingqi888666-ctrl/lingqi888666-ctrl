# NEXUS GEAR

Vue 3、Express 和 SQLite 的本地硬件拍卖应用。业务功能包括账户、商品发布、竞价、历史记录和问答。

## 启动

安装 Node.js 22.12 或更新版本。以下命令在本目录执行。

```sh
npm ci
npm --prefix frontend ci
npm run start:local
```

打开 [本地页面](http://127.0.0.1:5173/)。Express API 使用 3333 端口，SQLite 会初始化一份空数据库。用测试邮箱注册两个账户，分别作为卖家与买家，发布商品后切换账户出价。

`npm test` 运行前端与前后端集成测试。`npm --prefix frontend run build` 验证前端生产构建。

## 来源

后端基于 Ash Williams 与 Xia Cui 编写的 [Auctionary 课程 starter](https://gitcode.com/MMJISE/auctionary_starter)，原包元数据标注 MIT。演示保留两张经调整大小和格式的产品参考照片，使用 CC BY 3.0，作者与原文件链接见[图片清单](frontend/src/data/gear-photos.json)。新商品可由卖家在本地上传图片。
