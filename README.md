# 苍穹外卖 · Spring Cloud 微服务版（sky-take-out-cloud）

基于「苍穹外卖」Spring Boot 单体项目重构拆分的 Spring Cloud 微服务架构实现。将原单体按业务边界拆分为 **1 个统一网关 + 6 个业务微服务 + 3 个公共底座模块**，通过 Nacos 实现服务注册发现与命名空间隔离，基于 OpenFeign 实现跨服务通信与用户上下文全链路透传。

---

## 一、系统架构图

```mermaid
flowchart TB
    Client["管理端 Web / 微信小程序 / Apifox"]
    Gateway["sky-gateway (:8080)<br/>双端 JWT 鉴权 · 动态路由 · WS 转发"]

    subgraph Services["业务微服务层 (Nacos namespace: sky)"]
        direction TB
        File["sky-file-service (:8090)<br/>阿里云 OSS 上传"]
        User["sky-user-service (:8091)<br/>登录 · 员工 · 用户 · 地址 · 店铺"]
        Product["sky-product-service (:8092)<br/>分类 · 菜品 · 套餐 · Redis 缓存"]
        Pay["sky-pay-service (:8093)<br/>微信支付预下单 · 退款 · 回调"]
        Trade["sky-trade-service (:8094)<br/>购物车 · 订单 · 定时任务 · WebSocket"]
        Data["sky-data-service (:8095)<br/>营业报表 · 工作台 · Excel 导出"]
    end

    subgraph Shared["公共底座层"]
        Common["sky-common<br/>Spring Boot 自动装配 · 拦截器 · AOP · JSON"]
        Api["sky-api + sky-pojo<br/>OpenFeign 契约 · DefaultFeignConfig"]
    end

    subgraph Infra["基础设施与外部依赖"]
        Nacos["Nacos (:8848)<br/>namespace: sky"]
        DB["MySQL (:3306) & Redis (:6379)"]
        Cloud["阿里云 OSS / 微信开放平台"]
    end

    Client -->|"HTTP / WebSocket"| Gateway
    Gateway -->|"lb:// + user-info"| File
    Gateway -->|"lb:// + user-info"| User
    Gateway -->|"lb:// + user-info"| Product
    Gateway -->|"lb:// + user-info"| Pay
    Gateway -->|"lb:// & lb:ws://"| Trade
    Gateway -->|"lb:// + user-info"| Data

    Trade -.->|"OpenFeign"| Product
    Trade -.->|"OpenFeign"| User
    Trade -.->|"OpenFeign"| Pay
    Pay -.->|"OpenFeign"| Trade
    Data -.->|"OpenFeign"| Trade
    Data -.->|"OpenFeign"| User
    Data -.->|"OpenFeign"| Product

    Services -.->|"自动装配 / Feign SDK"| Shared
    Gateway -.-> Nacos
    Services -.-> Nacos
    Services --> DB
    File --> Cloud
    User --> Cloud
    Pay --> Cloud
```

---

## 二、模块与端口规划

### 公共底座与网关

| 模块 | 端口 | 职责说明 |
|---|---:|---|
| `sky-pojo` | — | 实体类（Entity）、DTO、VO 统一模型定义 |
| `sky-common` | — | 工具类、常量、自定义异常，以及基于 `META-INF/spring.factories` + `@ConditionalOnClass` 的公共自动装配（拦截器、日期序列化、Redis、全局异常处理、AOP 自动填充） |
| `sky-api` | — | 跨服务 OpenFeign 客户端接口（`UserClient` / `ProductClient` / `PayClient` / `TradeClient`）与 `DefaultFeignConfig`（日志 + 请求头透传） |
| `sky-gateway` | `8080` | Spring Cloud Gateway（WebFlux）统一入口，负责路由转发与 `/admin/**`、`/user/**` 双端 JWT 校验 |

### 6 大业务微服务

| 服务名 | 端口 | 网关路由前缀 | 所属数据表 / 存储 | 对内 Feign 入口（不经网关暴露） |
|---|---:|---|---|---|
| `sky-file-service` | `8090` | `/admin/common/**` | 阿里云 OSS（无 DB） | — |
| `sky-user-service` | `8091` | `/admin/employee/**`<br/>`/user/user/**`<br/>`/user/addressBook/**`<br/>`/admin/shop/**`<br/>`/user/shop/**` | `employee`、`user`、`address_book`、Redis（营业状态） | `/internal/user/**` |
| `sky-product-service` | `8092` | `/admin/category/**`<br/>`/user/category/**`<br/>`/admin/dish/**`<br/>`/user/dish/**`<br/>`/admin/setmeal/**`<br/>`/user/setmeal/**` | `category`、`dish`、`dish_flavor`、`setmeal`、`setmeal_dish`、Redis（菜品/套餐缓存） | `/internal/product/**` |
| `sky-pay-service` | `8093` | `/notify/**` | 微信支付 APIv3（无 DB） | `/internal/pay/**` |
| `sky-trade-service` | `8094` | `/user/shoppingCart/**`<br/>`/user/order/**`<br/>`/admin/order/**`<br/>`/ws/**` (`lb:ws://`) | `shopping_cart`、`orders`、`order_detail` | `/internal/order/**` |
| `sky-data-service` | `8095` | `/admin/report/**`<br/>`/admin/workspace/**` | 无 DB（纯 Feign 聚合 + POI Excel 模板） | — |

