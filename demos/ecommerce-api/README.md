# Java 电商订单 API

Spring Boot 课程项目。商品、购物篮、折扣和订单通过 REST 接口提供。业务逻辑按领域层、应用层、基础设施层与接口层组织。

## 启动

安装 JDK 17 或更高版本，在本目录运行 `./mvnw spring-boot:run`。Windows 使用 `.\mvnw.cmd spring-boot:run`。

```sh
curl http://localhost:8080/api/v1/products
```

用同一 Maven Wrapper 执行 `test` 可检查业务规则、HTTP 接口和层间依赖。运行时使用内存仓储和模拟支付，请使用测试数据。
