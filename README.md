# DesignPattern — 152 种设计模式 Maven 聚合教学项目

## 目录

- [一、项目简介](#一项目简介)
- [二、项目特色](#二项目特色)
- [三、152 种设计模式一览](#三152-种设计模式一览)
- [四、152 种模式类图](#四152-种模式类图)
  - [4.1 创建型(8 张)](#41-创建型8-张)
  - [4.2 结构型(7 张)](#42-结构型7-张)
  - [4.3 行为型(12 张)](#43-行为型12-张)
  - [4.4 J2EE 模式(20 张)](#44-j2ee-模式20-张)
  - [4.5 扩展模式(105 张)](#45-扩展模式105-张)
- [五、152 种模式详解](#五152-种模式详解)
  - [5.1 创建型(8 种)](#51-创建型8-种)
  - [5.2 结构型(7 种)](#52-结构型7-种)
  - [5.3 行为型(12 种)](#53-行为型12-种)
  - [5.4 J2EE 模式(20 种)](#54-j2ee-模式20-种)
  - [5.5 扩展模式(105 种)](#55-扩展模式105-种)
- [六、环境要求](#六环境要求)
- [七、快速开始](#七快速开始)
- [八、项目结构](#八项目结构)
- [九、注释阅读指南](#九注释阅读指南)
- [十、学习路线建议](#十学习路线建议)
- [十一、注意事项](#十一注意事项)

## 一、项目简介

本项目是**面向初学者的设计模式教学代码库**,完整实现了 **GoF 23 种经典设计模式 + 4 种经典变体(多例、简单工厂、单态、无环访问者)+ J2EE 20 种企业模式 + 105 种工程实践中高频使用的扩展模式**(覆盖 PoEAA、POSA 并发、云原生、DDD、游戏编程、企业集成等谱系),共 **152 个 Maven 子模块**,每个模块即一种设计模式,可独立编译、独立运行。

项目定位是"**看得懂的源码**":每一份源码都配有体系化的中文注释——类注释讲清"角色、类结构、设计思路、适用场景、通俗理解",方法注释说明职责与参数,行注释解释"每一步在做什么、为什么这么做"。即使没有任何设计模式基础的读者,也能顺着注释读懂每一个模式。

- 技术栈:Java 8 语法(在 JDK 17 环境下以 `--release 8` 编译验证)、Spring Boot 2.7.18 管理依赖(仅用于注释中对照讲解,代码本身只使用 JDK 标准库)
- 工程形态:Maven 聚合工程,父 POM `com.example:designpattern:1.0.0` 统一管理 152 个子模块

## 二、项目特色

1. **一模式一模块**:每个模式独立成 Maven 模块,单独编译运行,互不依赖
2. **体系化注释**:每个类都包含以下完整的注释段落(详见[注释阅读指南](#九注释阅读指南)):
   - 【角色】该类在模式中扮演什么角色(如"抽象工厂 AbstractFactory")
   - 【类结构】该类与同模块其他类如何协作(谁创建它、谁调用它、它实现/继承谁)
   - 【设计思路】为什么这样设计、解决了什么痛点
   - 【适用场景】什么情况下使用该类,并对照 Spring 等真实框架
   - 【通俗理解】一句生活化类比,零基础也能秒懂
3. **可运行演示**:每个模块都有 `XxxDemo` 入口类,`main` 方法按步骤演示该模式的核心特征,每一步都有行注释点明"演示了模式的哪个特性"
4. **内部类已全部拆分为独立类**:项目曾以内部类方式承载部分角色,现已全部拆分为独立顶层类,每个模式角色一个文件,更贴近真实工程写法、便于单独学习
5. **一模式多变体**:每个模式模块都包含多种实现变体(如单例含饿汉/懒汉双检锁/枚举/静态内部类四种写法),Demo 中逐一演示,对比着学理解更深
6. **一模式一图**:README 内嵌全部 152 张 Mermaid 类图(见[第四节](#四152-种模式类图)),类名与模块源码一一对应,读源码前先看图建立结构感

## 三、152 种设计模式一览

### 创建型(8 种)——解决"对象怎么创建"的问题

| # | 中文名 | 英文名 | 模块目录 | 通俗类比 | 演示入口 |
|---|---|---|---|---|---|
| 1 | 单例模式 | Singleton | design-pattern-singleton | 全公司只有一个公章,谁要用都来盖 | `SingletonDemo` |
| 2 | 多例模式 | Multiton | design-pattern-multiton | 多个保险柜各配专属钥匙,同钥匙开同柜 | `MultitonDemo` |
| 3 | 简单工厂模式 | Simple Factory | design-pattern-simple-factory | 按菜单点菜,厨房照菜名统一出菜 | `SimpleFactoryDemo` |
| 4 | 工厂方法模式 | Factory Method | design-pattern-factory-method | 去饭店点菜,只需说菜名,不用管后厨怎么做 | `FactoryMethodDemo` |
| 5 | 抽象工厂模式 | Abstract Factory | design-pattern-abstract-factory | 点套餐,整套口味由商家统一保证配套 | `AbstractFactoryDemo` |
| 6 | 建造者模式 | Builder | design-pattern-builder | 组装电脑:装配顺序固定,部件品牌随意选 | `BuilderDemo` |
| 7 | 原型模式 | Prototype | design-pattern-prototype | 复印机复印文件:原件不动,快速复制一份 | `PrototypeDemo` |
| 8 | 单态模式 | Monostate | design-pattern-monostate | 多块公告板,贴的是同一张纸 | `MonostateDemo` |

### 结构型(7 种)——解决"类与对象怎么组合"的问题

| # | 中文名 | 英文名 | 模块目录 | 通俗类比 | 演示入口 |
|---|---|---|---|---|---|
| 9 | 适配器模式 | Adapter | design-pattern-adapter | 出国电源转换插头,让国内插头插进国外插座 | `AdapterDemo` |
| 10 | 桥接模式 | Bridge | design-pattern-bridge | 遥控器与电视分开,换电视不用换遥控器 | `BridgeDemo` |
| 11 | 组合模式 | Composite | design-pattern-composite | 文件夹套文件夹,统一"打开看一遍"统计大小 | `CompositeDemo` |
| 12 | 装饰器模式 | Decorator | design-pattern-decorator | 奶茶加珍珠、加椰果,加料后还是那杯奶茶 | `DecoratorDemo` |
| 13 | 外观模式 | Facade | design-pattern-facade | 一键开关机,内部硬件自动按顺序启停 | `FacadeDemo` |
| 14 | 享元模式 | Flyweight | design-pattern-flyweight | 共享单车:同一辆车大家轮流骑 | `FlyweightDemo` |
| 15 | 代理模式 | Proxy | design-pattern-proxy | 明星经纪人:邀约先找经纪人,由他决定接不接 | `ProxyDemo` |

### 行为型(12 种)——解决"对象之间怎么交互"的问题

| # | 中文名 | 英文名 | 模块目录 | 通俗类比 | 演示入口 |
|---|---|---|---|---|---|
| 16 | 责任链模式 | Chain of Responsibility | design-pattern-chain-of-responsibility | 层层审批请假条,批不了就往上级传 | `ChainOfResponsibilityDemo` |
| 17 | 命令模式 | Command | design-pattern-command | 餐厅点菜:订单交给服务员,后厨照单做菜 | `CommandDemo` |
| 18 | 解释器模式 | Interpreter | design-pattern-interpreter | 计算器算 1+2:拆成语法树,数字是叶子 | `InterpreterDemo` |
| 19 | 迭代器模式 | Iterator | design-pattern-iterator | 遥控器换台:按"下一个"键,不关心电视内部 | `IteratorDemo` |
| 20 | 中介者模式 | Mediator | design-pattern-mediator | 微信群聊:消息发群里,不必知道每个人微信号 | `MediatorDemo` |
| 21 | 备忘录模式 | Memento | design-pattern-memento | 游戏存档/读档:存档是快照,本身不允许篡改 | `MementoDemo` |
| 22 | 观察者模式 | Observer | design-pattern-observer | 微信公众号:关注后自动收推送,取关后不再收 | `ObserverDemo` |
| 23 | 状态模式 | State | design-pattern-state | 红绿灯:同一盏灯,状态不同行为完全不同 | `StateDemo` |
| 24 | 策略模式 | Strategy | design-pattern-strategy | 去机场:打车、地铁、大巴,按情况选一种 | `StrategyDemo` |
| 25 | 模板方法模式 | Template Method | design-pattern-template-method | 泡茶与冲咖啡:流程一样,只有中间放什么不同 | `TemplateMethodDemo` |
| 26 | 访问者模式 | Visitor | design-pattern-visitor | 体检中心:医生上门体检,新增检查项不改医生 | `VisitorDemo` |
| 27 | 无环访问者模式 | Acyclic Visitor | design-pattern-acyclic-visitor | 新增体检项目,不必改总医生名册 | `AcyclicVisitorDemo` |

### J2EE 模式(20 种)——企业级分层架构中的经典套路

| # | 中文名 | 英文名 | 模块目录 | 通俗类比 | 演示入口 |
|---|---|---|---|---|---|
| 28 | MVC 模式 | MVC | design-pattern-mvc | 餐厅分工:后厨做菜、服务员端菜、经理接单 | `MvcDemo` |
| 29 | 视图助手模式 | View Helper | design-pattern-view-helper | 视图只管端盘子,配菜交给助手 | `ViewHelperDemo` |
| 30 | 业务代表模式 | Business Delegate | design-pattern-business-delegate | 公司前台:客户只找前台,由前台联系部门 | `BusinessDelegateDemo` |
| 31 | 会话外观模式 | Session Facade | design-pattern-session-facade | 大堂经理一个窗口办完所有手续 | `SessionFacadeDemo` |
| 32 | 组合实体模式 | Composite Entity | design-pattern-composite-entity | 钱包整存整取:零钱装一起,一次存取 | `CompositeEntityDemo` |
| 33 | 数据访问对象模式 | DAO | design-pattern-dao | 前台点餐:只对服务员说"来碗面",后厨怎么做不管 | `DaoDemo` |
| 34 | 前端控制器模式 | Front Controller | design-pattern-front-controller | 酒店大堂前台:所有客人先到前台统一分派 | `FrontControllerDemo` |
| 35 | 拦截过滤器模式 | Intercepting Filter | design-pattern-intercepting-filter | 机场安检:过证件检查、安检门,全通过才放行 | `InterceptingFilterDemo` |
| 36 | 服务定位器模式 | Service Locator | design-pattern-service-locator | 114 查号台:查过的号码记在小本本上 | `ServiceLocatorDemo` |
| 37 | 传输对象模式 | Transfer Object | design-pattern-transfer-object | 外卖打包:饭菜一次装盒,一次送到 | `TransferObjectDemo` |
| 38 | 值列表处理器模式 | Value List Handler | design-pattern-value-list-handler | 取餐按页端,一次只端一托盘 | `ValueListHandlerDemo` |
| 39 | 分派视图模式 | Dispatcher View | design-pattern-dispatcher-view | 前台按房号把客人带到对应柜台 | `DispatcherViewDemo` |
| 40 | 服务到工作者模式 | Service to Worker | design-pattern-service-to-worker | 总台分派、服务员端盘、助手配菜三件套 | `ServiceToWorkerDemo` |
| 41 | 应用服务模式 | Application Service | design-pattern-application-service | 项目经理只排流程,不替员工干活 | `ApplicationServiceDemo` |
| 42 | 业务对象模式 | Business Object | design-pattern-business-object | 智能存钱罐,自己拒绝不合理操作 | `BusinessObjectDemo` |
| 43 | 页面控制器模式 | Page Controller | design-pattern-page-controller | 每个房间配一个专属管家 | `PageControllerDemo` |
| 44 | 模板视图模式 | Template View | design-pattern-template-view | 合同模板留空,签约时填名字 | `TemplateViewDemo` |
| 45 | 复合视图模式 | Composite View | design-pattern-composite-view | 积木拼出整页网页,改一处不用重拼全部 | `CompositeViewDemo` |
| 46 | 服务激活器模式 | Service Activator | design-pattern-service-activator | 传送带感应器,货到自动触发加工 | `ServiceActivatorDemo` |
| 47 | Web 服务代理模式 | Web Service Broker | design-pattern-web-service-broker | 旅行社代售景区门票,游客只见统一票据 | `WebServiceBrokerDemo` |

### 扩展模式(105 种)——工程实践中高频使用的补充模式

#### 架构与设计类(77 种)

| # | 中文名 | 英文名 | 模块目录 | 通俗类比 | 演示入口 |
|---|---|---|---|---|---|
| 48 | 空对象模式 | Null Object | design-pattern-null-object | 空壳访客卡:没登记也发张空卡,统一刷卡不用判空 | `NullObjectDemo` |
| 49 | 对象池模式 | Object Pool | design-pattern-object-pool | 共享充电宝柜:借走用完归还,下一个人接着用 | `ObjectPoolDemo` |
| 50 | 回调模式 | Callback | design-pattern-callback | 快递到付:留个电话,包裹到了打给你 | `CallbackDemo` |
| 51 | 规格模式 | Specification | design-pattern-specification | 组合筛选条件:条件像积木,与/或/非随意拼 | `SpecificationDemo` |
| 52 | 注册表模式 | Registry | design-pattern-registry | 公司通讯录:登记一次,全公司按名查找 | `RegistryDemo` |
| 53 | 仓储模式 | Repository | design-pattern-repository | 图书馆书库:借还书只找管理员,不自己进库房翻 | `RepositoryDemo` |
| 54 | 工作单元模式 | Unit of Work | design-pattern-unit-of-work | 批量下单:购物车先攒着一起结算,一件失败整单取消 | `UnitOfWorkDemo` |
| 55 | 流式接口模式 | Fluent Interface | design-pattern-fluent-interface | 点奶茶口令:"大杯、少冰、三分糖、加珍珠"一口气说完 | `FluentInterfaceDemo` |
| 56 | 依赖注入模式 | Dependency Injection | design-pattern-dependency-injection | 乐高按图纸自动组装,不再手捏零件 | `DependencyInjectionDemo` |
| 57 | 数据映射器模式 | Data Mapper | design-pattern-data-mapper | 翻译官,实体语言与数据库语言互译 | `DataMapperDemo` |
| 58 | 身份映射模式 | Identity Map | design-pattern-identity-map | 同一个人只办一张会员卡,查卡不翻档案 | `IdentityMapDemo` |
| 59 | 活动记录模式 | Active Record | design-pattern-active-record | 随身账本,自己记自己查 | `ActiveRecordDemo` |
| 60 | 断路器模式 | Circuit Breaker | design-pattern-circuit-breaker | 保险丝熔断,短路时快速切断 | `CircuitBreakerDemo` |
| 61 | 重试模式 | Retry | design-pattern-retry | 打电话占线,隔一会儿再拨 | `RetryDemo` |
| 62 | 黑板模式 | Blackboard | design-pattern-blackboard | 专家会诊,各自在黑板上写见解 | `BlackboardDemo` |
| 63 | 委派模式 | Delegation | design-pattern-delegation | 领导把活派给专员,自己只签字 | `DelegationDemo` |
| 64 | 查询对象模式 | Query Object | design-pattern-query-object | 外卖筛选,组合条件一次说清 | `QueryObjectDemo` |
| 65 | 标记接口模式 | Marker Interface | design-pattern-marker-interface | 会员贴纸,贴上才能进 VIP 区 | `MarkerInterfaceDemo` |
| 66 | 特性开关模式 | Feature Flag | design-pattern-feature-flag | 电闸开关,一键切换新旧电路 | `FeatureFlagDemo` |
| 67 | 命令查询职责分离模式 | CQRS | design-pattern-cqrs | 进销存分账本,记账的不管查账的 | `CqrsDemo` |
| 68 | MVP 模式 | MVP | design-pattern-mvp | 主持人串联嘉宾与观众,互相不直接接触 | `MvpDemo` |
| 69 | MVVM 模式 | MVVM | design-pattern-mvvm | 声控灯,数据一变化界面自动亮 | `MvvmDemo` |
| 70 | 游戏循环模式 | Game Loop | design-pattern-game-loop | 放映机循环,一帧一帧播 | `GameLoopDemo` |
| 71 | 双缓冲模式 | Double Buffer | design-pattern-double-buffer | 话剧换幕,后台备好前台才切换 | `DoubleBufferDemo` |
| 72 | 组件模式 | Component | design-pattern-component | 乐高拼人,能力组件随便换 | `ComponentDemo` |
| 73 | 类型对象模式 | Type Object | design-pattern-type-object | 怪物图鉴,数据驱动新物种 | `TypeObjectDemo` |
| 74 | 货币模式 | Money | design-pattern-money | 钱包里的钱,拒绝浮点数 | `MoneyDemo` |
| 75 | 表数据网关模式 | Table Data Gateway | design-pattern-table-data-gateway | 每张表一个专属服务窗口 | `TableDataGatewayDemo` |
| 76 | 行数据网关模式 | Row Data Gateway | design-pattern-row-data-gateway | 每行数据一个记录员 | `RowDataGatewayDemo` |
| 77 | 乐观离线锁模式 | Optimistic Offline Lock | design-pattern-optimistic-offline-lock | 保存时对版本号,别人改过就提醒 | `OptimisticOfflineLockDemo` |
| 78 | 插件模式 | Plugin | design-pattern-plugin | 浏览器扩展,装上即用 | `PluginDemo` |
| 79 | 事件溯源模式 | Event Sourcing | design-pattern-event-sourcing | 银行流水账,余额靠回放 | `EventSourcingDemo` |
| 80 | 绞杀者模式 | Strangler Fig | design-pattern-strangler-fig | 绞杀榕慢慢缠死老树 | `StranglerFigDemo` |
| 81 | 管道过滤器模式 | Pipes and Filters | design-pattern-pipes-and-filters | 流水线工序,每道只做一件事 | `PipesAndFiltersDemo` |
| 82 | 微内核模式 | Microkernel | design-pattern-microkernel | 内核只管调度,功能全是插件 | `MicrokernelDemo` |
| 83 | 主从模式 | Master-Slave | design-pattern-master-slave | 包工头拆活派工,汇总工人成果 | `MasterSlaveDemo` |
| 84 | API 网关模式 | API Gateway | design-pattern-api-gateway | 商场总服务台,统一接单分派 | `ApiGatewayDemo` |
| 85 | 分布式事务模式 | Saga | design-pattern-saga | 接力搬箱,摔倒就按记录复原 | `SagaDemo` |
| 86 | 超时模式 | Timeout | design-pattern-timeout | 催菜,超时就放弃不傻等 | `TimeoutDemo` |
| 87 | 缓存旁路模式 | Cache-Aside | design-pattern-cache-aside | 先翻小词典,没有才查大词典 | `CacheAsideDemo` |
| 88 | 事件总线模式 | Event Bus | design-pattern-event-bus | 公司广播站,按频道发消息 | `EventBusDemo` |
| 89 | 记忆化模式 | Memoization | design-pattern-memoization | 背单词小本本,背过的直接翻 | `MemoizationDemo` |
| 90 | 角色对象模式 | Role Object | design-pattern-role-object | 同一人,在公司是经理、在图书馆是读者 | `RoleObjectDemo` |
| 91 | 代理架构模式 | Broker | design-pattern-broker | 房产中介,买卖双方不见面 | `BrokerDemo` |
| 92 | 服务注册发现模式 | Service Discovery | design-pattern-service-discovery | 黄页+114 查号台 | `ServiceDiscoveryDemo` |
| 93 | 边车模式 | Sidecar | design-pattern-sidecar | 摩托车边斗,分担日志监控杂务 | `SidecarDemo` |
| 94 | 调度器模式 | Scheduler | design-pattern-scheduler | 行政值班表,到点自动执行 | `SchedulerDemo` |
| 95 | 懒加载模式 | Lazy Load | design-pattern-lazy-load | 点外卖到店取,开口才现做 | `LazyLoadDemo` |
| 96 | 元数据映射模式 | Metadata Mapping | design-pattern-metadata-mapping | 自动挡汽车,看挡位表自动换挡 | `MetadataMappingDemo` |
| 97 | 服务桩模式 | Service Stub | design-pattern-service-stub | 样板间,真楼没盖好先用它联调 | `ServiceStubDemo` |
| 98 | 命令处理器模式 | Command Processor | design-pattern-command-processor | 餐厅打单机,订单排队慢慢做 | `CommandProcessorDemo` |
| 99 | 两步视图模式 | Two Step View | design-pattern-two-step-view | 先排版成稿件,再印刷成报纸或网页 | `TwoStepViewDemo` |
| 100 | 记录集模式 | Record Set | design-pattern-record-set | Excel 表格加游标,逐行取数 | `RecordSetDemo` |
| 101 | 嵌入值模式 | Embedded Value | design-pattern-embedded-value | 收货地址一个对象,平铺存进表格 | `EmbeddedValueDemo` |
| 102 | 隐式锁模式 | Implicit Lock | design-pattern-implicit-lock | 银行防弹玻璃,保护由银行提供 | `ImplicitLockDemo` |
| 103 | 悲观离线锁模式 | Pessimistic Offline Lock | design-pattern-pessimistic-offline-lock | 借书登记,借出期间别人不能借 | `PessimisticOfflineLockDemo` |
| 104 | 层超类型模式 | Layer Supertype | design-pattern-layer-supertype | 同层员工统一工牌模板 | `LayerSupertypeDemo` |
| 105 | 表示抽象控制模式 | PAC | design-pattern-pac | 公司上下级汇报线,层层三元组 | `PacDemo` |
| 106 | 分层架构模式 | Layers | design-pattern-layers | 写字楼分层,客户只找业务层 | `LayersDemo` |
| 107 | 反射模式 | Reflection | design-pattern-reflection | X 光机,透视并操作任意对象 | `ReflectionDemo` |
| 108 | 转发器接收器模式 | Forwarder-Receiver | design-pattern-forwarder-receiver | 物流转运站,发货收货各司其职 | `ForwarderReceiverDemo` |
| 109 | 客户端分派服务器模式 | Client-Dispatcher-Server | design-pattern-client-dispatcher-server | 114 总机,按业务转接部门 | `ClientDispatcherServerDemo` |
| 110 | 视图处理器模式 | View Handler | design-pattern-view-handler | 手机多任务窗口,统一管理开切换关 | `ViewHandlerDemo` |
| 111 | 组件配置器模式 | Component Configurator | design-pattern-component-configurator | 机房热插拔,不关机装卸组件 | `ComponentConfiguratorDemo` |
| 112 | 包装外观模式 | Wrapper Facade | design-pattern-wrapper-facade | 傻瓜相机,一键拍照 | `WrapperFacadeDemo` |
| 113 | 子类沙盒模式 | Subclass Sandbox | design-pattern-subclass-sandbox | 乐高图纸,固定积木自由搭 | `SubclassSandboxDemo` |
| 114 | 更新方法模式 | Update Method | design-pattern-update-method | 运动会入场式,统一节拍各自动作 | `UpdateMethodDemo` |
| 115 | BFF 模式 | Backend for Frontend | design-pattern-bff | 自助餐定制取餐台,每个前端配一个 | `BffDemo` |
| 116 | 大使模式 | Ambassador | design-pattern-ambassador | 驻外大使馆,代办一切杂务 | `AmbassadorDemo` |
| 117 | 防腐层模式 | Anti-Corruption Layer | design-pattern-anti-corruption-layer | 海关边检,外部土话统一翻译 | `AntiCorruptionLayerDemo` |
| 118 | 领域事件模式 | Domain Event | design-pattern-domain-event | 内网公告,事实发生自动通知相关部门 | `DomainEventDemo` |
| 119 | 幂等消费模式 | Idempotent Consumer | design-pattern-idempotent-consumer | 重复快递短信,只取第一条办事 | `IdempotentConsumerDemo` |
| 120 | 事务发件箱模式 | Transactional Outbox | design-pattern-transactional-outbox | 寄信回执一次办好,邮递员再投 | `TransactionalOutboxDemo` |
| 121 | 消息路由模式 | Message Router | design-pattern-message-router | 快递分拣机,按面单分流 | `MessageRouterDemo` |
| 122 | 拆分聚合模式 | Splitter-Aggregator | design-pattern-splitter-aggregator | 大锅菜拆单分档口,最后拼回 | `SplitterAggregatorDemo` |
| 123 | 死信队列模式 | Dead Letter Queue | design-pattern-dead-letter-queue | 邮政死信处,失败信件集中处理 | `DeadLetterQueueDemo` |
| 124 | 空间分区模式 | Spatial Partition | design-pattern-spatial-partition | 地图网格,查附近只扫邻居格 | `SpatialPartitionDemo` |

#### 并发与对象管理类(28 种)

| # | 中文名 | 英文名 | 模块目录 | 通俗类比 | 演示入口 |
|---|---|---|---|---|---|
| 125 | 工作者线程模式 | Worker Thread | design-pattern-worker-thread | 银行柜台:客户排队,固定几个柜员轮流叫号 | `WorkerThreadDemo` |
| 126 | 阻止模式 | Balking | design-pattern-balking | 自动保存:文件没改过就不保存,避免重复劳动 | `BalkingDemo` |
| 127 | 不可变对象模式 | Immutable | design-pattern-immutable | 出厂封条:造好即封死,谁也改不了,共享自然安全 | `ImmutableDemo` |
| 128 | 懒初始化模式 | Lazy Initialization | design-pattern-lazy-initialization | 按需买菜:做饭时才去买,而不是大清早囤一冰箱 | `LazyInitDemo` |
| 129 | 保护性暂挂模式 | Guarded Suspension | design-pattern-guarded-suspension | 餐厅上菜:菜没好就等着,好了才端走 | `GuardedSuspensionDemo` |
| 130 | 读写锁模式 | Read-Write Lock | design-pattern-read-write-lock | 黑板报:大家同时看没问题,要改时一个人改 | `ReadWriteLockDemo` |
| 131 | 生产者消费者模式 | Producer-Consumer | design-pattern-producer-consumer | 流水线:前道工序放上传送带,后道工序按节奏取 | `ProducerConsumerDemo` |
| 132 | 主动对象模式 | Active Object | design-pattern-active-object | 委托代办:写便签交给助理,自己先去干别的 | `ActiveObjectDemo` |
| 133 | 承诺模式 | Future/Promise | design-pattern-future-promise | 外卖取餐凭证,拿到凭证先干别的 | `FuturePromiseDemo` |
| 134 | 两阶段终止模式 | Two-Phase Termination | design-pattern-two-phase-termination | 请停一下,干完手头活再确认退出 | `TwoPhaseTerminationDemo` |
| 135 | 线程特有存储模式 | Thread-Specific Storage | design-pattern-thread-specific-storage | 每人一个储物柜,存取互不干扰 | `ThreadSpecificStorageDemo` |
| 136 | 每消息一线程模式 | Thread-Per-Message | design-pattern-thread-per-message | 接一单派一个店员,老板继续接单 | `ThreadPerMessageDemo` |
| 137 | 反应器模式 | Reactor | design-pattern-reactor | 酒店前台,单线程事件循环逐个分发 | `ReactorDemo` |
| 138 | 半同步半异步模式 | Half-Sync/Half-Async | design-pattern-half-sync-half-async | 引导员取号,柜台按号办理 | `HalfSyncHalfAsyncDemo` |
| 139 | 脏标记模式 | Dirty Flag | design-pattern-dirty-flag | 改了才自动保存,没改不白费功夫 | `DirtyFlagDemo` |
| 140 | 事件队列模式 | Event Queue | design-pattern-event-queue | 游戏事件总线,先进先出按序处理 | `EventQueueDemo` |
| 141 | 管程模式 | Monitor Object | design-pattern-monitor-object | 银行柜台,一次一人,其余排队 | `MonitorObjectDemo` |
| 142 | 写时复制模式 | Copy-on-Write | design-pattern-copy-on-write | 公告名单,改时复制换新,读者永远看稳定版 | `CopyOnWriteDemo` |
| 143 | 分治并发模式 | Fork/Join | design-pattern-fork-join | 大砖掰两半,掰不动了自己搬再汇总 | `ForkJoinDemo` |
| 144 | 领导者跟随模式 | Leader-Follower | design-pattern-leader-follower | 轮值小组长,来活时一个人带头 | `LeaderFollowerDemo` |
| 145 | 屏障模式 | Barrier | design-pattern-barrier | 春游集合,人到齐才发车 | `BarrierDemo` |
| 146 | 令牌桶限流模式 | Token Bucket | design-pattern-token-bucket | 景区匀速放号,凭号入园 | `TokenBucketDemo` |
| 147 | 舱壁隔离模式 | Bulkhead | design-pattern-bulkhead | 船舱隔水,一舱进水不连累全船 | `BulkheadDemo` |
| 148 | 前摄器模式 | Proactor | design-pattern-proactor | 快递柜到件通知,完成事件驱动 | `ProactorDemo` |
| 149 | 域锁模式 | Scoped Locking | design-pattern-scoped-locking | 进门自动锁,出门自动开 | `ScopedLockingDemo` |
| 150 | 线程安全接口模式 | Thread-Safe Interface | design-pattern-thread-safe-interface | 自动门,锁藏在门内 | `ThreadSafeInterfaceDemo` |
| 151 | 异步完成令牌模式 | Asynchronous Completion Token | design-pattern-asynchronous-completion-token | 干洗取衣牌,凭牌取衣 | `AsynchronousCompletionTokenDemo` |
| 152 | 背压模式 | Backpressure | design-pattern-backpressure | 流水线节拍,下游慢上游缓 | `BackpressureDemo` |

## 四、152 种模式类图

> 图例说明:类图使用 Mermaid classDiagram 语法(GitHub 与 IDEA 均可渲染)。`<<interface>>` 表示接口、`<<abstract>>` 表示抽象类、`<<enumeration>>` 表示枚举、`<<注解>>` 表示注解,具体类标注中文角色;连线含义:`..|>` 实现接口、`--|>` 继承、`o--` 聚合(持有引用)、`*--` 组合(创建并独占)、`..>` 依赖(调用);关系线尾部的 ` : 中文标签` 说明两者关系。类名与模块源码一一对应,`XxxDemo` 演示入口不画入图内。

### 4.1 创建型(8 张)

#### 1. 单例模式(Singleton)

```mermaid
classDiagram
    class EagerSingleton {
        <<具体单例-饿汉式>>
    }
    class LazySingleton {
        <<具体单例-懒汉式-双检锁>>
    }
    class HolderSingleton {
        <<具体单例-静态内部类式>>
    }
    class SingletonHolder {
        <<静态内部类>>
    }
    class EnumSingleton {
        <<enumeration>>
        <<具体单例-枚举式>>
    }

    HolderSingleton *-- SingletonHolder : 持有唯一实例
```

> 读图提示:四种实现是并列变体,彼此无继承关系,可独立选用。

#### 2. 多例模式(Multiton)

```mermaid
classDiagram
    class MultitonDatabase {
        <<具体多例类>>
    }
    class EnumMultiton {
        <<enumeration>>
        <<枚举式多例>>
    }
```

#### 3. 简单工厂模式(Simple Factory)

```mermaid
classDiagram
    class Shape {
        <<interface>>
        <<抽象产品>>
    }
    class Circle {
        <<具体产品>>
    }
    class Rectangle {
        <<具体产品>>
    }
    class Square {
        <<具体产品>>
    }
    class ShapeFactory {
        <<工厂>>
    }

    Circle ..|> Shape : 实现
    Rectangle ..|> Shape : 实现
    Square ..|> Shape : 实现
    ShapeFactory ..> Shape : 返回
    ShapeFactory ..> Circle : 创建
    ShapeFactory ..> Rectangle : 创建
    ShapeFactory ..> Square : 创建
```

#### 4. 工厂方法模式(Factory Method)

```mermaid
classDiagram
    class Product {
        <<interface>>
        <<抽象产品>>
    }
    class ProductA {
        <<具体产品>>
    }
    class ProductB {
        <<具体产品>>
    }
    class ProductC {
        <<具体产品>>
    }
    class ProductFactory {
        <<abstract>>
        <<抽象工厂>>
    }
    class ProductAFactory {
        <<具体工厂>>
    }
    class ProductBFactory {
        <<具体工厂>>
    }
    class TruckFactory {
        <<具体工厂>>
    }

    ProductA ..|> Product : 实现
    ProductB ..|> Product : 实现
    ProductC ..|> Product : 实现
    ProductAFactory --|> ProductFactory : 继承
    ProductBFactory --|> ProductFactory : 继承
    TruckFactory --|> ProductFactory : 继承
    ProductFactory ..> Product : 创建
    ProductAFactory ..> ProductA : 创建
    ProductBFactory ..> ProductB : 创建
    TruckFactory ..> ProductC : 创建
```

#### 5. 抽象工厂模式(Abstract Factory)

```mermaid
classDiagram
    direction LR
    class Button {
        <<interface>>
        <<抽象产品>>
    }
    class TextField {
        <<interface>>
        <<抽象产品>>
    }
    class WidgetFactory {
        <<interface>>
        <<抽象工厂>>
    }
    class LinuxButton {
        <<具体产品>>
    }
    class LinuxTextField {
        <<具体产品>>
    }
    class LinuxWidgetFactory {
        <<具体工厂>>
    }
    class MacButton {
        <<具体产品>>
    }
    class MacTextField {
        <<具体产品>>
    }
    class MacWidgetFactory {
        <<具体工厂>>
    }
    class WindowsButton {
        <<具体产品>>
    }
    class WindowsTextField {
        <<具体产品>>
    }
    class WindowsWidgetFactory {
        <<具体工厂>>
    }

    LinuxButton ..|> Button : 实现
    MacButton ..|> Button : 实现
    WindowsButton ..|> Button : 实现
    LinuxTextField ..|> TextField : 实现
    MacTextField ..|> TextField : 实现
    WindowsTextField ..|> TextField : 实现
    LinuxWidgetFactory ..|> WidgetFactory : 实现
    MacWidgetFactory ..|> WidgetFactory : 实现
    WindowsWidgetFactory ..|> WidgetFactory : 实现
    WidgetFactory ..> Button : 创建
    WidgetFactory ..> TextField : 创建
    LinuxWidgetFactory ..> LinuxButton : 创建
    LinuxWidgetFactory ..> LinuxTextField : 创建
    MacWidgetFactory ..> MacButton : 创建
    MacWidgetFactory ..> MacTextField : 创建
    WindowsWidgetFactory ..> WindowsButton : 创建
    WindowsWidgetFactory ..> WindowsTextField : 创建
```

#### 6. 建造者模式(Builder)

```mermaid
classDiagram
    class ComputerBuilder {
        <<interface>>
        <<抽象建造者>>
    }
    class Computer {
        <<产品>>
    }
    class Director {
        <<指挥者>>
    }
    class GameComputerBuilder {
        <<具体建造者>>
    }
    class OfficeComputerBuilder {
        <<具体建造者>>
    }
    class ServerComputerBuilder {
        <<具体建造者>>
    }

    GameComputerBuilder ..|> ComputerBuilder : 实现
    OfficeComputerBuilder ..|> ComputerBuilder : 实现
    ServerComputerBuilder ..|> ComputerBuilder : 实现
    Director o-- ComputerBuilder : 持有
    Director ..> Computer : 构建
    ComputerBuilder ..> Computer : 返回产品
    GameComputerBuilder ..> Computer : 创建
    OfficeComputerBuilder ..> Computer : 创建
    ServerComputerBuilder ..> Computer : 创建
```

#### 7. 原型模式(Prototype)

```mermaid
classDiagram
    class Prototype {
        <<interface>>
        <<抽象原型>>
    }
    class Report {
        <<具体原型-浅拷贝>>
    }
    class DeepReport {
        <<具体原型-深拷贝>>
    }
    class PrototypeRegistry {
        <<原型注册表>>
    }

    Report ..|> Prototype : 实现
    DeepReport ..|> Prototype : 实现
    PrototypeRegistry o-- Prototype : 持有
```

#### 8. 单态模式(Monostate)

```mermaid
classDiagram
    class Counter {
        <<interface>>
        <<计数契约>>
    }
    class NormalCounter {
        <<普通计数器>>
    }
    class MonostateCounter {
        <<单态>>
    }

    NormalCounter ..|> Counter : 实现
    MonostateCounter ..|> Counter : 实现
```

### 4.2 结构型(7 张)

#### 9. 适配器模式(Adapter)

```mermaid
classDiagram
    class MediaPlayer {
        <<interface>>
        <<目标>>
    }
    class AdvancedMediaPlayer {
        <<interface>>
        <<适配者>>
    }
    class VlcPlayer {
        <<具体适配者>>
    }
    class Mp4Player {
        <<具体适配者>>
    }
    class MediaAdapter {
        <<适配器>>
    }
    class AudioPlayer {
        <<客户端>>
    }
    class VlcClassAdapter {
        <<类适配器>>
    }
    class Mp4ClassAdapter {
        <<类适配器>>
    }

    VlcPlayer ..|> AdvancedMediaPlayer : 实现
    Mp4Player ..|> AdvancedMediaPlayer : 实现
    MediaAdapter ..|> MediaPlayer : 实现
    MediaAdapter *-- AdvancedMediaPlayer : 创建并持有
    AudioPlayer ..|> MediaPlayer : 实现
    AudioPlayer ..> MediaAdapter : 创建使用
    VlcClassAdapter --|> VlcPlayer : 继承
    VlcClassAdapter ..|> MediaPlayer : 实现
    Mp4ClassAdapter --|> Mp4Player : 继承
    Mp4ClassAdapter ..|> MediaPlayer : 实现
```

> 读图提示:MediaAdapter 是对象适配器(持有被适配者),Mp4/VlcClassAdapter 是类适配器(继承被适配者),两种变体对照学习。

#### 10. 桥接模式(Bridge)

```mermaid
classDiagram
    class DrawAPI {
        <<interface>>
        <<实现化>>
    }
    class Shape {
        <<abstract>>
        <<抽象化>>
    }
    class Circle {
        <<扩展抽象化>>
    }
    class Square {
        <<扩展抽象化>>
    }
    class RedCircle {
        <<具体实现化>>
    }
    class GreenCircle {
        <<具体实现化>>
    }
    class BlueCircle {
        <<具体实现化>>
    }

    Shape o-- DrawAPI : 持有实现化
    Circle --|> Shape : 继承
    Square --|> Shape : 继承
    RedCircle ..|> DrawAPI : 实现
    GreenCircle ..|> DrawAPI : 实现
    BlueCircle ..|> DrawAPI : 实现
```

#### 11. 组合模式(Composite)

```mermaid
classDiagram
    class OrganizationComponent {
        <<abstract>>
        <<组件>>
    }
    class Employee {
        <<叶子>>
    }
    class Department {
        <<容器>>
    }
    class Contractor {
        <<叶子>>
    }

    Employee --|> OrganizationComponent : 继承
    Department --|> OrganizationComponent : 继承
    Department o-- OrganizationComponent : 持有子组件
    Contractor --|> OrganizationComponent : 继承
```

#### 12. 装饰器模式(Decorator)

```mermaid
classDiagram
    class Coffee {
        <<interface>>
        <<抽象组件>>
    }
    class SimpleCoffee {
        <<具体组件>>
    }
    class CoffeeDecorator {
        <<abstract>>
        <<抽象装饰器>>
    }
    class MilkDecorator {
        <<具体装饰器>>
    }
    class SugarDecorator {
        <<具体装饰器>>
    }
    class OatDecorator {
        <<具体装饰器>>
    }
    class TakeawayDecorator {
        <<具体装饰器>>
    }

    SimpleCoffee ..|> Coffee : 实现
    CoffeeDecorator ..|> Coffee : 实现
    CoffeeDecorator o-- Coffee : 持有被装饰对象
    MilkDecorator --|> CoffeeDecorator : 继承
    SugarDecorator --|> CoffeeDecorator : 继承
    OatDecorator --|> CoffeeDecorator : 继承
    TakeawayDecorator --|> CoffeeDecorator : 继承
```

#### 13. 外观模式(Facade)

```mermaid
classDiagram
    class ComputerFacade {
        <<外观>>
    }
    class ComputerWithGpuFacade {
        <<外观>>
    }
    class Cpu {
        <<子系统>>
    }
    class Gpu {
        <<子系统>>
    }
    class Memory {
        <<子系统>>
    }
    class HardDrive {
        <<子系统>>
    }
    class Power {
        <<子系统>>
    }

    ComputerFacade *-- Power : 创建并持有
    ComputerFacade *-- Cpu : 创建并持有
    ComputerFacade *-- Memory : 创建并持有
    ComputerFacade *-- HardDrive : 创建并持有
    ComputerWithGpuFacade *-- Power : 创建并持有
    ComputerWithGpuFacade *-- Cpu : 创建并持有
    ComputerWithGpuFacade *-- Memory : 创建并持有
    ComputerWithGpuFacade *-- HardDrive : 创建并持有
    ComputerWithGpuFacade *-- Gpu : 创建并持有
```

#### 14. 享元模式(Flyweight)

```mermaid
classDiagram
    class Shape {
        <<interface>>
        <<抽象享元>>
    }
    class Circle {
        <<具体享元>>
    }
    class ShapeFactory {
        <<享元工厂>>
    }
    class CountingShapeFactory {
        <<享元工厂>>
    }

    Circle ..|> Shape : 实现
    ShapeFactory *-- Circle : 创建并缓存
    CountingShapeFactory *-- Circle : 创建并缓存
```

#### 15. 代理模式(Proxy)

```mermaid
classDiagram
    class Image {
        <<interface>>
        <<抽象主题>>
    }
    class RealImage {
        <<真实主题>>
    }
    class ProxyImage {
        <<代理>>
    }
    class CountingProxyImage {
        <<代理>>
    }

    RealImage ..|> Image : 实现
    ProxyImage ..|> Image : 实现
    ProxyImage *-- RealImage : 延迟创建
    CountingProxyImage ..|> Image : 实现
    CountingProxyImage *-- RealImage : 延迟创建
```

### 4.3 行为型(12 张)

#### 16. 责任链模式(Chain of Responsibility)

```mermaid
classDiagram
    class Handler {
        <<abstract>>
        <<抽象处理者>>
    }
    class ManagerHandler {
        <<具体处理者>>
    }
    class DirectorHandler {
        <<具体处理者>>
    }
    class VPHandler {
        <<具体处理者>>
    }
    class GeneralManagerHandler {
        <<具体处理者>>
    }

    ManagerHandler --|> Handler : 继承
    DirectorHandler --|> Handler : 继承
    VPHandler --|> Handler : 继承
    GeneralManagerHandler --|> Handler : 继承
    Handler o-- Handler : 持有后继
```

#### 17. 命令模式(Command)

```mermaid
classDiagram
    class Command {
        <<interface>>
        <<命令>>
    }
    class LightOnCommand {
        <<具体命令>>
    }
    class LightOffCommand {
        <<具体命令>>
    }
    class Light {
        <<接收者>>
    }
    class RemoteControl {
        <<调用者>>
    }

    LightOnCommand ..|> Command : 实现
    LightOffCommand ..|> Command : 实现
    LightOnCommand o-- Light : 持有接收者
    LightOffCommand o-- Light : 持有接收者
    RemoteControl o-- Command : 持有命令
```

#### 18. 解释器模式(Interpreter)

```mermaid
classDiagram
    class Expression {
        <<interface>>
        <<抽象表达式>>
    }
    class TerminalExpression {
        <<终结符表达式>>
    }
    class AndExpression {
        <<非终结符表达式>>
    }
    class OrExpression {
        <<非终结符表达式>>
    }
    class NotExpression {
        <<非终结符表达式>>
    }

    TerminalExpression ..|> Expression : 实现
    AndExpression ..|> Expression : 实现
    OrExpression ..|> Expression : 实现
    NotExpression ..|> Expression : 实现
    AndExpression o-- Expression : 持有子表达式
    OrExpression o-- Expression : 持有子表达式
    NotExpression o-- Expression : 持有子表达式
```

#### 19. 迭代器模式(Iterator)

```mermaid
classDiagram
    class Container {
        <<interface>>
        <<容器>>
    }
    class Iterator {
        <<interface>>
        <<迭代器>>
    }
    class NameRepository {
        <<具体容器>>
    }
    class NameIterator {
        <<具体迭代器>>
    }
    class ReverseNameIterator {
        <<具体迭代器>>
    }

    NameRepository ..|> Container : 实现
    NameIterator ..|> Iterator : 实现
    ReverseNameIterator ..|> Iterator : 实现
    Container ..> Iterator : 返回迭代器
    NameRepository ..> NameIterator : 创建迭代器
    ReverseNameIterator ..> Iterator : 消费正向迭代器
```

#### 20. 中介者模式(Mediator)

```mermaid
classDiagram
    class ChatRoom {
        <<具体中介者>>
    }
    class User {
        <<同事类>>
    }
    class BotUser {
        <<同事类>>
    }

    BotUser --|> User : 继承
    User ..> ChatRoom : 发送消息
    ChatRoom ..> User : 转发消息
```

#### 21. 备忘录模式(Memento)

```mermaid
classDiagram
    class Originator {
        <<发起人>>
    }
    class Memento {
        <<备忘录>>
    }
    class CareTaker {
        <<管理者>>
    }
    class NamedSaveManager {
        <<管理者变体>>
    }

    Originator ..> Memento : 创建存档
    CareTaker o-- Memento : 保管
    NamedSaveManager o-- Memento : 保管
```

#### 22. 观察者模式(Observer)

```mermaid
classDiagram
    class Subject {
        <<interface>>
        <<抽象主题>>
    }
    class Observer {
        <<interface>>
        <<抽象观察者>>
    }
    class NewsAgency {
        <<具体主题>>
    }
    class EmailSubscriber {
        <<具体观察者>>
    }
    class NewsSubscriber {
        <<具体观察者>>
    }

    NewsAgency ..|> Subject : 实现
    EmailSubscriber ..|> Observer : 实现
    NewsSubscriber ..|> Observer : 实现
    Subject ..> Observer : 管理观察者
    NewsAgency o-- Observer : 持有观察者
```

#### 23. 状态模式(State)

```mermaid
classDiagram
    class State {
        <<interface>>
        <<抽象状态>>
    }
    class StartState {
        <<具体状态>>
    }
    class StopState {
        <<具体状态>>
    }
    class FastForwardState {
        <<具体状态>>
    }
    class PlayerContext {
        <<环境类>>
    }

    StartState ..|> State : 实现
    StopState ..|> State : 实现
    FastForwardState ..|> State : 实现
    PlayerContext o-- State : 持有当前状态
    State ..> PlayerContext : 回写上下文
    PlayerContext ..> StopState : 创建初始状态
    StartState ..> StopState : 切换状态
    StopState ..> StartState : 切换状态
    FastForwardState ..> StartState : 切换状态
    FastForwardState ..> StopState : 切换状态
```

#### 24. 策略模式(Strategy)

```mermaid
classDiagram
    class PaymentStrategy {
        <<interface>>
        <<抽象策略>>
    }
    class AlipayStrategy {
        <<具体策略>>
    }
    class WechatPayStrategy {
        <<具体策略>>
    }
    class CreditCardStrategy {
        <<具体策略>>
    }
    class UnionPayStrategy {
        <<具体策略>>
    }
    class PaymentContext {
        <<环境类>>
    }

    AlipayStrategy ..|> PaymentStrategy : 实现
    WechatPayStrategy ..|> PaymentStrategy : 实现
    CreditCardStrategy ..|> PaymentStrategy : 实现
    UnionPayStrategy ..|> PaymentStrategy : 实现
    PaymentContext o-- PaymentStrategy : 持有
```

#### 25. 模板方法模式(Template Method)

```mermaid
classDiagram
    class AbstractCooking {
        <<abstract>>
        <<抽象模板类>>
    }
    class TomatoEggCooking {
        <<具体子类>>
    }
    class BeefNoodleCooking {
        <<具体子类>>
    }
    class SoupCooking {
        <<具体子类>>
    }

    TomatoEggCooking --|> AbstractCooking : 继承
    BeefNoodleCooking --|> AbstractCooking : 继承
    SoupCooking --|> AbstractCooking : 继承
```

#### 26. 访问者模式(Visitor)

```mermaid
classDiagram
    class Element {
        <<interface>>
        <<抽象元素>>
    }
    class Visitor {
        <<interface>>
        <<抽象访问者>>
    }
    class BookElement {
        <<具体元素>>
    }
    class FruitElement {
        <<具体元素>>
    }
    class ShoppingCartVisitor {
        <<具体访问者>>
    }
    class DiscountVisitor {
        <<具体访问者>>
    }
    class WeightVisitor {
        <<具体访问者>>
    }

    BookElement ..|> Element : 实现
    FruitElement ..|> Element : 实现
    ShoppingCartVisitor ..|> Visitor : 实现
    DiscountVisitor ..|> Visitor : 实现
    WeightVisitor ..|> Visitor : 实现
    Element ..> Visitor : 接受访问者
    Visitor ..> BookElement : 访问图书
    Visitor ..> FruitElement : 访问水果
```

#### 27. 无环访问者模式(Acyclic Visitor)

```mermaid
classDiagram
    direction LR
    class AcyclicVisitor {
        <<interface>>
        <<访问者基类>>
    }
    class Element {
        <<interface>>
        <<元素>>
    }
    class Book {
        <<具体元素>>
    }
    class Computer {
        <<具体元素>>
    }
    class Phone {
        <<具体元素>>
    }
    class BookVisitor {
        <<interface>>
        <<类型级访问者接口>>
    }
    class ComputerVisitor {
        <<interface>>
        <<类型级访问者接口>>
    }
    class PhoneVisitor {
        <<interface>>
        <<类型级访问者接口>>
    }
    class PrintingVisitor {
        <<具体访问者>>
    }
    class PhonePrintingVisitor {
        <<具体访问者>>
    }
    class AllPrinterVisitor {
        <<具体访问者>>
    }
    class ClassicVisitor {
        <<interface>>
        <<经典访问者接口>>
    }
    class ClassicPrintingVisitor {
        <<经典具体访问者>>
    }

    BookVisitor --|> AcyclicVisitor : 继承
    ComputerVisitor --|> AcyclicVisitor : 继承
    PhoneVisitor --|> AcyclicVisitor : 继承
    Book ..|> Element : 实现
    Computer ..|> Element : 实现
    Phone ..|> Element : 实现
    PrintingVisitor ..|> BookVisitor : 实现
    PhonePrintingVisitor ..|> PhoneVisitor : 实现
    AllPrinterVisitor ..|> BookVisitor : 实现
    AllPrinterVisitor ..|> ComputerVisitor : 实现
    ClassicPrintingVisitor ..|> ClassicVisitor : 实现
    Element ..> AcyclicVisitor : 接受参数
    Book ..> BookVisitor : 类型判断
    Computer ..> ComputerVisitor : 类型判断
    Phone ..> PhoneVisitor : 类型判断
    ClassicVisitor ..> Book : 访问参数
    ClassicVisitor ..> Computer : 访问参数
```

### 4.4 J2EE 模式(20 张)

#### 28. MVC 模式(MVC)

```mermaid
classDiagram
    class Student {
        <<模型>>
    }
    class StudentView {
        <<视图>>
    }
    class StudentTableView {
        <<视图-表格变体>>
    }
    class StudentController {
        <<控制器>>
    }

    StudentTableView --|> StudentView : 继承
    StudentController o-- Student : 持有模型
    StudentController o-- StudentView : 持有视图
    StudentView ..> Student : 读取数据
```

#### 29. 视图助手模式(View Helper)

```mermaid
classDiagram
    class Student {
        <<数据模型>>
    }
    class StudentHelper {
        <<视图助手>>
    }
    class StudentView {
        <<视图>>
    }

    StudentHelper ..> Student : 加工
```

#### 30. 业务代表模式(Business Delegate)

```mermaid
classDiagram
    class BusinessService {
        <<interface>>
        <<业务服务>>
    }
    class BusinessDelegate {
        <<业务代表>>
    }
    class BusinessLookup {
        <<查询服务>>
    }
    class ExtendedBusinessLookup {
        <<扩展查询服务>>
    }
    class Client {
        <<客户端>>
    }
    class EjbService {
        <<具体业务服务>>
    }
    class JmsService {
        <<具体业务服务>>
    }
    class MailService {
        <<具体业务服务>>
    }

    EjbService ..|> BusinessService : 实现
    JmsService ..|> BusinessService : 实现
    MailService ..|> BusinessService : 实现
    ExtendedBusinessLookup --|> BusinessLookup : 继承
    BusinessDelegate *-- BusinessLookup : 创建持有
    Client o-- BusinessDelegate : 持有代表
    BusinessDelegate ..> BusinessService : 调用服务
    BusinessLookup ..> BusinessService : 返回服务
    ExtendedBusinessLookup ..> BusinessService : 返回服务
    BusinessLookup ..> EjbService : 创建
    BusinessLookup ..> JmsService : 创建
    ExtendedBusinessLookup ..> MailService : 创建
```

#### 31. 会话外观模式(Session Facade)

```mermaid
classDiagram
    class Client {
        <<客户端>>
    }
    class OrderFacade {
        <<会话外观>>
    }
    class OrderService {
        <<子系统服务>>
    }
    class PaymentService {
        <<子系统服务>>
    }
    class InventoryService {
        <<子系统服务>>
    }

    Client *-- OrderFacade : 持有
    OrderFacade *-- OrderService : 持有
    OrderFacade *-- PaymentService : 持有
    OrderFacade *-- InventoryService : 持有
```

#### 32. 组合实体模式(Composite Entity)

```mermaid
classDiagram
    class CompositeEntity {
        <<组合实体>>
    }
    class CoarseGrainedObject {
        <<粗粒度对象>>
    }
    class ExtendedCoarseGrainedObject {
        <<扩展粗粒度对象>>
    }
    class DependentObject1 {
        <<依赖对象>>
    }
    class DependentObject2 {
        <<依赖对象>>
    }
    class DependentObject3 {
        <<依赖对象>>
    }
    class Client {
        <<客户端>>
    }

    ExtendedCoarseGrainedObject --|> CoarseGrainedObject : 继承
    CompositeEntity *-- CoarseGrainedObject : 创建持有
    CoarseGrainedObject *-- DependentObject1 : 创建持有
    CoarseGrainedObject *-- DependentObject2 : 创建持有
    ExtendedCoarseGrainedObject *-- DependentObject3 : 创建持有
    Client *-- CompositeEntity : 创建持有
```

#### 33. 数据访问对象模式(DAO)

```mermaid
classDiagram
    class StudentDao {
        <<interface>>
        <<数据访问接口>>
    }
    class StudentDaoImpl {
        <<DAO实现类>>
    }
    class DatabaseStudentDao {
        <<DAO实现类-数据库版>>
    }
    class Student {
        <<传输对象/数据模型>>
    }

    StudentDaoImpl ..|> StudentDao : 实现
    DatabaseStudentDao ..|> StudentDao : 实现
    StudentDaoImpl *-- Student : 创建存储
    DatabaseStudentDao *-- Student : 创建存储
    StudentDao ..> Student : 读写实体
```

#### 34. 前端控制器模式(Front Controller)

```mermaid
classDiagram
    class FrontController {
        <<前端控制器>>
    }
    class Dispatcher {
        <<调度器>>
    }
    class ExtendedDispatcher {
        <<扩展分发器>>
    }
    class HomeView {
        <<视图>>
    }
    class StudentView {
        <<视图>>
    }
    class AboutView {
        <<视图>>
    }

    ExtendedDispatcher --|> Dispatcher : 继承
    FrontController *-- Dispatcher : 创建持有
    Dispatcher *-- HomeView : 创建持有
    Dispatcher *-- StudentView : 创建持有
    ExtendedDispatcher *-- AboutView : 创建持有
```

#### 35. 拦截过滤器模式(Intercepting Filter)

```mermaid
classDiagram
    class Filter {
        <<interface>>
        <<过滤器接口>>
    }
    class FilterChain {
        <<过滤链>>
    }
    class AuthenticationFilter {
        <<认证过滤器>>
    }
    class AuthorizationFilter {
        <<授权过滤器>>
    }
    class DebugFilter {
        <<调试过滤器>>
    }
    class Target {
        <<目标处理器>>
    }

    AuthenticationFilter ..|> Filter : 实现
    AuthorizationFilter ..|> Filter : 实现
    DebugFilter ..|> Filter : 实现
    FilterChain o-- Filter : 持有过滤器
    FilterChain o-- Target : 持有目标
```

#### 36. 服务定位器模式(Service Locator)

```mermaid
classDiagram
    class Service {
        <<interface>>
        <<服务接口>>
    }
    class UserService {
        <<具体服务>>
    }
    class OrderService {
        <<具体服务>>
    }
    class PaymentService {
        <<具体服务>>
    }
    class ServiceLocator {
        <<服务定位器>>
    }

    UserService ..|> Service : 实现
    OrderService ..|> Service : 实现
    PaymentService ..|> Service : 实现
    ServiceLocator *-- Service : 创建缓存
    ServiceLocator ..> UserService : 创建
    ServiceLocator ..> OrderService : 创建
```

#### 37. 传输对象模式(Transfer Object)

```mermaid
classDiagram
    class StudentVO {
        <<传输对象>>
    }
    class StudentBO {
        <<业务对象>>
    }

    StudentBO *-- StudentVO : 创建存储
```

#### 38. 值列表处理器模式(Value List Handler)

```mermaid
classDiagram
    class Student {
        <<数据对象>>
    }
    class StudentDao {
        <<数据访问对象>>
    }
    class ValueListHandler {
        <<值列表处理器>>
    }

    ValueListHandler o-- StudentDao : 持有
    StudentDao *-- Student : 持有
```

#### 39. 分派视图模式(Dispatcher View)

```mermaid
classDiagram
    class Request {
        <<请求>>
    }
    class View {
        <<interface>>
        <<视图>>
    }
    class UserView {
        <<视图>>
    }
    class OrderView {
        <<视图>>
    }
    class DispatcherView {
        <<分发器>>
    }
    class MapDispatcherView {
        <<分发器>>
    }

    UserView ..|> View : 实现
    OrderView ..|> View : 实现
    DispatcherView *-- UserView : 创建持有
    DispatcherView *-- OrderView : 创建持有
    MapDispatcherView o-- View : 持有
    View ..> Request : 渲染参数
    DispatcherView ..> Request : 分派参数
    MapDispatcherView ..> Request : 分派参数
```

#### 40. 服务到工作者模式(Service to Worker)

```mermaid
classDiagram
    class Request {
        <<请求>>
    }
    class FrontServlet {
        <<前端控制器>>
    }
    class Dispatcher {
        <<分派器>>
    }
    class UserView {
        <<视图>>
    }
    class UserHelper {
        <<视图助手>>
    }
    class OrderView {
        <<视图>>
    }
    class OrderHelper {
        <<视图助手>>
    }

    FrontServlet *-- Dispatcher : 创建持有
    Dispatcher *-- UserView : 创建持有
    Dispatcher *-- OrderView : 创建持有
    UserView *-- UserHelper : 创建持有
    OrderView *-- OrderHelper : 创建持有
    FrontServlet ..> Request : 传递请求
    Dispatcher ..> Request : 传递请求
    UserView ..> Request : 传递请求
    UserHelper ..> Request : 传递请求
    OrderView ..> Request : 传递请求
    OrderHelper ..> Request : 传递请求
```

#### 41. 应用服务模式(Application Service)

```mermaid
classDiagram
    class Order {
        <<数据对象>>
    }
    class InventoryDomainService {
        <<领域服务>>
    }
    class PaymentDomainService {
        <<领域服务>>
    }
    class OrderApplicationService {
        <<应用服务>>
    }

    OrderApplicationService o-- InventoryDomainService : 注入持有
    OrderApplicationService o-- PaymentDomainService : 注入持有
    OrderApplicationService ..> Order : 创建返回
```

#### 42. 业务对象模式(Business Object)

```mermaid
classDiagram
    class Account {
        <<业务对象>>
    }
    class AccountDTO {
        <<传输对象>>
    }

    Account ..> Account : 转账目标
```

#### 43. 页面控制器模式(Page Controller)

```mermaid
classDiagram
    class Request {
        <<请求>>
    }
    class PageController {
        <<interface>>
        <<页面控制器>>
    }
    class HomePageController {
        <<页面控制器>>
    }
    class ProductPageController {
        <<页面控制器>>
    }
    class AboutPageController {
        <<页面控制器>>
    }
    class PageRegistry {
        <<注册表>>
    }

    HomePageController ..|> PageController : 实现
    ProductPageController ..|> PageController : 实现
    AboutPageController ..|> PageController : 实现
    PageRegistry o-- PageController : 持有
    PageController ..> Request : 处理参数
```

#### 44. 模板视图模式(Template View)

```mermaid
classDiagram
    class User {
        <<数据模型>>
    }
    class TemplateView {
        <<模板视图>>
    }
    class SafeTemplateView {
        <<模板视图>>
    }
```

#### 45. 复合视图模式(Composite View)

```mermaid
classDiagram
    class PageComponent {
        <<interface>>
        <<组件>>
    }
    class HeaderView {
        <<叶子子视图>>
    }
    class NavigationView {
        <<叶子子视图>>
    }
    class ContentView {
        <<叶子子视图>>
    }
    class FooterView {
        <<叶子子视图>>
    }
    class CompositePage {
        <<复合视图>>
    }

    HeaderView ..|> PageComponent : 实现
    NavigationView ..|> PageComponent : 实现
    ContentView ..|> PageComponent : 实现
    FooterView ..|> PageComponent : 实现
    CompositePage ..|> PageComponent : 实现
    CompositePage o-- PageComponent : 持有
```

#### 46. 服务激活器模式(Service Activator)

```mermaid
classDiagram
    class Message {
        <<消息>>
    }
    class MessageChannel {
        <<消息通道>>
    }
    class Processor {
        <<interface>>
        <<处理器>>
    }
    class OrderProcessor {
        <<具体处理器>>
    }
    class NotificationProcessor {
        <<具体处理器>>
    }
    class ServiceActivator {
        <<服务激活器>>
    }

    OrderProcessor ..|> Processor : 实现
    NotificationProcessor ..|> Processor : 实现
    MessageChannel o-- Message : 存放
    ServiceActivator o-- MessageChannel : 监听
    ServiceActivator o-- Processor : 注册持有
    Processor ..> Message : 处理参数
    ServiceActivator ..> Message : 分发参数
```

#### 47. Web 服务代理模式(Web Service Broker)

```mermaid
classDiagram
    class WebClient {
        <<客户端>>
    }
    class WebServiceBroker {
        <<代理>>
    }
    class InternalService {
        <<内部服务>>
    }
    class DirectCallClient {
        <<反例写法>>
    }

    WebClient o-- WebServiceBroker : 持有
    WebServiceBroker o-- InternalService : 持有
    DirectCallClient o-- InternalService : 持有
```

### 4.5 扩展模式(105 张)

**架构与设计类(77 种)**

#### 48. 空对象模式(Null Object)

```mermaid
classDiagram
    class AbstractCustomer {
        <<abstract>>
        <<客户抽象类>>
    }
    class RealCustomer {
        <<真实客户>>
    }
    class NullCustomer {
        <<空客户>>
    }
    class CustomerFactory {
        <<客户工厂>>
    }

    RealCustomer --|> AbstractCustomer : 继承
    NullCustomer --|> AbstractCustomer : 继承
    CustomerFactory ..> AbstractCustomer : 返回
    CustomerFactory ..> RealCustomer : 创建
    CustomerFactory ..> NullCustomer : 创建
```

#### 49. 对象池模式(Object Pool)

```mermaid
classDiagram
    class ResourceFactory {
        <<interface>>
        <<资源工厂>>
    }
    class ObjectPool {
        <<对象池>>
    }
    class PooledResource {
        <<被池化对象>>
    }

    ObjectPool o-- ResourceFactory : 持有
    ObjectPool o-- PooledResource : 持有
    ResourceFactory ..> PooledResource : 创建
```

#### 50. 回调模式(Callback)

```mermaid
classDiagram
    class Callback {
        <<interface>>
        <<回调接口>>
    }
    class Task {
        <<任务执行器>>
    }
    class TaskResult {
        <<任务结果>>
    }

    Task ..> Callback : 回调
    Task ..> TaskResult : 创建
```

#### 51. 规格模式(Specification)

```mermaid
classDiagram
    class Specification {
        <<interface>>
        <<抽象规格>>
    }
    class AndSpecification {
        <<并且规格>>
    }
    class OrSpecification {
        <<或者规格>>
    }
    class NotSpecification {
        <<取反规格>>
    }
    class NameSpecification {
        <<名称规格>>
    }
    class PriceSpecification {
        <<价格规格>>
    }
    class Product {
        <<商品>>
    }

    AndSpecification ..|> Specification : 实现
    OrSpecification ..|> Specification : 实现
    NotSpecification ..|> Specification : 实现
    NameSpecification ..|> Specification : 实现
    PriceSpecification ..|> Specification : 实现
    AndSpecification o-- Specification : 持有子规格
    OrSpecification o-- Specification : 持有子规格
    NotSpecification o-- Specification : 持有子规格
    NameSpecification ..> Product : 校验
    PriceSpecification ..> Product : 校验
    Specification ..> AndSpecification : 创建
    Specification ..> OrSpecification : 创建
    Specification ..> NotSpecification : 创建
```

#### 52. 注册表模式(Registry)

```mermaid
classDiagram
    class Service {
        <<interface>>
        <<服务接口>>
    }
    class UserService {
        <<用户服务>>
    }
    class OrderService {
        <<订单服务>>
    }
    class Registry {
        <<注册表>>
    }

    UserService ..|> Service : 实现
    OrderService ..|> Service : 实现
    Registry o-- Service : 持有
```

#### 53. 仓储模式(Repository)

```mermaid
classDiagram
    class UserRepository {
        <<interface>>
        <<仓储接口>>
    }
    class InMemoryUserRepository {
        <<仓储实现>>
    }
    class User {
        <<用户实体>>
    }

    InMemoryUserRepository ..|> UserRepository : 实现
    InMemoryUserRepository o-- User : 持有
    UserRepository ..> User : 参数返回
```

#### 54. 工作单元模式(Unit of Work)

```mermaid
classDiagram
    class Entity {
        <<abstract>>
        <<抽象实体>>
    }
    class EntityStatus {
        <<enumeration>>
        <<实体状态>>
    }
    class User {
        <<用户实体>>
    }
    class UnitOfWork {
        <<工作单元>>
    }
    class InMemoryDatabase {
        <<模拟数据库>>
    }

    User --|> Entity : 继承
    Entity *-- EntityStatus : 内部枚举
    UnitOfWork o-- Entity : 持有登记
    UnitOfWork ..> InMemoryDatabase : 读写
    InMemoryDatabase o-- Entity : 持有
    InMemoryDatabase ..> User : 创建
```

#### 55. 流式接口模式(Fluent Interface)

```mermaid
classDiagram
    class Order {
        <<订单实体>>
    }
    class OrderBuilder {
        <<订单构造器>>
    }
    class SqlQuery {
        <<SQL构造器>>
    }

    OrderBuilder ..> Order : 构建
```

#### 56. 依赖注入模式(Dependency Injection)

```mermaid
classDiagram
    class Inject {
        <<注解>>
        <<注入标记>>
    }
    class MiniContainer {
        <<注入器容器>>
    }
    class User {
        <<业务数据对象>>
    }
    class UserService {
        <<interface>>
        <<被注入方>>
    }
    class UserServiceImpl {
        <<被注入方>>
    }
    class FieldInjectedService {
        <<被注入方>>
    }
    class SetterInjectedService {
        <<被注入方>>
    }
    class UserRepository {
        <<interface>>
        <<被依赖抽象>>
    }
    class UserRepositoryImpl {
        <<被依赖实现>>
    }

    UserServiceImpl ..|> UserService : 实现
    FieldInjectedService ..|> UserService : 实现
    SetterInjectedService ..|> UserService : 实现
    UserRepositoryImpl ..|> UserRepository : 实现
    UserServiceImpl o-- UserRepository : 持有
    FieldInjectedService o-- UserRepository : 持有
    SetterInjectedService o-- UserRepository : 持有
    MiniContainer ..> Inject : 扫描
    UserService ..> User : 处理
    UserRepository ..> User : 存取
```

#### 57. 数据映射器模式(Data Mapper)

```mermaid
classDiagram
    class User {
        <<领域对象>>
    }
    class UserMapper {
        <<interface>>
        <<映射器>>
    }
    class UserMapperImpl {
        <<具体映射器>>
    }
    class DirectUserMapper {
        <<具体映射器>>
    }
    class MockDatabase {
        <<存储层>>
    }

    UserMapperImpl ..|> UserMapper : 实现
    DirectUserMapper ..|> UserMapper : 实现
    UserMapper ..> User : 翻译
```

#### 58. 身份映射模式(Identity Map)

```mermaid
classDiagram
    class User {
        <<领域对象>>
    }
    class UserIdentityMap {
        <<身份映射>>
    }
    class UserFinder {
        <<查找器>>
    }
    class NaiveUserFinder {
        <<查找器>>
    }
    class MockDatabase {
        <<数据源>>
    }

    UserFinder *-- UserIdentityMap : 持有
    UserFinder o-- MockDatabase : 持有
    NaiveUserFinder o-- MockDatabase : 持有
    MockDatabase *-- User : 持有
    UserIdentityMap o-- User : 缓存
```

#### 59. 活动记录模式(Active Record)

```mermaid
classDiagram
    class User {
        <<活动记录>>
    }
    class UserWithValidation {
        <<活动记录变体>>
    }
    class MockTable {
        <<存储层>>
    }

    UserWithValidation --|> User : 继承
    User ..> MockTable : 委托
    MockTable *-- User : 持有
```

#### 60. 断路器模式(Circuit Breaker)

```mermaid
classDiagram
    class RemoteService {
        <<interface>>
        <<被保护者>>
    }
    class FlakyRemoteService {
        <<具体被保护服务>>
    }
    class PatternRemoteService {
        <<具体被保护服务>>
    }
    class CircuitBreaker {
        <<断路器>>
    }
    class CircuitBreakerState {
        <<enumeration>>
        <<状态>>
    }

    FlakyRemoteService ..|> RemoteService : 实现
    PatternRemoteService ..|> RemoteService : 实现
    CircuitBreaker o-- CircuitBreakerState : 持有
```

#### 61. 重试模式(Retry)

```mermaid
classDiagram
    class RetryPolicy {
        <<interface>>
        <<策略>>
    }
    class FixedRetryPolicy {
        <<具体策略>>
    }
    class ExponentialBackoffRetryPolicy {
        <<具体策略>>
    }
    class RetryExecutor {
        <<执行器>>
    }
    class UnreliableService {
        <<被调用者>>
    }

    FixedRetryPolicy ..|> RetryPolicy : 实现
    ExponentialBackoffRetryPolicy ..|> RetryPolicy : 实现
    RetryExecutor ..> RetryPolicy : 使用
```

#### 62. 黑板模式(Blackboard)

```mermaid
classDiagram
    class Blackboard {
        <<黑板>>
    }
    class BlackboardController {
        <<控制器>>
    }
    class KnowledgeSource {
        <<interface>>
        <<知识源>>
    }
    class PrimeFactorExpert {
        <<具体知识源>>
    }
    class SumOfDigitsExpert {
        <<具体知识源>>
    }

    PrimeFactorExpert ..|> KnowledgeSource : 实现
    SumOfDigitsExpert ..|> KnowledgeSource : 实现
    BlackboardController o-- Blackboard : 持有
    BlackboardController o-- KnowledgeSource : 持有
    KnowledgeSource ..> Blackboard : 读写
```

#### 63. 委派模式(Delegation)

```mermaid
classDiagram
    class Printer {
        <<interface>>
        <<抽象被委派者接口>>
    }
    class RealPrinter {
        <<被委派者>>
    }
    class FilePrinter {
        <<被委派者>>
    }
    class DelegatingPrinter {
        <<委派者>>
    }

    RealPrinter ..|> Printer : 实现
    FilePrinter ..|> Printer : 实现
    DelegatingPrinter ..|> Printer : 实现
    DelegatingPrinter o-- Printer : 持有
```

#### 64. 查询对象模式(Query Object)

```mermaid
classDiagram
    class Query {
        <<查询对象>>
    }
    class QueryBuilder {
        <<构建器>>
    }
    class User {
        <<实体>>
    }
    class UserRepository {
        <<查询执行者>>
    }

    QueryBuilder ..> Query : 创建
    Query ..> User : 判断
    UserRepository o-- User : 持有
    UserRepository ..> Query : 筛选
```

#### 65. 标记接口模式(Marker Interface)

```mermaid
classDiagram
    class Persistable {
        <<interface>>
        <<标记接口>>
    }
    class User {
        <<被标记者>>
    }
    class Guest {
        <<未标记者>>
    }
    class PersistenceService {
        <<标记识别者>>
    }

    User ..|> Persistable : 实现
    PersistenceService ..> Persistable : 识别
```

#### 66. 特性开关模式(Feature Flag)

```mermaid
classDiagram
    class PaymentService {
        <<interface>>
        <<抽象服务>>
    }
    class OldPaymentService {
        <<旧实现>>
    }
    class NewPaymentService {
        <<新实现>>
    }
    class FeatureFlags {
        <<配置中心>>
    }
    class FeatureToggleService {
        <<开关查询服务>>
    }

    OldPaymentService ..|> PaymentService : 实现
    NewPaymentService ..|> PaymentService : 实现
    FeatureToggleService o-- FeatureFlags : 持有
```

#### 67. 命令查询职责分离模式(CQRS)

```mermaid
classDiagram
    class User {
        <<写侧模型>>
    }
    class UserView {
        <<读侧模型>>
    }
    class UserWriteRepository {
        <<写仓储>>
    }
    class UserReadRepository {
        <<读仓储>>
    }
    class UserCommandService {
        <<命令服务>>
    }
    class UserQueryService {
        <<查询服务>>
    }

    UserCommandService o-- UserWriteRepository : 持有
    UserCommandService o-- UserReadRepository : 持有
    UserQueryService o-- UserReadRepository : 持有
    UserWriteRepository o-- User : 存储
    UserReadRepository o-- UserView : 存储
    UserCommandService ..> User : 创建
    UserCommandService ..> UserView : 生成投影
    UserView ..> User : 投影生成
    UserQueryService ..> UserView : 返回视图
```

#### 68. MVP 模式(MVP)

```mermaid
classDiagram
    class User {
        <<实体>>
    }
    class UserModel {
        <<模型>>
    }
    class UserView {
        <<interface>>
        <<视图>>
    }
    class ConsoleUserView {
        <<具体视图>>
    }
    class UserPresenter {
        <<表现器>>
    }

    ConsoleUserView ..|> UserView : 实现
    UserPresenter o-- UserModel : 持有
    UserPresenter o-- UserView : 持有
    ConsoleUserView o-- UserPresenter : 持有
    UserModel *-- User : 创建并持有
    UserPresenter ..> User : 读取实体
```

#### 69. MVVM 模式(MVVM)

```mermaid
classDiagram
    class UserModel {
        <<模型>>
    }
    class UserViewModel {
        <<视图模型>>
    }
    class UserView {
        <<视图>>
    }

    UserView o-- UserViewModel : 持有
    UserViewModel ..> UserModel : 写回模型
```

#### 70. 游戏循环模式(Game Loop)

```mermaid
classDiagram
    class GameLoop {
        <<abstract>>
        <<循环器>>
    }
    class SimpleGameLoop {
        <<简单一体化循环>>
    }
    class CallbackGameLoop {
        <<回调驱动循环>>
    }
    class GameWorld {
        <<世界状态>>
    }
    class GameRenderer {
        <<渲染器>>
    }

    SimpleGameLoop --|> GameLoop : 继承
    CallbackGameLoop --|> GameLoop : 继承
    GameLoop o-- GameWorld : 持有世界
    GameLoop o-- GameRenderer : 持有渲染器
    GameRenderer ..> GameWorld : 渲染世界
```

#### 71. 双缓冲模式(Double Buffer)

```mermaid
classDiagram
    class DoubleBufferDisplay {
        <<双缓冲主体>>
    }
    class SingleBufferDisplay {
        <<单缓冲>>
    }
    class FrameBuffer {
        <<缓冲>>
    }
    class ReaderTask {
        <<读者>>
    }
    class WriterTask {
        <<写者>>
    }

    DoubleBufferDisplay *-- FrameBuffer : 创建双缓冲
    SingleBufferDisplay *-- FrameBuffer : 创建单缓冲
    ReaderTask o-- DoubleBufferDisplay : 持有显示器
    WriterTask o-- DoubleBufferDisplay : 持有显示器
```

#### 72. 组件模式(Component)

```mermaid
classDiagram
    class Component {
        <<interface>>
        <<组件抽象>>
    }
    class Entity {
        <<实体>>
    }
    class MoveComponent {
        <<具体组件>>
    }
    class ShootComponent {
        <<具体组件>>
    }
    class FlyComponent {
        <<具体组件>>
    }
    class InheritanceUnit {
        <<反例基类>>
    }
    class ShooterUnit {
        <<反例子类之一>>
    }
    class FlyerShooterUnit {
        <<反例子类之二>>
    }

    MoveComponent ..|> Component : 实现
    ShootComponent ..|> Component : 实现
    FlyComponent ..|> Component : 实现
    ShooterUnit --|> InheritanceUnit : 继承
    FlyerShooterUnit --|> ShooterUnit : 继承
    Entity o-- Component : 持有组件集合
    Component ..> Entity : 更新实体
```

#### 73. 类型对象模式(Type Object)

```mermaid
classDiagram
    class MonsterBase {
        <<abstract>>
        <<反例基类>>
    }
    class SlimeMonster {
        <<反例子类之一>>
    }
    class DragonMonster {
        <<反例子类之二>>
    }
    class Monster {
        <<类型使用者>>
    }
    class MonsterType {
        <<类型对象>>
    }
    class MonsterTypeRegistry {
        <<类型注册表>>
    }

    SlimeMonster --|> MonsterBase : 继承
    DragonMonster --|> MonsterBase : 继承
    Monster o-- MonsterType : 持有类型
    MonsterTypeRegistry *-- MonsterType : 创建并注册
```

#### 74. 货币模式(Money)

```mermaid
classDiagram
    class Money {
        <<值对象>>
    }
    class Currency {
        <<enumeration>>
        <<币种>>
    }
    class CurrencyConverter {
        <<换算服务>>
    }

    Money o-- Currency : 持有币种
    CurrencyConverter ..> Money : 换算金额
    CurrencyConverter ..> Currency : 目标币种
```

#### 75. 表数据网关模式(Table Data Gateway)

```mermaid
classDiagram
    class UserTableGateway {
        <<表网关>>
    }
    class UserMapper {
        <<数据映射器>>
    }
    class UserEntity {
        <<实体>>
    }

    UserMapper o-- UserTableGateway : 持有网关
    UserMapper ..> UserEntity : 映射创建
```

#### 76. 行数据网关模式(Row Data Gateway)

```mermaid
classDiagram
    class User {
        <<行网关>>
    }
    class ActiveRecordUser {
        <<活动记录>>
    }
```

#### 77. 乐观离线锁模式(Optimistic Offline Lock)

```mermaid
classDiagram
    class Document {
        <<实体>>
    }
    class DocumentRepository {
        <<interface>>
        <<抽象仓库>>
    }
    class VersionNumberDocumentRepository {
        <<具体仓库>>
    }
    class TimestampDocumentRepository {
        <<具体仓库>>
    }
    class OptimisticLockException {
        <<冲突信号>>
    }

    VersionNumberDocumentRepository ..|> DocumentRepository : 实现
    TimestampDocumentRepository ..|> DocumentRepository : 实现
    DocumentRepository ..> Document : 读写文档
    VersionNumberDocumentRepository *-- Document : 创建并持有
    TimestampDocumentRepository *-- Document : 创建并持有
    VersionNumberDocumentRepository ..> OptimisticLockException : 抛出冲突异常
    TimestampDocumentRepository ..> OptimisticLockException : 抛出冲突异常
```

#### 78. 插件模式(Plugin)

```mermaid
classDiagram
    class Plugin {
        <<interface>>
        <<插件契约>>
    }
    class GreetingPlugin {
        <<具体插件>>
    }
    class UpperCasePlugin {
        <<具体插件>>
    }
    class PluginManager {
        <<插件管理器>>
    }

    GreetingPlugin ..|> Plugin : 实现
    UpperCasePlugin ..|> Plugin : 实现
    PluginManager o-- Plugin : 持有插件表
```

#### 79. 事件溯源模式(Event Sourcing)

```mermaid
classDiagram
    class Account {
        <<聚合>>
    }
    class AccountEvent {
        <<事件>>
    }
    class EventType {
        <<enumeration>>
        <<事件类型>>
    }
    class AccountSnapshot {
        <<快照>>
    }
    class EventStore {
        <<事件仓库>>
    }

    Account o-- AccountEvent : 持有已应用事件
    EventStore o-- AccountEvent : 追加事件
    Account ..> AccountSnapshot : 快照重建
    AccountEvent *-- EventType : 内部枚举
```

#### 80. 绞杀者模式(Strangler Fig)

```mermaid
classDiagram
    class StranglerProxy {
        <<绞杀者门面>>
    }
    class LegacySystem {
        <<遗留系统>>
    }
    class NewSystem {
        <<新系统>>
    }

    StranglerProxy o-- LegacySystem : 持有旧系统
    StranglerProxy o-- NewSystem : 持有新系统
```

#### 81. 管道过滤器模式(Pipes and Filters)

```mermaid
classDiagram
    class Data {
        <<数据>>
    }
    class Filter {
        <<interface>>
        <<过滤器>>
    }
    class UppercaseFilter {
        <<具体过滤器>>
    }
    class TrimFilter {
        <<具体过滤器>>
    }
    class ReplaceFilter {
        <<具体过滤器>>
    }
    class Pipeline {
        <<管道>>
    }

    UppercaseFilter ..|> Filter : 实现
    TrimFilter ..|> Filter : 实现
    ReplaceFilter ..|> Filter : 实现
    Pipeline o-- Filter : 持有
    Filter ..> Data : 加工数据
    Pipeline ..> Data : 加工数据
```

#### 82. 微内核模式(Microkernel)

```mermaid
classDiagram
    class ExternalService {
        <<interface>>
        <<外部服务>>
    }
    class Microkernel {
        <<微内核>>
    }
    class HardcodedKernel {
        <<对照反例>>
    }
    class LogService {
        <<具体外部服务>>
    }
    class AlertService {
        <<具体外部服务>>
    }
    class ReportService {
        <<具体外部服务>>
    }
    class FaultyService {
        <<具体外部服务>>
    }

    LogService ..|> ExternalService : 实现
    AlertService ..|> ExternalService : 实现
    ReportService ..|> ExternalService : 实现
    FaultyService ..|> ExternalService : 实现
    Microkernel o-- ExternalService : 持有
    HardcodedKernel ..> LogService : 局部创建
    HardcodedKernel ..> AlertService : 局部创建
```

#### 83. 主从模式(Master-Slave)

```mermaid
classDiagram
    class Master {
        <<主节点>>
    }
    class Slave {
        <<从节点>>
    }

    Master *-- Slave : 创建持有
```

#### 84. API 网关模式(API Gateway)

```mermaid
classDiagram
    class ApiGateway {
        <<网关>>
    }
    class MicroService {
        <<interface>>
        <<后端微服务>>
    }
    class OrderService {
        <<订单服务>>
    }
    class UserService {
        <<用户服务>>
    }

    OrderService ..|> MicroService : 实现
    UserService ..|> MicroService : 实现
    ApiGateway o-- MicroService : 持有路由表
```

#### 85. 分布式事务模式(Saga)

```mermaid
classDiagram
    class SagaOrchestrator {
        <<编排器>>
    }
    class SagaStep {
        <<interface>>
        <<局部事务步骤>>
    }
    class OrderStep {
        <<订单步骤>>
    }
    class PaymentStep {
        <<支付步骤>>
    }
    class InventoryStep {
        <<库存步骤>>
    }

    OrderStep ..|> SagaStep : 实现
    PaymentStep ..|> SagaStep : 实现
    InventoryStep ..|> SagaStep : 实现
    SagaOrchestrator o-- SagaStep : 持有步骤清单
```

#### 86. 超时模式(Timeout)

```mermaid
classDiagram
    class TimeoutExecutor {
        <<超时执行器>>
    }
    class SlowService {
        <<慢服务>>
    }
```

#### 87. 缓存旁路模式(Cache-Aside)

```mermaid
classDiagram
    class CacheAsideService {
        <<旁路缓存服务>>
    }
    class Cache {
        <<缓存>>
    }
    class MockDatabase {
        <<数据库>>
    }

    CacheAsideService o-- Cache : 持有缓存
    CacheAsideService o-- MockDatabase : 持有数据库
```

#### 88. 事件总线模式(Event Bus)

```mermaid
classDiagram
    class EventBus {
        <<事件总线>>
    }
    class Subscriber {
        <<interface>>
        <<订阅者>>
    }
    class Event {
        <<事件>>
    }
    class EmailSubscriber {
        <<邮件订阅者>>
    }
    class SmsSubscriber {
        <<短信订阅者>>
    }

    EmailSubscriber ..|> Subscriber : 实现
    SmsSubscriber ..|> Subscriber : 实现
    EventBus o-- Subscriber : 持有订阅表
    EventBus ..> Event : 创建事件
    Subscriber ..> Event : 接收事件
```

#### 89. 记忆化模式(Memoization)

```mermaid
classDiagram
    class Memoizer {
        <<记忆化容器>>
    }
    class FibonacciCalculator {
        <<昂贵计算函数>>
    }
```

#### 90. 角色对象模式(Role Object)

```mermaid
classDiagram
    class Customer {
        <<组合体>>
    }
    class CustomerCore {
        <<核心对象>>
    }
    class Role {
        <<interface>>
        <<角色>>
    }
    class BorrowerRole {
        <<借阅者角色>>
    }
    class InvestorRole {
        <<投资者角色>>
    }
    class MonolithicCustomer {
        <<对比反例-上帝类>>
    }

    BorrowerRole ..|> Role : 实现
    InvestorRole ..|> Role : 实现
    Customer o-- CustomerCore : 持有核心
    Customer o-- Role : 持有角色表
    BorrowerRole o-- CustomerCore : 持有核心
    InvestorRole o-- CustomerCore : 持有核心
```

#### 91. 代理架构模式(Broker)

```mermaid
classDiagram
    class Broker {
        <<代理>>
    }
    class Client {
        <<客户端>>
    }
    class ServiceProvider {
        <<interface>>
        <<服务提供者契约>>
    }
    class UserServer {
        <<用户服务端>>
    }
    class OrderServer {
        <<订单服务端>>
    }
    class PayServer {
        <<支付服务端>>
    }

    UserServer ..|> ServiceProvider : 实现
    OrderServer ..|> ServiceProvider : 实现
    PayServer ..|> ServiceProvider : 实现
    Client o-- Broker : 持有代理
    Broker o-- ServiceProvider : 持有注册表
```

#### 92. 服务注册发现模式(Service Discovery)

```mermaid
classDiagram
    class ServiceRegistry {
        <<注册中心>>
    }
    class ServiceInstance {
        <<服务实例>>
    }
    class ServiceProvider {
        <<服务提供方>>
    }
    class ServiceConsumer {
        <<服务消费者>>
    }
    class LoadBalancer {
        <<interface>>
        <<负载均衡策略>>
    }
    class RoundRobinLoadBalancer {
        <<轮询负载均衡策略>>
    }
    class RandomLoadBalancer {
        <<随机负载均衡策略>>
    }

    RoundRobinLoadBalancer ..|> LoadBalancer : 实现
    RandomLoadBalancer ..|> LoadBalancer : 实现
    ServiceRegistry o-- ServiceInstance : 持有登记表
    ServiceProvider o-- ServiceRegistry : 持有注册中心
    ServiceProvider *-- ServiceInstance : 创建实例名片
    ServiceInstance o-- ServiceProvider : 持有进程引用
    ServiceConsumer o-- ServiceRegistry : 持有注册中心
    ServiceConsumer o-- LoadBalancer : 持有策略
    ServiceConsumer ..> ServiceInstance : 直连调用
    LoadBalancer ..> ServiceInstance : 挑选实例
```

#### 93. 边车模式(Sidecar)

```mermaid
classDiagram
    class SidecarContainer {
        <<边车容器>>
    }
    class AppService {
        <<主应用>>
    }
    class LogSidecar {
        <<日志边车>>
    }
    class MetricSidecar {
        <<监控边车>>
    }

    SidecarContainer o-- AppService : 持有主应用
    SidecarContainer o-- LogSidecar : 持有日志边车
    SidecarContainer o-- MetricSidecar : 持有监控边车
```

#### 94. 调度器模式(Scheduler)

```mermaid
classDiagram
    class Scheduler {
        <<调度器>>
    }
    class SchedulerEntry {
        <<调度登记条目>>
    }
    class ScheduledTask {
        <<interface>>
        <<被调度任务契约>>
    }
    class HeartbeatTask {
        <<心跳任务>>
    }
    class ReportTask {
        <<报表任务>>
    }

    HeartbeatTask ..|> ScheduledTask : 实现
    ReportTask ..|> ScheduledTask : 实现
    Scheduler *-- SchedulerEntry : 创建调度条目
    SchedulerEntry o-- ScheduledTask : 持有任务
    Scheduler ..> ScheduledTask : 到点执行
```

#### 95. 懒加载模式(Lazy Load)

```mermaid
classDiagram
    class Customer {
        <<聚合根>>
    }
    class LazyOrderList {
        <<懒加载列表代理>>
    }
    class SupplierLazyOrderList {
        <<懒加载列表代理>>
    }
    class OrderRepository {
        <<仓库>>
    }
    class Order {
        <<数据对象>>
    }

    Customer *-- LazyOrderList : 创建列表代理
    LazyOrderList o-- OrderRepository : 持有仓库
    LazyOrderList o-- Order : 缓存订单数据
    SupplierLazyOrderList o-- Order : 缓存订单数据
    OrderRepository *-- Order : 创建订单数据
```

#### 96. 元数据映射模式(Metadata Mapping)

```mermaid
classDiagram
    class ColumnMapping {
        <<注解>>
        <<映射元数据>>
    }
    class MetadataMapper {
        <<映射器>>
    }
    class ManualUserMapper {
        <<手写映射器变体>>
    }
    class User {
        <<实体>>
    }
    class Product {
        <<实体>>
    }
    class MockDatabase {
        <<模拟数据库>>
    }

    User ..> ColumnMapping : 标注
    Product ..> ColumnMapping : 标注
    MetadataMapper ..> ColumnMapping : 读取注解
    ManualUserMapper ..> User : 手写映射
```

#### 97. 服务桩模式(Service Stub)

```mermaid
classDiagram
    class Client {
        <<客户端>>
    }
    class PaymentService {
        <<interface>>
        <<服务契约>>
    }
    class RealPaymentService {
        <<真实服务>>
    }
    class StubPaymentService {
        <<服务桩>>
    }
    class ConfigurableStubPaymentService {
        <<可配置服务桩>>
    }

    RealPaymentService ..|> PaymentService : 实现
    StubPaymentService ..|> PaymentService : 实现
    ConfigurableStubPaymentService ..|> PaymentService : 实现
    Client o-- PaymentService : 持有服务
```

#### 98. 命令处理器模式(Command Processor)

```mermaid
classDiagram
    class Command {
        <<interface>>
        <<命令>>
    }
    class CommandQueue {
        <<命令队列>>
    }
    class CommandProcessor {
        <<处理器>>
    }
    class LogCommand {
        <<日志命令>>
    }
    class EmailCommand {
        <<邮件命令>>
    }
    class ShutdownCommand {
        <<停机哨兵>>
    }

    LogCommand ..|> Command : 实现
    EmailCommand ..|> Command : 实现
    ShutdownCommand ..|> Command : 实现
    CommandQueue o-- Command : 存放命令
    CommandProcessor o-- CommandQueue : 持有队列
    CommandProcessor ..> Command : 执行命令
    CommandProcessor ..> ShutdownCommand : 创建毒丸
    CommandQueue ..> ShutdownCommand : 兜底创建
```

#### 99. 两步视图模式(Two Step View)

```mermaid
classDiagram
    class User {
        <<领域模型>>
    }
    class LogicalView {
        <<中间逻辑视图>>
    }
    class FirstStageView {
        <<第一步视图>>
    }
    class WebRenderer {
        <<具体渲染器>>
    }
    class PdfRenderer {
        <<具体渲染器>>
    }

    FirstStageView ..> User : 读取
    FirstStageView ..> LogicalView : 创建
    WebRenderer ..> LogicalView : 渲染
    PdfRenderer ..> LogicalView : 渲染
```

#### 100. 记录集模式(Record Set)

```mermaid
classDiagram
    class Row {
        <<行>>
    }
    class RecordSet {
        <<记录集>>
    }
    class BidirectionalRecordSet {
        <<记录集变体>>
    }

    RecordSet o-- Row : 持有行
    BidirectionalRecordSet --|> RecordSet : 继承
```

#### 101. 嵌入值模式(Embedded Value)

```mermaid
classDiagram
    class Address {
        <<值对象>>
    }
    class User {
        <<实体>>
    }
    class UserMapper {
        <<数据映射器>>
    }
    class MockDatabase {
        <<存储层>>
    }

    User o-- Address : 持有
    UserMapper ..> User : 映射
    UserMapper ..> Address : 折起
```

#### 102. 隐式锁模式(Implicit Lock)

```mermaid
classDiagram
    class LockingExecutor {
        <<隐式锁框架层>>
    }
    class AccountService {
        <<业务层>>
    }
```

#### 103. 悲观离线锁模式(Pessimistic Offline Lock)

```mermaid
classDiagram
    class LockConflictException {
        <<异常>>
    }
    class LockManager {
        <<锁管理器>>
    }
    class Document {
        <<记录实体>>
    }
    class DocumentRepository {
        <<仓库>>
    }

    LockManager ..> LockConflictException : 抛出
    DocumentRepository o-- LockManager : 持有
    DocumentRepository ..> Document : 存取
```

#### 104. 层超类型模式(Layer Supertype)

```mermaid
classDiagram
    class BaseEntity {
        <<abstract>>
        <<层超类型>>
    }
    class User {
        <<具体实体>>
    }
    class Order {
        <<具体实体>>
    }

    User --|> BaseEntity : 继承
    Order --|> BaseEntity : 继承
```

#### 105. 表示抽象控制模式(PAC)

```mermaid
classDiagram
    class BottomAbstraction {
        <<底层抽象>>
    }
    class BottomPresentation {
        <<底层表示>>
    }
    class BottomControl {
        <<底层控制>>
    }
    class TopAbstraction {
        <<顶层抽象>>
    }
    class TopPresentation {
        <<顶层表示>>
    }
    class TopControl {
        <<顶层控制>>
    }

    BottomPresentation o-- BottomAbstraction : 持有
    BottomControl o-- BottomAbstraction : 持有
    BottomControl o-- BottomPresentation : 持有
    BottomControl o-- TopControl : 持有上级
    TopPresentation o-- TopAbstraction : 持有
    TopControl o-- TopAbstraction : 持有
    TopControl o-- TopPresentation : 持有
    TopControl ..> BottomControl : 下发指令
```

#### 106. 分层架构模式(Layers)

```mermaid
classDiagram
    class DataAccessLayer {
        <<数据访问层>>
    }
    class BusinessLayer {
        <<业务层>>
    }
    class PresentationLayer {
        <<表现层>>
    }

    BusinessLayer o-- DataAccessLayer : 持有
    PresentationLayer o-- BusinessLayer : 持有
```

#### 107. 反射模式(Reflection)

```mermaid
classDiagram
    class Product {
        <<被检查对象>>
    }
    class ReflectionInspector {
        <<反射检查器>>
    }
    class ReflectiveInvoker {
        <<反射调用器>>
    }
```

#### 108. 转发器接收器模式(Forwarder-Receiver)

```mermaid
classDiagram
    class Message {
        <<消息>>
    }
    class Forwarder {
        <<转发器>>
    }
    class Receiver {
        <<接收器>>
    }
    class PeerNode {
        <<对等节点>>
    }

    Forwarder o-- Receiver : 持有对端
    Forwarder ..> Message : 发送
    Receiver ..> Message : 拆包
    PeerNode *-- Forwarder : 组合
    PeerNode *-- Receiver : 组合
    PeerNode ..> Message : 创建
```

#### 109. 客户端分派服务器模式(Client-Dispatcher-Server)

```mermaid
classDiagram
    class Server {
        <<interface>>
        <<抽象服务器>>
    }
    class UserServer {
        <<具体服务器-用户>>
    }
    class OrderServer {
        <<具体服务器-订单>>
    }
    class Dispatcher {
        <<分派器>>
    }
    class Client {
        <<客户端>>
    }

    UserServer ..|> Server : 实现
    OrderServer ..|> Server : 实现
    Dispatcher o-- Server : 持有
    Client o-- Dispatcher : 持有
```

#### 110. 视图处理器模式(View Handler)

```mermaid
classDiagram
    class View {
        <<interface>>
        <<抽象视图>>
    }
    class UserView {
        <<具体视图-用户>>
    }
    class OrderView {
        <<具体视图-订单>>
    }
    class ViewHandler {
        <<视图处理器>>
    }

    UserView ..|> View : 实现
    OrderView ..|> View : 实现
    ViewHandler o-- View : 持有
```

#### 111. 组件配置器模式(Component Configurator)

```mermaid
classDiagram
    class Component {
        <<interface>>
        <<组件>>
    }
    class Reconfigurable {
        <<interface>>
        <<可重配置能力>>
    }
    class LogComponent {
        <<具体组件-日志>>
    }
    class MetricComponent {
        <<具体组件-监控>>
    }
    class ComponentConfigurator {
        <<配置器>>
    }

    LogComponent ..|> Component : 实现
    LogComponent ..|> Reconfigurable : 实现
    MetricComponent ..|> Component : 实现
    MetricComponent ..|> Reconfigurable : 实现
    ComponentConfigurator o-- Component : 持有
    ComponentConfigurator ..> Reconfigurable : 探测
```

#### 112. 包装外观模式(Wrapper Facade)

```mermaid
classDiagram
    class DeviceWrapperFacade {
        <<包装外观>>
    }
    class LowLevelApi {
        <<底层函数库>>
    }

    DeviceWrapperFacade ..> LowLevelApi : 调用
```

#### 113. 子类沙盒模式(Subclass Sandbox)

```mermaid
classDiagram
    class SuperPower {
        <<abstract>>
        <<沙盒基类>>
    }
    class SkyLaunch {
        <<具体子类-技能一>>
    }
    class FlameDash {
        <<具体子类-技能二>>
    }

    SkyLaunch --|> SuperPower : 继承
    FlameDash --|> SuperPower : 继承
```

#### 114. 更新方法模式(Update Method)

```mermaid
classDiagram
    class GameObject {
        <<interface>>
        <<游戏对象>>
    }
    class GameWorld {
        <<主循环-世界>>
    }
    class Player {
        <<具体游戏对象-玩家>>
    }
    class Npc {
        <<具体游戏对象-NPC>>
    }
    class Drone {
        <<具体游戏对象-无人机>>
    }
    class HardcodedGameWorld {
        <<反例主循环>>
    }

    GameWorld o-- GameObject : 持有
    Player ..|> GameObject : 实现
    Npc ..|> GameObject : 实现
    Drone ..|> GameObject : 实现
```

#### 115. BFF 模式(Backend for Frontend)

```mermaid
classDiagram
    class MobileBff {
        <<BFF-手机端>>
    }
    class WebBff {
        <<BFF-网页端>>
    }
    class UserService {
        <<通用后端服务>>
    }
    class OrderService {
        <<通用后端服务>>
    }
    class User {
        <<数据模型>>
    }
    class Order {
        <<数据模型>>
    }

    MobileBff o-- UserService : 持有
    MobileBff o-- OrderService : 持有
    WebBff o-- UserService : 持有
    WebBff o-- OrderService : 持有
    UserService *-- User : 创建存储
    OrderService *-- Order : 创建存储
```

#### 116. 大使模式(Ambassador)

```mermaid
classDiagram
    class Client {
        <<客户端>>
    }
    class AmbassadorProxy {
        <<大使>>
    }
    class RemoteService {
        <<远程服务>>
    }

    Client o-- AmbassadorProxy : 持有
    AmbassadorProxy o-- RemoteService : 持有
```

#### 117. 防腐层模式(Anti-Corruption Layer)

```mermaid
classDiagram
    class DomainService {
        <<领域服务>>
    }
    class AclTranslator {
        <<防腐层>>
    }
    class LegacySystem {
        <<外部系统>>
    }
    class Customer {
        <<领域模型>>
    }

    AclTranslator ..> Customer : 创建输出
    DomainService ..> Customer : 消费
```

#### 118. 领域事件模式(Domain Event)

```mermaid
classDiagram
    class DomainEventListener {
        <<interface>>
        <<订阅者抽象>>
    }
    class DomainEventPublisher {
        <<发布器>>
    }
    class EmailListener {
        <<订阅者-邮件>>
    }
    class LogListener {
        <<订阅者-日志>>
    }
    class Order {
        <<聚合>>
    }
    class OrderCreatedEvent {
        <<领域事件>>
    }

    DomainEventPublisher o-- DomainEventListener : 持有
    EmailListener ..|> DomainEventListener : 实现
    LogListener ..|> DomainEventListener : 实现
    DomainEventPublisher ..> OrderCreatedEvent : 广播
    DomainEventListener ..> OrderCreatedEvent : 监听
    Order *-- OrderCreatedEvent : 创建持有
    Order ..> DomainEventPublisher : 发布
```

#### 119. 幂等消费模式(Idempotent Consumer)

```mermaid
classDiagram
    class IdempotentConsumer {
        <<幂等消费者>>
    }
    class MessageHandler {
        <<消息处理器>>
    }
    class NaiveConsumer {
        <<对比变体-反例>>
    }
    class Message {
        <<消息>>
    }

    IdempotentConsumer o-- MessageHandler : 持有
    NaiveConsumer o-- MessageHandler : 持有
    IdempotentConsumer ..> Message : 消费
    NaiveConsumer ..> Message : 消费
    MessageHandler ..> Message : 处理
```

#### 120. 事务发件箱模式(Transactional Outbox)

```mermaid
classDiagram
    class OrderService {
        <<业务服务>>
    }
    class OutboxTable {
        <<发件箱表>>
    }
    class OutboxMessage {
        <<发件箱消息>>
    }
    class OutboxStatus {
        <<enumeration>>
        <<状态值对象>>
    }
    class MessageRelay {
        <<消息中继>>
    }
    class MessageBroker {
        <<外部消息系统>>
    }
    class OrderServiceDirectSend {
        <<对比变体-反例>>
    }

    OrderService o-- OutboxTable : 持有
    OrderService ..> OutboxMessage : 创建写入
    OrderServiceDirectSend o-- MessageBroker : 持有
    OrderServiceDirectSend ..> OutboxMessage : 创建
    MessageRelay o-- OutboxTable : 轮询
    MessageRelay o-- MessageBroker : 投递
    MessageRelay ..> OutboxMessage : 轮询投递
    OutboxTable o-- OutboxMessage : 存储
    OutboxMessage o-- OutboxStatus : 状态
```

#### 121. 消息路由模式(Message Router)

```mermaid
classDiagram
    class MessageRouter {
        <<路由器>>
    }
    class MessageHandler {
        <<interface>>
        <<消息处理器>>
    }
    class OrderHandler {
        <<目的地处理器-订单>>
    }
    class PaymentHandler {
        <<目的地处理器-支付>>
    }
    class DefaultHandler {
        <<默认通道>>
    }
    class Message {
        <<消息>>
    }
    class HardcodedDispatcher {
        <<反例写法>>
    }

    OrderHandler ..|> MessageHandler : 实现
    PaymentHandler ..|> MessageHandler : 实现
    DefaultHandler ..|> MessageHandler : 实现
    MessageRouter o-- MessageHandler : 持有
    MessageRouter ..> Message : 分发
    MessageHandler ..> Message : 处理
    HardcodedDispatcher *-- OrderHandler : 创建
    HardcodedDispatcher *-- PaymentHandler : 创建
    HardcodedDispatcher ..> Message : 分发
```

#### 122. 拆分聚合模式(Splitter-Aggregator)

```mermaid
classDiagram
    class Splitter {
        <<拆分器>>
    }
    class ItemProcessor {
        <<处理器>>
    }
    class Aggregator {
        <<聚合器>>
    }
    class OrderMessage {
        <<大消息>>
    }
    class ItemMessage {
        <<小消息>>
    }
    class SerialKitchen {
        <<反例写法>>
    }

    Splitter ..> OrderMessage : 拆分输入
    Splitter ..> ItemMessage : 拆分输出
    ItemProcessor ..> ItemMessage : 处理
    SerialKitchen o-- ItemProcessor : 持有
    SerialKitchen ..> OrderMessage : 处理输入
    SerialKitchen ..> ItemMessage : 创建
```

#### 123. 死信队列模式(Dead Letter Queue)

```mermaid
classDiagram
    class MessageBroker {
        <<消息中转>>
    }
    class DeadLetterQueue {
        <<死信队列>>
    }
    class MessageProcessor {
        <<消息处理器>>
    }
    class Message {
        <<消息>>
    }
    class NaiveBrokerWithoutDlq {
        <<反例写法>>
    }

    MessageBroker o-- MessageProcessor : 持有
    MessageBroker o-- DeadLetterQueue : 持有
    MessageBroker o-- Message : 正常队列
    DeadLetterQueue o-- Message : 死信暂存
    MessageProcessor ..> Message : 处理
    NaiveBrokerWithoutDlq o-- MessageProcessor : 持有
    NaiveBrokerWithoutDlq ..> Message : 批量处理
```

#### 124. 空间分区模式(Spatial Partition)

```mermaid
classDiagram
    class Grid {
        <<空间网格>>
    }
    class Unit {
        <<单位>>
    }
    class BruteForceSearcher {
        <<反例写法>>
    }

    Grid o-- Unit : 存放
    BruteForceSearcher o-- Unit : 持有
```

**并发与对象管理类(28 种)**

#### 125. 工作者线程模式(Worker Thread)

```mermaid
classDiagram
    class Channel {
        <<通道>>
    }
    class ClientThread {
        <<客户端线程>>
    }
    class Request {
        <<请求>>
    }

    ClientThread o-- Channel : 持有
    ClientThread ..> Request : 创建
    Channel ..> Request : 接收请求
```

#### 126. 阻止模式(Balking)

```mermaid
classDiagram
    class Data {
        <<数据>>
    }
    class DataFile {
        <<数据文件>>
    }
    class SaverThread {
        <<保存线程>>
    }

    DataFile o-- Data : 持有
    SaverThread o-- DataFile : 持有
```

#### 127. 不可变对象模式(Immutable)

```mermaid
classDiagram
    class Person {
        <<不可变对象>>
    }
    class PersonPrinter {
        <<读者线程>>
    }

    PersonPrinter o-- Person : 持有
```

#### 128. 懒初始化模式(Lazy Initialization)

```mermaid
classDiagram
    class ExpensiveResource {
        <<昂贵资源>>
    }
    class ResourceHolder {
        <<资源持有者>>
    }

    ResourceHolder *-- ExpensiveResource : 懒创建
```

#### 129. 保护性暂挂模式(Guarded Suspension)

```mermaid
classDiagram
    class Request {
        <<请求>>
    }
    class RequestQueue {
        <<请求队列>>
    }
    class ClientThread {
        <<放数据线程>>
    }
    class ServerThread {
        <<取数据线程>>
    }

    RequestQueue o-- Request : 持有
    ClientThread o-- RequestQueue : 持有
    ServerThread o-- RequestQueue : 持有
    ClientThread ..> Request : 创建
    ServerThread ..> Request : 处理
```

#### 130. 读写锁模式(Read-Write Lock)

```mermaid
classDiagram
    class ReadWriteLock {
        <<读写锁>>
    }
    class SharedData {
        <<共享数据>>
    }
    class ReaderThread {
        <<读者线程>>
    }
    class WriterThread {
        <<写者线程>>
    }

    SharedData *-- ReadWriteLock : 持有锁
    ReaderThread o-- SharedData : 持有
    WriterThread o-- SharedData : 持有
```

#### 131. 生产者消费者模式(Producer-Consumer)

```mermaid
classDiagram
    class PCQueue {
        <<管道>>
    }
    class Producer {
        <<生产者>>
    }
    class Consumer {
        <<消费者>>
    }
    class Product {
        <<产品>>
    }

    PCQueue o-- Product : 持有
    Producer o-- PCQueue : 持有
    Consumer o-- PCQueue : 持有
    Producer ..> Product : 创建
    Consumer ..> Product : 消费
```

#### 132. 主动对象模式(Active Object)

```mermaid
classDiagram
    class ActiveObjectProxy {
        <<主动对象代理>>
    }
    class SchedulerThread {
        <<调度线程>>
    }
    class Task {
        <<任务>>
    }
    class TaskQueue {
        <<任务队列>>
    }

    ActiveObjectProxy *-- TaskQueue : 创建持有
    ActiveObjectProxy ..> SchedulerThread : 创建
    SchedulerThread o-- TaskQueue : 持有
    TaskQueue o-- Task : 持有
    ActiveObjectProxy ..> Task : 创建
    SchedulerThread ..> Task : 执行
```

#### 133. 承诺模式(Future/Promise)

```mermaid
classDiagram
    class Promise {
        <<承诺凭证>>
    }
    class AsyncExecutor {
        <<异步执行器>>
    }
    class SlowTaskFactory {
        <<任务工厂>>
    }
    class User {
        <<结果数据>>
    }

    AsyncExecutor ..> Promise : 创建凭证
    SlowTaskFactory ..> User : 创建结果
```

#### 134. 两阶段终止模式(Two-Phase Termination)

```mermaid
classDiagram
    class GracefulWorker {
        <<工作者线程>>
    }
```

#### 135. 线程特有存储模式(Thread-Specific Storage)

```mermaid
classDiagram
    class User {
        <<存储的数据>>
    }
    class UserContext {
        <<线程特有存储>>
    }
    class SharedUserContext {
        <<反例对照>>
    }
    class BusinessService {
        <<具体逻辑>>
    }
    class ClientThread {
        <<客户端线程>>
    }

    UserContext o-- User : 私有持有
    SharedUserContext o-- User : 公共持有
    ClientThread o-- User : 持有
    ClientThread *-- BusinessService : 创建并持有
    ClientThread ..> UserContext : 存取用户
    ClientThread ..> SharedUserContext : 存取用户
    BusinessService ..> UserContext : 取当前用户
```

#### 136. 每消息一线程模式(Thread-Per-Message)

```mermaid
classDiagram
    class Request {
        <<请求消息>>
    }
    class Helper {
        <<实际处理者>>
    }
    class Host {
        <<宿主>>
    }
    class PoolHost {
        <<宿主变体>>
    }

    Helper ..> Request : 处理
    Host *-- Helper : 创建并持有
    Host ..> Request : 受理
    PoolHost *-- Helper : 创建并持有
    PoolHost ..> Request : 受理
```

#### 137. 反应器模式(Reactor)

```mermaid
classDiagram
    class Event {
        <<事件>>
    }
    class EventHandler {
        <<interface>>
        <<处理器>>
    }
    class AcceptEventHandler {
        <<具体处理器>>
    }
    class ReadEventHandler {
        <<具体处理器>>
    }
    class Reactor {
        <<反应器事件循环>>
    }

    AcceptEventHandler ..|> EventHandler : 实现
    ReadEventHandler ..|> EventHandler : 实现
    EventHandler ..> Event : 处理
    AcceptEventHandler o-- Reactor : 派发目标
    AcceptEventHandler ..> Event : 创建
    ReadEventHandler ..> Event : 处理
    Reactor o-- Event : 事件队列
    Reactor o-- EventHandler : 持有处理器
```

#### 138. 半同步半异步模式(Half-Sync/Half-Async)

```mermaid
classDiagram
    class Task {
        <<任务>>
    }
    class TaskQueue {
        <<排队区>>
    }
    class AsyncTaskLayer {
        <<异步层>>
    }
    class SyncWorkerPool {
        <<同步层>>
    }
    class ThreadPoolAsyncLayer {
        <<异步层变体>>
    }

    TaskQueue o-- Task : 缓冲
    AsyncTaskLayer o-- TaskQueue : 持有
    AsyncTaskLayer ..> Task : 受理
    SyncWorkerPool o-- TaskQueue : 持有
    SyncWorkerPool ..> Task : 办理
    ThreadPoolAsyncLayer ..> Task : 受理
```

#### 139. 脏标记模式(Dirty Flag)

```mermaid
classDiagram
    class Document {
        <<带脏标志的对象>>
    }
    class NaiveDocument {
        <<对照变体>>
    }
    class Editor {
        <<修改者>>
    }
    class AutoSaver {
        <<保存者>>
    }

    Editor ..> Document : 编辑
    AutoSaver o-- Document : 持有
```

#### 140. 事件队列模式(Event Queue)

```mermaid
classDiagram
    class GameEventType {
        <<enumeration>>
        <<事件类型>>
    }
    class GameEvent {
        <<事件>>
    }
    class EventQueue {
        <<事件队列>>
    }
    class EventPublisher {
        <<发布者>>
    }
    class EventSubscriber {
        <<订阅者>>
    }

    GameEvent o-- GameEventType : 持有
    EventQueue o-- GameEvent : 缓冲
    EventPublisher o-- EventQueue : 持有
    EventPublisher ..> GameEvent : 创建
    EventPublisher ..> GameEventType : 使用类型
    EventSubscriber o-- EventQueue : 持有
    EventSubscriber ..> GameEvent : 处理
    EventSubscriber ..> GameEventType : 按类型分发
```

#### 141. 管程模式(Monitor Object)

```mermaid
classDiagram
    class MonitorCounter {
        <<管程>>
    }
    class LockConditionCounter {
        <<显式锁管程>>
    }
    class ConsumerTask {
        <<状态使用方>>
    }
    class WaitTask {
        <<纯等待者>>
    }
    class LockConsumerTask {
        <<状态使用方>>
    }
    class ProducerTask {
        <<状态修改者>>
    }

    ConsumerTask o-- MonitorCounter : 持有
    WaitTask o-- MonitorCounter : 持有
    ProducerTask o-- MonitorCounter : 持有
    LockConsumerTask o-- LockConditionCounter : 持有
```

#### 142. 写时复制模式(Copy-on-Write)

```mermaid
classDiagram
    class CopyOnWriteList {
        <<共享容器>>
    }
    class ReaderTask {
        <<读者>>
    }
    class WriterTask {
        <<写者>>
    }

    ReaderTask o-- CopyOnWriteList : 持有
    WriterTask o-- CopyOnWriteList : 持有
```

#### 143. 分治并发模式(Fork/Join)

```mermaid
classDiagram
    class SumTask {
        <<可分解任务>>
    }
```

#### 144. 领导者跟随模式(Leader-Follower)

```mermaid
classDiagram
    class LeaderFollowerPool {
        <<线程池>>
    }
    class Worker {
        <<工人>>
    }
    class Task {
        <<任务>>
    }
    class FixedPoolWorker {
        <<对照执行者>>
    }

    LeaderFollowerPool *-- Worker : 创建工人
    Worker o-- LeaderFollowerPool : 持有所属池
    LeaderFollowerPool o-- Task : 持有待办队列
    FixedPoolWorker o-- Task : 持有任务
```

#### 145. 屏障模式(Barrier)

```mermaid
classDiagram
    class Barrier {
        <<屏障>>
    }
    class TouristTask {
        <<参与者>>
    }
    class JdkBarrierRider {
        <<参与者>>
    }

    TouristTask o-- Barrier : 持有屏障
```

#### 146. 令牌桶限流模式(Token Bucket)

```mermaid
classDiagram
    class RateLimiter {
        <<interface>>
        <<限流器抽象>>
    }
    class TokenBucket {
        <<令牌桶>>
    }
    class FixedWindowRateLimiter {
        <<限流器变体>>
    }
    class RequestSender {
        <<请求方>>
    }

    TokenBucket ..|> RateLimiter : 实现
    FixedWindowRateLimiter ..|> RateLimiter : 实现
    RequestSender o-- RateLimiter : 持有限流器
```

#### 147. 舱壁隔离模式(Bulkhead)

```mermaid
classDiagram
    class Bulkhead {
        <<舱壁>>
    }
    class OrderService {
        <<慢业务任务>>
    }
    class UserService {
        <<快业务任务>>
    }
```

#### 148. 前摄器模式(Proactor)

```mermaid
classDiagram
    class CompletionHandler {
        <<interface>>
        <<完成处理器>>
    }
    class CompletionEvent {
        <<完成事件>>
    }
    class AsyncOperation {
        <<异步操作>>
    }
    class LogCompletionHandler {
        <<具体完成处理器>>
    }
    class Proactor {
        <<前摄器>>
    }

    LogCompletionHandler ..|> CompletionHandler : 实现
    CompletionEvent o-- CompletionHandler : 持有
    AsyncOperation o-- CompletionHandler : 持有
    AsyncOperation ..> Proactor : 投递事件
    AsyncOperation ..> CompletionEvent : 创建
    Proactor o-- CompletionEvent : 队列持有
    Proactor ..> AsyncOperation : 投递参数
    Proactor ..> CompletionHandler : 回调
```

#### 149. 域锁模式(Scoped Locking)

```mermaid
classDiagram
    class ScopedLock {
        <<域锁>>
    }
    class Counter {
        <<共享资源>>
    }
```

#### 150. 线程安全接口模式(Thread-Safe Interface)

```mermaid
classDiagram
    class CounterService {
        <<interface>>
        <<服务接口>>
    }
    class ThreadSafeCounterService {
        <<具体实现-安全版>>
    }
    class UnsafeCounterService {
        <<具体实现-不安全版>>
    }

    ThreadSafeCounterService ..|> CounterService : 实现
    UnsafeCounterService ..|> CounterService : 实现
```

#### 151. 异步完成令牌模式(Asynchronous Completion Token)

```mermaid
classDiagram
    class CompletionHandler {
        <<interface>>
        <<完成回调>>
    }
    class AsyncToken {
        <<令牌>>
    }
    class AsyncOperationManager {
        <<管理器>>
    }

    AsyncToken o-- CompletionHandler : 持有
    CompletionHandler ..> AsyncToken : 携带令牌
    AsyncOperationManager ..> AsyncToken : 创建
    AsyncOperationManager ..> CompletionHandler : 接收回调
```

#### 152. 背压模式(Backpressure)

```mermaid
classDiagram
    class ItemChannel {
        <<interface>>
        <<通道>>
    }
    class BoundedChannel {
        <<有界通道>>
    }
    class UnboundedChannel {
        <<反例写法>>
    }
    class Producer {
        <<生产者>>
    }
    class SlowConsumer {
        <<消费者>>
    }
    class Item {
        <<数据项>>
    }

    BoundedChannel ..|> ItemChannel : 实现
    UnboundedChannel ..|> ItemChannel : 实现
    Producer o-- ItemChannel : 持有
    SlowConsumer o-- ItemChannel : 持有
    Producer ..> Item : 创建
    BoundedChannel o-- Item : 缓存
    UnboundedChannel o-- Item : 缓存
```

## 六、环境要求

| 项目 | 要求 |
|---|---|
| JDK | 1.8+(本项目在 JDK 17 环境下以 `--release 8` 验证编译,源码严格限定 Java 8 语法与 API) |
| Maven | 3.6+(项目开发机验证版本为 3.6.0) |
| IDE | 任意支持 Maven 的 IDE(IntelliJ IDEA 推荐) |

## 七、快速开始

### 7.1 全量编译(152 个模块)

在项目根目录执行:

```bash
mvn -q compile
```

### 7.2 运行单个模式的演示

以单例模式为例:

```bash
# 方式一:编译单个模块后直接用 java 运行
mvn -q -pl design-pattern-singleton compile
java -cp design-pattern-singleton/target/classes com.example.designpattern.singleton.SingletonDemo

# 方式二:在 IDE 中直接运行 XxxDemo 类的 main 方法(推荐,输出最直观)
```

其余 151 个演示入口见[第三节](#三152-种设计模式一览)表格,类全限定名规则为 `com.example.designpattern.<模块单词小写>.<XxxDemo>`。

### 7.3 运行输出示例(单例模式)

```
========== 单例模式（Singleton）演示 ==========
饿汉式   两次获取同一实例？true（hashCode: 189568618 / 189568618）
懒汉式   两次获取同一实例？true（hashCode: 793589513 / 793589513）
枚举式   两次获取同一实例？true（hashCode: 1313922862 / 1313922862）
静态内部类式   两次获取同一实例？true（hashCode: 666988784 / 666988784）
==================================================
```

> 注:hashCode 的具体数值每次运行都不同(由 JVM 分配),示例的关键是看每种实现**前后两个数值相同**——证明两次获取到的是同一个实例。源码按饿汉式、懒汉式(DCL)、枚举式、静态内部类(Holder)式四种写法依次演示。

> 提示:Windows CMD/PowerShell 下若输出中文乱码,是控制台 GBK 编码与程序 UTF-8 输出不一致所致,加 `-Dfile.encoding=UTF-8` 运行,或在 IDE 中运行即可正常显示。

## 八、项目结构

```
DesignPattern
├── pom.xml                                   # 父 POM:统一管理 152 个子模块与依赖
├── README.md                                 # 本文档
├── design-pattern-singleton/                 # 每模块结构一致,以单例模块为例:
│   └── src/main/java/com/example/designpattern/singleton/
│       ├── SingletonDemo.java                # 演示入口(客户端),main 按步骤演示模式特征
│       ├── EagerSingleton.java               # 模式角色一:饿汉式单例实现
│       ├── LazySingleton.java                # 模式角色二:懒汉式(双检锁)实现
│       └── EnumSingleton.java                # 模式角色三:枚举式实现
├── design-pattern-abstract-factory/
│   └── src/main/java/com/example/designpattern/abstractfactory/
│       ├── WidgetFactory.java                # 角色:抽象工厂
│       ├── Button.java / TextField.java      # 角色:抽象产品
│       ├── MacButton.java / MacTextField.java    # 角色:Mac 具体产品
│       ├── WindowsButton.java / WindowsTextField.java  # 角色:Windows 具体产品
│       ├── MacWidgetFactory.java             # 角色:Mac 具体工厂
│       ├── WindowsWidgetFactory.java         # 角色:Windows 具体工厂
│       └── AbstractFactoryDemo.java          # 演示入口:切换两套产品族
├── design-pattern-adapter/                   # 结构型 7 模块
├── ...
├── design-pattern-chain-of-responsibility/   # 行为型 12 模块
├── ...
└── design-pattern-mvc/                       # J2EE 20 模块
```

每个模块内部都遵循"**一个模式角色一个类文件**"的布局:抽象角色用接口/抽象类,具体角色各自独立成类,Demo 类仅扮演客户端并串联演示,角色协作关系在每个类的"类结构"注释中都有完整说明。

## 九、注释阅读指南

本项目所有源码遵循统一的注释规范,读懂注释即读懂模式。

### 9.1 类注释(每个类/接口的声明上方)

```java
/**
 * 【抽象工厂模式】（Abstract Factory，创建型）——具体工厂：Mac 组件族
 * 角色：具体工厂（ConcreteFactory）
 * 类结构：实现抽象工厂 WidgetFactory，负责生产"Mac 产品族"——createButton() 返回
 *         MacButton、createTextField() 返回 MacTextField，二者风格配套……
 * 设计思路：把"Mac 按钮必须配 Mac 文本框"的配套约束固化在工厂内部……
 * 适用场景：应用需要整套 Mac 风格 UI 组件时实例化本工厂……
 * 通俗理解：点套餐——同一家店保证整套口味配套，不会混搭。
 */
```

- **首行**:模式中文名、英文名、类型(创建型/结构型/行为型/J2EE)、该类的一句话职责
- **角色**:该类在模式中扮演的角色(对应标准模式术语,如 ConcreteFactory)
- **类结构**:与同模块其他类的协作关系——谁创建它、谁调用它、它实现/继承谁
- **设计思路**:为什么这样设计、解决了什么痛点
- **适用场景**:何时使用该类,并附 Spring 等真实框架的对照
- **通俗理解**:一句生活化类比,零基础也能建立直觉

### 9.2 方法注释(所有方法,含 @Override 与 main)

```java
/**
 * 创建 Mac 风格按钮。
 * 返回类型声明为抽象产品 Button，客户端拿到的只是抽象接口，具体产品类型被屏蔽。
 *
 * @return Mac 风格按钮实例（MacButton）
 */
```

说明方法职责、`@param` 参数含义、`@return` 返回内容,以及该方法的线程安全、扩展性等设计考量。

### 9.3 行注释(关键代码行上方)

```java
// 固定返回 MacButton：把"同族配套"的约束固化在工厂内部，
// 客户端绝无可能从本工厂拿到其他风格的按钮
return new MacButton();
```

两行式注释:先说**这行在做什么**,再说**为什么这么做**。`main` 方法中每个演示步骤的注释还会点明"该步骤演示了模式的哪个特性"。

### 9.4 技术术语白话解释

首次出现的技术术语会用括号加白话解释,例如:

```java
// 接口（约定类必须提供哪些方法的合同）
// 开闭原则（对扩展开放、对修改关闭）
// 双检锁（先判空再加锁，锁内再判空，防止并发创建多个实例）
```

## 十、学习路线建议

1. **先学创建型 8 种**(单例 → 多例 → 简单工厂 → 工厂方法 → 抽象工厂 → 建造者 → 原型 → 单态):最简单,解决"对象怎么来"
2. **再学结构型 7 种**(适配器 → 代理 → 装饰器 → 组合 → 外观 → 桥接 → 享元):解决"类和对象怎么组合",其中适配器、代理、装饰器最常用
3. **后学行为型 12 种**(观察者 → 策略 → 模板方法 → 状态 → 责任链 → 命令 → 迭代器 → 备忘录 → 中介者 → 解释器 → 访问者 → 无环访问者):解决"对象怎么协作",观察者、策略、模板方法在真实项目中出现频率最高
4. **再学 J2EE 20 模式**:它们其实是前面模式在企业分层架构中的组合应用,学完前 23 种再看会豁然开朗
5. **最后学扩展 105 模式**:其中架构设计类(依赖注入、断路器、事件溯源、防腐层等)是真实项目中的"日常用语";并发类(生产者消费者、读写锁、反应器、管程等)建议配合 Java 并发基础(java.util.concurrent 包)一起学,模块注释中均有白话讲解

每个模式的推荐学习方式:先扫一眼[第四节](#四152-种模式类图)对应类图建立结构感 → 再读模块中接口/抽象类(骨架)→ 再读各具体实现类(角色,同一模式的多实现变体对比着读)→ 运行 `XxxDemo` 看输出、对照 `main` 中的步骤注释验证理解 → 最后回看[第五节](#五152-种模式详解)的四要素总结,对照"Java 经典实现"与"框架应用"做延伸阅读。

## 十一、注意事项

- **代码只使用 JDK 标准库**:`spring-boot-starter` 依赖仅用于版本管理与注释中的框架对照讲解,所有 Demo 均可脱离 Spring 直接运行
- **JDK 8 语法约束**:源码严格限定 Java 8 语法与 API(不使用 `List.of`、`var`、`String.isBlank` 等 JDK 9+ 特性),在 JDK 17 下编译已验证
- **编译请使用 Maven 3.6+**:过老的 Maven 版本可能无法正确解析 Spring Boot 父 POM
- **责任链模式的链式组装**:`Handler.setNext` 返回 next 而非 this(返回 this 会覆盖前一个节点),组装链时 `a.setNext(b).setNext(c)` 才能得到 a→b→c,注释中有详解
