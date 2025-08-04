# 芋道框架 - 外卖模块 (yudao-module-takeout)

## 📖 模块介绍

基于芋道云(yudao-cloud)框架开发的外卖业务模块，包含商家管理、菜品管理、订单管理、营销活动等核心功能。

## 🏗️ 模块结构

```
yudao-module-takeout/
├── yudao-module-takeout-api/           # API 层，提供接口给其他模块
│   └── src/main/java/cn/iocoder/yudao/module/takeout/
│       ├── api/                        # 对外接口
│       │   └── merchant/
│       │       ├── MerchantApi.java   # 商家API接口
│       │       └── dto/               # 数据传输对象
│       └── enums/                     # 枚举类和错误码
│           └── ErrorCodeConstants.java
├── yudao-module-takeout-server/        # 服务层，具体业务实现
│   └── src/main/java/cn/iocoder/yudao/module/takeout/
│       ├── TakeoutServerApplication.java  # 启动类
│       ├── api/                       # API实现
│       ├── controller/                # 控制器
│       │   └── admin/
│       │       └── merchant/          # 商家管理接口
│       ├── dal/                       # 数据访问层
│       │   ├── dataobject/           # 数据对象(DO)
│       │   └── mysql/                # MySQL Mapper
│       └── service/                   # 业务服务层
│           └── merchant/              # 商家服务
└── README.md                          # 说明文档
```

## 🚀 快速开始

### 1. 添加依赖

在主项目的 `pom.xml` 中添加外卖模块依赖：

```xml
<modules>
    <!-- 其他模块 -->
    <module>yudao-module-takeout</module>
</modules>
```

### 2. 数据库初始化

执行 `yudao-外卖模块数据库设计.sql` 脚本，创建外卖模块相关数据表。

### 3. 配置权限

在芋道框架的系统管理中添加以下权限：

```
外卖管理
├── 商家管理
│   ├── takeout:merchant:query    (查询)
│   ├── takeout:merchant:create   (创建)
│   ├── takeout:merchant:update   (更新)
│   ├── takeout:merchant:delete   (删除)
│   └── takeout:merchant:export   (导出)
├── 菜品管理
│   ├── takeout:dish:query
│   ├── takeout:dish:create
│   ├── takeout:dish:update
│   └── takeout:dish:delete
└── 订单管理
    ├── takeout:order:query
    ├── takeout:order:create
    ├── takeout:order:update
    └── takeout:order:delete
```

### 4. 启动服务

如果作为独立微服务启动：
```bash
java -jar yudao-module-takeout-server.jar
```

如果集成到主应用中，直接启动主应用即可。

## 📋 核心功能

### 已实现功能 ✅

- **商家管理**：商家信息的增删改查、分页查询、Excel导出、API接口
- **取餐点管理**：取餐点的增删改查、分页查询、商家关联、地理位置管理
- **菜系分类管理**：菜系字典的增删改查、状态管理、排序功能
- **菜品管理**：完整的菜品CRUD、状态管理、评分系统、销量统计、推荐算法
- **饮品分类管理**：饮品字典的增删改查、规格管理、状态控制
- **商家菜系关联**：商家与菜系的关联管理、批量操作、自定义名称
- **订单管理**：完整的订单流程管理、状态流转、商家操作、用户查询
- **库存管理**：多维度库存控制、乐观锁防超卖、自动化库存管理
- **商家多媒体**：图片/视频/直播管理、内容审核、直播状态控制
- **错误码管理**：完整的错误码定义和异常处理
- **API接口**：提供给其他模块调用的API接口

### 开发中功能 🚧

- **营销活动**：优惠券系统、抽奖活动

### 计划功能 📅

- **数据报表**：销售统计、商家数据分析
- **消息通知**：订单状态变更通知
- **小程序接口**：用户端API接口开发

## 🔧 开发指南

### 代码规范

遵循芋道框架的代码规范：

1. **包命名**：`cn.iocoder.yudao.module.takeout`
2. **表命名**：统一前缀 `takeout_`
3. **权限命名**：格式 `takeout:模块:操作`
4. **错误码**：使用 `1-100-xxx-xxx` 段

### 新增业务模块

参考商家管理模块的实现：

1. **创建DO对象**：继承 `BaseDO`，使用MyBatis-Plus注解
2. **创建Mapper**：继承 `BaseMapperX`，实现自定义查询
3. **创建VO对象**：分别创建 `PageReqVO`、`SaveReqVO`、`RespVO`
4. **创建Service**：接口和实现类，包含业务逻辑和校验
5. **创建Controller**：RESTful接口，包含权限控制
6. **创建API**：对外提供的接口和实现

### 数据库操作

- 使用MyBatis-Plus的 `BaseMapperX` 进行数据操作
- 复杂查询使用 `LambdaQueryWrapperX`
- 分页查询使用 `PageResult<T>`

### 权限控制

- 在Controller方法上使用 `@PreAuthorize("@ss.hasPermission('takeout:xxx:xxx')")`
- 权限配置在系统管理的菜单管理中维护

## 🔌 API 接口

### 商家管理接口