---

## 三、核心技术栈

- **基础框架**：JDK 11 · Spring Boot `2.7.12` · Spring Cloud `2021.0.3` · Spring Cloud Alibaba `2021.0.4.0`
- **服务治理与调用**：Nacos（注册发现 + 共享配置 + 动态热更新 + `sky` 命名空间隔离） · Spring Cloud Gateway · OpenFeign + OkHttp · Spring Cloud LoadBalancer
- **数据与缓存**：MySQL 8（`mysql-connector-j`） · MyBatis `2.2.0` + PageHelper · Druid · Redis + Spring Cache
- **其他组件**：JWT（`jjwt`） · Hutool `5.8.11` · Knife4j `3.0.2` · WebSocket · Apache POI `3.16` · 阿里云 OSS · 微信支付 APIv3

---

## 四、关键架构设计

1. **双端统一鉴权与 `user-info` 全链路透传（三棒接力）**
   - **第 1 棒（网关）**：`AuthGlobalFilter` 按路径前缀区分管理端（Header `token`）与小程序端（Header `authentication`），分别用对应密钥验签；通过后将解析出的员工/用户 ID 覆盖写入 `user-info` 请求头转发下游。
   - **第 2 棒（下游服务）**：`sky-common` 自动装配的 `UserInfoInterceptor` 读取 `user-info` 存入 `BaseContext`（`ThreadLocal<Long>`），供业务 Service 和 `AutoFillAspect` 使用，并在 `afterCompletion` 中清理防内存泄漏。
   - **第 3 棒（跨服务 Feign）**：`sky-api` 中的 `DefaultFeignConfig` 注册 `RequestInterceptor`，在发起内部 HTTP 调用前将 `BaseContext` 中的 ID 写回 `user-info`，实现跨服务身份无缝延续。

2. **`sky-common` 条件自动装配（隔离 WebFlux 网关与 Servlet 微服务）**
   - `spring-webmvc`、`tomcat-embed-core`、`aspectjweaver`、`spring-boot-starter-data-redis` 在 `sky-common` 中均设为 `<scope>provided</scope>`；
   - `MvcConfig`、`GlobalExceptionHandler`（`@ConditionalOnClass(DispatcherServlet.class)`）、`AutoFillAspect`（`@ConditionalOnClass(Aspect.class)`）、`RedisConfiguration`（`@ConditionalOnClass(RedisConnectionFactory.class)`）按实际依赖按需生效，避免污染基于 WebFlux 的 `sky-gateway` 和无库服务 `sky-data-service`。

3. **外部接口与内部 Feign 契约解耦**
   - 面向前端的 Controller 统一位于 `/admin/**`、`/user/**`，返回 `Result<T>`；
   - 面向微服务的 `XxxInternalController` 统一位于 `/internal/**`，直接返回实体/VO 且不配置网关路由，防止外部直接访问内部统计或回调接口。

4. **Nacos 统一配置中心与动态热更新**
   - 在 `sky` 命名空间维护 3 份按需引入的共享配置（`shared-common.yaml`、`shared-jdbc.yaml`、`shared-jwt.yaml`）与网关专属配置 `sky-gateway.yaml`；
   - `sky-gateway.yaml` 支持不重启热更新网关鉴权白名单（`sky.auth.excludePaths`）；
   - `spring.application.name`、`spring.profiles.active`、`spring.main.*` 等早期引导参数保留在本地，避免早于 Nacos 配置合并导致失效。

5. **敏感配置隔离**
   - `.gitignore` 已忽略所有 `**/application-dev.yml` 与 `**/application-dev.yaml`，数据库密码、OSS AccessKey、微信支付商户密钥等均不进入 Git 仓库。

---

## 五、本地快速启动

