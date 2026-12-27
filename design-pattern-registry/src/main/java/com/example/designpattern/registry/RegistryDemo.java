package com.example.designpattern.registry;

/**
 * 【注册表模式】（Registry，架构/持久层常用模式）模式演示：
 * 登记 → 按名查找 → 共享同实例 → 注销 → 清空，并与"到处传参"的旧做法对比。
 * <p>
 * 职责：作为程序入口，演示注册表模式"登记、查找、共享、移除"的全流程及使用风险。
 * <p>
 * 角色：客户端（Client）——本演示类扮演使用注册表的客户端角色。
 * <p>
 * 类结构：本类全程只依赖 Service 接口与 Registry 静态方法，
 * 不 new 具体服务、不传递任何服务参数，直观体现注册表"凭名字取对象"的便利。
 * <p>
 * 设计思路：先演示"层层传参"的笨重写法作为对照，再演示注册表按名查找的轻便写法；
 * 随后验证同名查找返回同一实例（全局共享）、注销后查不到、清空后登记簿为空；
 * 最后用"同名登记会悄悄顶替旧实例"提示注册表过度使用的风险。
 * <p>
 * 适用场景：理解 Spring 容器（Bean 名 → 实例）、JNDI、RMI Registry 等全局查找机制的入门演示。
 * <p>
 * 通俗理解：先演"没有门卫室时，包裹只能一家家接力传"；
 * 再演"有了门卫室登记本，谁要谁报名字去领"；
 * 最后提醒"登记本也得有人管，否则越写越乱"。
 * <p>
 * 运行方式：java com.example.designpattern.registry.RegistryDemo
 */
public class RegistryDemo {

    /**
     * 程序入口：分六步演示注册表模式的登记、查找、共享、注销、清空及风险提示。
     * @param args 命令行参数（本演示未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 注册表（Registry）演示 ==========");

        // 1. 登记服务：演示 Registry 的"登记"特性——把实例按名字记入全局登记簿，之后凭名可取
        System.out.println("[1. 登记两个服务]");
        Registry.register(new UserService());
        Registry.register(new OrderService());

        // 2. 按名查找并执行：演示 Registry 的"按名查找"特性——客户端无需 new 具体类，报名字就能拿到
        System.out.println("[2. 按名查找并执行]");
        Service userService = Registry.lookup("UserService");
        if (userService != null) {
            userService.execute();
        }
        Service orderService = Registry.lookup("OrderService");
        if (orderService != null) {
            orderService.execute();
        }

        // 3. 再次查找同名服务：演示"全局共享同一实例"特性——两次查找拿到同一个对象（== 比较为 true）
        System.out.println("[3. 两次查找同名服务是否为同一实例]");
        Service userServiceAgain = Registry.lookup("UserService");
        System.out.println("  两次查找 UserService 是同一实例？" + (userService == userServiceAgain));

        // 4. 对比旧做法：演示 Registry 相比"到处传参"（传递依赖：把对象作为参数一层层传下去）的便利——
        //    旧写法：服务对象要从构造参数/方法参数层层接力传递；新写法：谁需要谁直接按名 lookup，零传参
        System.out.println("[4. 对比：到处传参 vs 注册表按名查找]");
        System.out.println("  旧做法（层层传参）：方法签名变成 doWork(Service s)，每个中间环节都要多写一个参数，传递链路一变全都得改");
        System.out.println("  新做法（注册表）：任意方法内部直接 Registry.lookup(\"UserService\")，一个参数都不用加");
        doWorkOldStyle(new UserService());   // 旧做法：必须显式把服务对象当作参数传进去
        doWorkNewStyle();                    // 新做法：方法内部自己从注册表按名取，调用方零传参

        // 5. 注销服务：演示 Registry 的"移除"特性——注销后按名查找返回 null，登记簿可维护
        System.out.println("[5. 注销 OrderService 后再查找]");
        Registry.remove("OrderService");
        System.out.println("  再查找 OrderService 得到：" + Registry.lookup("OrderService"));

        // 6. 覆盖风险与清空：演示"同名登记会悄悄顶替旧实例"的隐患（过度使用风险），
        //    以及登记簿可整体清空（可维护性）——提醒注册表要克制使用、及时清理
        System.out.println("[6. 同名覆盖风险与清空登记簿]");
        Registry.register(new UserService());   // 同名再登记：旧实例被悄悄顶替，全局使用者无感知
        System.out.println("  当前登记名：" + Registry.names());
        Registry.removeAll();                   // 清空：演示登记簿是可清理的，用完即清避免无限膨胀
        System.out.println("  清空后登记名：" + Registry.names());

        System.out.println("==================================================");
    }

    /**
     * 旧做法演示：把服务对象作为参数传进方法（传递依赖，即对象要一路接力传下去）
     * @param service 由调用方显式传入的服务实例
     */
    private static void doWorkOldStyle(Service service) {
        System.out.println("  [旧做法] 收到外部传入的服务，开始干活...");
        service.execute();
    }

    /**
     * 新做法演示：方法内部直接从注册表按名查找服务，调用方无需传递任何参数
     */
    private static void doWorkNewStyle() {
        System.out.println("  [新做法] 自己从注册表按名取服务，开始干活...");
        Service service = Registry.lookup("UserService");
        if (service != null) {
            service.execute();
        }
    }
}
