package com.example.designpattern.dependencyinjection;

/**
 * 【依赖注入】（Dependency Injection，架构类）——演示：三种注入方式对比——手动构造注入 / 容器自动注入 / setter 注入
 * 角色：客户端（Client），依赖注入模式的演示入口。
 * 类结构：依次使用 UserServiceImpl（构造注入）、FieldInjectedService（容器字段注入）、
 *         SetterInjectedService（setter 注入）三个实现完成同一注册业务，
 *         直观对比"依赖从哪来"的三种答案。
 * 设计思路：先用最原始的手动构造注入建立"创建权在调用方"的基线，
 *         再引入 MiniContainer 展示"创建权反转给容器"（控制反转 IoC 的核心），
 *         最后用 setter 注入展示第三种补给方式并点出各自的取舍；
 *         三种方式共用同一个 UserService 接口，证明装配方式变化不影响业务契约。
 * 适用场景：理解 Spring 容器/IoC 原理的第一课——Spring 的 @Autowired 本质就是
 *         容器帮你完成本演示中 MiniContainer 所做的注册、实例化、注入三步。
 * 通俗理解：就像办公室配电脑的三种方式——方式一：入职前领导亲手把电脑交给你（构造注入）；
 *         方式二：入职后行政系统看到你的工位单自动把电脑放到位（容器注入）；
 *         方式三：入职后你自己填申领单领电脑（setter 注入）。
 *         不管哪种，电脑都到位了，工作照常干。
 * 运行方式：java com.example.designpattern.dependencyinjection.DependencyInjectionDemo
 */
public class DependencyInjectionDemo {

    /**
     * 程序入口：按"手动构造注入 → 容器自动注入 → setter 注入"三种方式演示依赖注入
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 依赖注入（Dependency Injection）演示 ==========");
        System.out.println("核心问题：UserService 需要一个 UserRepository 才能干活，这个依赖从哪来？\n");

        // ================= 方式一：手动构造注入 =================
        // 演示特征：创建权在调用方——调用方先 new 出依赖，再通过构造器把依赖塞给业务对象
        System.out.println("--- 方式一：手动构造注入（创建权在调用方手里） ---");
        // 第 1 步：调用方亲自 new 出依赖对象（创建顺序由调用方自己掌控）
        UserRepository manualRepository = new UserRepositoryImpl();
        // 第 2 步：通过构造器把依赖传入——依赖是 private final，创建后不可更换（构造注入的特征）
        UserService constructorService = new UserServiceImpl(manualRepository);
        // 第 3 步：业务调用成功——对象一出生依赖就齐了，用起来最安心
        constructorService.register(new User("张三", 25));
        System.out.println("  结论：依赖由调用方亲手创建并传入，控制权完全在调用方\n");

        // ================= 方式二：容器自动注入 =================
        // 演示特征：控制反转（IoC）——创建与装配的活儿交给容器，调用方只"点单"（声明需要什么）
        System.out.println("--- 方式二：容器自动注入（创建权反转给容器——控制反转 IoC） ---");
        // 第 4 步：注册映射——告诉容器"要 UserRepository 就给 UserRepositoryImpl，
        //        要 UserService 就给 FieldInjectedService"（对照 Spring 的 bean 注册）
        MiniContainer container = new MiniContainer();
        container.register(UserRepository.class, UserRepositoryImpl.class);
        container.register(UserService.class, FieldInjectedService.class);
        // 第 5 步：向容器"点单"——容器反射实例化 FieldInjectedService，扫描 @Inject 字段自动注入依赖
        UserService containerService = container.create(UserService.class);
        // 第 6 步：业务调用成功——依赖由容器悄悄注入，业务代码毫无感知
        containerService.register(new User("李四", 30));
        // 第 7 步：再 create 一次返回同一实例——对照 Spring 默认单例作用域（singleton）
        UserService againService = container.create(UserService.class);
        System.out.println("  两次 create 返回同一实例？" + (containerService == againService)
                + "（默认单例作用域，对照 Spring 的 singleton bean）");
        // 第 8 步：从容器取出存储层，查到刚才的用户——证明注入进业务对象的正是容器里的同一个存储层实例
        UserRepository containerRepository = container.create(UserRepository.class);
        System.out.println("  容器中的存储层按 id=1 查询 → " + containerRepository.findById(1)
                + "（证明业务对象注入的正是这个共享实例）\n");

        // ================= 方式三：setter 注入 =================
        // 演示特征：对象先创建、依赖后补——依赖可更换，但也可能忘记注入
        System.out.println("--- 方式三：setter 注入（对象创建后用 setter 补依赖） ---");
        // 第 9 步：先 new 出业务对象（此时依赖缺失，register 会报错——setter 注入的固有风险）
        SetterInjectedService setterService = new SetterInjectedService();
        System.out.println("  故意在注入前调用业务方法，观察后果：");
        try {
            setterService.register(new User("王五", 35));
        } catch (IllegalStateException e) {
            System.out.println("  捕获异常：" + e.getMessage());
        }
        // 第 10 步：调用 setter 把依赖补进来（对象已创建，依赖后到）
        setterService.setRepository(new UserRepositoryImpl());
        // 第 11 步：补上依赖后业务调用成功
        setterService.register(new User("王五", 35));
        System.out.println("  结论：依赖可以事后补，甚至可以中途换，但忘记注入的风险需要自己承担\n");

        // ================= 小结 =================
        // 演示特征：三种方式共用同一个 UserService 接口——装配方式随意换，业务契约不动
        System.out.println("--- 三种注入方式小结 ---");
        System.out.println("  构造注入：依赖必传（编译期强制）、不可变，Spring 官方推荐；");
        System.out.println("  字段注入：写法最简，依赖由容器注入，离开容器手动 new 会踩空；");
        System.out.println("  setter 注入：灵活可换，适合可选依赖，但有忘记注入的风险。");
        System.out.println("  Spring 对照：@Autowired 加在构造器/字段/setter 上，即分别对应这三种注入方式。");
        System.out.println("==================================================");
    }
}