### 1. 前置基础设施
- **MySQL**：本地 `:3306`，初始化 `sky_take_out` 数据库。
- **Redis**：本地 `:6379`（供 `sky-user-service` 店铺状态与 `sky-product-service` 缓存使用）。
- **Nacos**：启动 Nacos Server（`:8848`），在控制台创建命名空间（**命名空间 ID 必须显式填写 `sky`**），并在各服务 `bootstrap.yaml` 中核对 `server-addr`。

### 2. 在 Nacos `sky` 命名空间新建 4 份配置（格式均选 `YAML`，Group 默认 `DEFAULT_GROUP`）

| Data ID | 引用服务 | 核心内容 |
|---|---|---|
| `shared-common.yaml` | 6 个业务微服务（网关不引） | `spring.mvc.pathmatch.matching-strategy: ant_path_matcher`、`feign.okhttp.enabled: true`、`logging.level.com.sky.api.client: debug` |
| `shared-jdbc.yaml` | `user`、`product`、`trade` | Druid 数据源占位模板（`${sky.datasource.*}`）与 MyBatis 驼峰/XML/别名配置 |
| `shared-jwt.yaml` | `gateway`、`user`（`refresh: true`） | 双端 JWT 密钥、过期时间与请求头名（`token` / `authentication`） |
| `sky-gateway.yaml` | `gateway` 自动加载（默认热更新） | 网关鉴权放行白名单 `sky.auth.excludePaths`（`/admin/employee/login`、`/user/user/login`、`/user/shop/status`） |

<details>
<summary>点击展开 4 份 Nacos YAML 配置完整内容</summary>

**① `shared-common.yaml`**
```yaml
spring:
  mvc:
    pathmatch:
      matching-strategy: ant_path_matcher
  main:
    allow-circular-references: true

feign:
  okhttp:
    enabled: true

logging:
  level:
    com.sky.api.client: debug
```

**② `shared-jdbc.yaml`**
```yaml
spring:
  datasource:
    druid:
      driver-class-name: ${sky.datasource.driver-class-name}
      url: jdbc:mysql://${sky.datasource.host}:${sky.datasource.port}/${sky.datasource.database}?serverTimezone=Asia/Shanghai&useUnicode=true&characterEncoding=utf-8&zeroDateTimeBehavior=convertToNull&useSSL=false&allowPublicKeyRetrieval=true
      username: ${sky.datasource.username}
      password: ${sky.datasource.password}

mybatis:
  mapper-locations: classpath:mapper/*.xml
  type-aliases-package: com.sky.entity
  configuration:
    map-underscore-to-camel-case: true
```

**③ `shared-jwt.yaml`**
```yaml
sky:
  jwt:
    admin-secret-key: itcast
    admin-ttl: 14400000
    admin-token-name: token
    user-secret-key: ituser
    user-ttl: 14400000
    user-token-name: authentication
```

**④ `sky-gateway.yaml`**
```yaml
sky:
  auth:
    excludePaths:
      - /admin/employee/login
      - /user/user/login
      - /user/shop/status
```

</details>

### 3. 补充本地敏感配置（`application-dev.yaml`）
以下 5 个模块需在各自 `src/main/resources/` 下新建 `application-dev.yaml`（`sky-gateway` 与 `sky-data-service` 无需该文件）：

- **`sky-file-service`**：配置 `sky.alioss.*`（endpoint、access-key-id、access-key-secret、bucket-name）
- **`sky-user-service`**：配置 `sky.datasource.*`、`sky.redis.*`、`sky.wechat.*`（appid、secret）
- **`sky-product-service`**：配置 `sky.datasource.*`、`sky.redis.*`
- **`sky-pay-service`**：配置 `sky.wechat.*`（appid、mchid、mchSerialNo、privateKeyFilePath、apiV3Key、weChatPayCertFilePath、notifyUrl、refundNotifyUrl）
- **`sky-trade-service`**：配置 `sky.datasource.*`

示例片段（按需填入对应模块）：
```yaml
sky:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    host: localhost
    port: 3306
    database: sky_take_out
    username: root
    password: <your-mysql-password>
  redis:
    host: localhost
    port: 6379
    password:
    database: 0
```

### 4. 推荐启动顺序
1. 基础设施：MySQL → Redis → Nacos
2. 网关：`GatewayApplication`（`:8080`）
3. 无上游依赖服务：`FileApplication`（`:8090`）、`UserApplication`（`:8091`）、`ProductApplication`（`:8092`）
4. 聚合与协同服务：`PayApplication`（`:8093`）、`TradeApplication`（`:8094`）、`DataApplication`（`:8095`）

启动后打开 Nacos 控制台 → **服务管理 → 服务列表**，切换到 `sky` 命名空间，确认 7 个服务全部上线且健康实例数均为 `1` 即可通过 `http://localhost:8080` 联调。