```java
// 创建商家
POST /takeout/merchant/create

// 更新商家  
PUT /takeout/merchant/update

// 删除商家
DELETE /takeout/merchant/delete?id={id}

// 获取商家详情
GET /takeout/merchant/get?id={id}

// 分页查询商家
GET /takeout/merchant/page

// 导出商家Excel
GET /takeout/merchant/export-excel
```

### 取餐点管理接口

```java
// 创建取餐点
POST /takeout/delivery-point/create

// 更新取餐点
PUT /takeout/delivery-point/update

// 获取商家取餐点列表
GET /takeout/delivery-point/list-by-merchant?merchantId={merchantId}

// 分页查询取餐点
GET /takeout/delivery-point/page
```

### 菜品管理接口

```java
// 创建菜品
POST /takeout/dish/create

// 更新菜品
PUT /takeout/dish/update

// 获取商家菜品列表
GET /takeout/dish/list-by-merchant?merchantId={merchantId}

// 获取推荐菜品列表
GET /takeout/dish/recommended-list?merchantId={merchantId}&limit=10

// 更新菜品状态
PUT /takeout/dish/update-status?id={id}&status={status}

// 更新菜品评分
PUT /takeout/dish/update-rating?id={id}&rating={rating}
```

### 订单管理接口

```java
// 根据订单号查询
GET /takeout/order/get-by-no?orderNo={orderNo}

// 商家接单
PUT /takeout/order/accept?id={id}

// 制作完成
PUT /takeout/order/finish-preparing?id={id}

// 取消订单
PUT /takeout/order/cancel?id={id}&cancelReason={reason}

// 获取用户订单列表
GET /takeout/order/list-by-user?userId={userId}
```

### 饮品分类管理接口

```java
// 创建饮品分类
POST /takeout/beverage-category/create

// 获取启用的饮品分类列表
GET /takeout/beverage-category/simple-list
```

### 商家菜系关联接口

```java
// 创建菜系关联
POST /takeout/merchant-cuisine/create

// 批量创建关联
POST /takeout/merchant-cuisine/batch-create?merchantId={merchantId}

// 获取商家菜系列表
GET /takeout/merchant-cuisine/list-by-merchant?merchantId={merchantId}
```

### 库存管理接口

```java
// 扣减库存（下单时）
POST /takeout/dish-inventory/decrease-stock

// 增加库存（取消订单时）
POST /takeout/dish-inventory/increase-stock

// 预留库存（支付前）
POST /takeout/dish-inventory/reserve-stock

// 释放预留库存
POST /takeout/dish-inventory/release-reserved-stock

// 检查库存是否充足
GET /takeout/dish-inventory/check-available

// 获取低库存预警列表
GET /takeout/dish-inventory/low-stock-list?merchantId={merchantId}&threshold=10

// 初始化菜品库存
POST /takeout/dish-inventory/init-dish-inventory
```

### 商家多媒体接口

```java
// 创建多媒体内容
POST /takeout/merchant-media/create

// 获取商家多媒体列表
GET /takeout/merchant-media/list-by-merchant?merchantId={merchantId}

// 获取指定类型多媒体
GET /takeout/merchant-media/list-by-merchant-type?merchantId={merchantId}&mediaType=1

// 获取直播列表
GET /takeout/merchant-media/live-list?liveStatus=1

// 审核通过/拒绝
PUT /takeout/merchant-media/approve?id={id}
PUT /takeout/merchant-media/reject?id={id}&reason={reason}

// 开始/结束直播
PUT /takeout/merchant-media/start-live?id={id}
PUT /takeout/merchant-media/end-live?id={id}

// 自动直播管理
POST /takeout/merchant-media/auto-start-scheduled-live
POST /takeout/merchant-media/auto-end-expired-live
```

### 对外API接口

```java
// 获取商家信息（供其他模块调用）
MerchantRespDTO getMerchant(Long id)

// 校验商家是否存在
void validateMerchant(Long id)
```

## 🧪 测试

### 单元测试

```bash
# 运行测试
mvn test

# 运行指定测试类
mvn test -Dtest=MerchantServiceTest
```

### 集成测试

启动应用后可通过Swagger文档进行接口测试：
- 访问：http://localhost:48084/doc.html

## 📊 监控告警

集成芋道框架的监控能力：

- **应用监控**：Spring Boot Actuator
- **链路追踪**：集成到框架链路追踪系统  
- **日志监控**：业务日志和错误日志
- **性能监控**：接口响应时间、数据库操作耗时

## 🚀 部署

### Docker部署

```dockerfile
FROM openjdk:8-jre-slim
COPY yudao-module-takeout-server.jar app.jar
EXPOSE 48084
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### 传统部署

```bash
# 编译打包
mvn clean package -DskipTests

# 启动应用
java -jar target/yudao-module-takeout-server.jar
```

## 🤝 贡献指南

1. Fork 项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 打开 Pull Request

## 📄 许可证

本项目基于 MIT 许可证开源 - 查看 [LICENSE](LICENSE) 文件了解详情

## 📞 技术支持

- 芋道源码官网：https://www.iocoder.cn/
- 芋道框架文档：https://doc.iocoder.cn/
- GitHub：https://github.com/YunaiV/ruoyi-vue-pro

---

**注意**：本模块基于芋道云框架开发，确保已正确安装和配置芋道框架环境。