package com.example.designpattern.featureflag;

/**
 * 【特性开关模式】（Feature Flag，架构类）——演示客户端：同一调用路径随开关切换新旧支付，并演示 A/B 分组
 * 类结构：FeatureFlagDemo 扮演客户端（Client）角色，组装配置中心 FeatureFlags、
 *         开关服务 FeatureToggleService 与新旧两个支付实现；
 *         payWithToggle 是本演示私有方法，模拟真实业务里"先问开关再选实现"的统一调用路径。
 * 设计思路：验收特性开关的三大用途——(1) 灰度发布：新功能不重启、不发版，改开关即上线；
 *         (2) 紧急回滚：新功能出问题，关开关秒回旧逻辑；(3) A/B 测试：不同分组读不同开关值。
 * 适用场景：教学演示，直观对比开关开/关两种状态下同一段业务代码的走向差异。
 * 运行方式：java com.example.designpattern.featureflag.FeatureFlagDemo
 * 通俗理解：演示就是店里收银台的一天——老板先让老收银机顶着（开关关），
 *         下午把新机器的电闸拉上试试（开关开），发现不对劲马上又拉下来（回滚）；
 *         再给 A 柜台开新机、B 柜台保持旧机（A/B 测试），对比哪边顾客更满意。
 */
public class FeatureFlagDemo {

    /** 新支付功能的开关名：全演示统一使用这一个开关 */
    private static final String NEW_PAYMENT_KEY = "new_payment";

    /**
     * 程序入口：演示特性开关的默认关闭、灰度上线、紧急回滚与 A/B 分组
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 特性开关模式（Feature Flag）演示 ==========");

        // 1. 组装：配置中心 + 开关服务 + 新旧两个支付实现（初始不设开关，默认关闭）
        //    演示特征：开关值不在代码里写死，而是存在配置中心——这正是"改开关不用改代码"的前提
        FeatureFlags flags = new FeatureFlags();
        FeatureToggleService toggleService = new FeatureToggleService(flags);
        PaymentService oldPayment = new OldPaymentService();
        PaymentService newPayment = new NewPaymentService();
        System.out.println("初始状态：'" + NEW_PAYMENT_KEY + "' 开关未设置（默认关闭，新功能默认不生效）\n");

        // 2. 开关关闭：同一调用路径走旧支付（存量逻辑）
        //    演示特征：业务代码每次支付前"先问开关"——开关关着，就走旧逻辑；
        //    这就是灰度发布的第一步：新代码已部署，但开关让所有流量还走旧路径
        System.out.println("--- 第 2 步：开关关闭 → 走旧支付（银行卡直连） ---");
        payWithToggle(toggleService, oldPayment, newPayment, 100);
        System.out.println();

        // 3. 运行时打开开关（不发版、不重启，只改配置）：同一调用路径立刻走新支付
        //    演示特征：灰度发布的核心——新功能上线 = 改一个开关值；
        //    调用路径一行代码没动，行为却切换了（配置驱动行为）
        System.out.println("--- 第 3 步：运行时打开开关 → 同一路径走新支付（聚合支付） ---");
        flags.setEnabled(NEW_PAYMENT_KEY, true);
        payWithToggle(toggleService, oldPayment, newPayment, 200);
        System.out.println();

        // 4. 运行时再关闭开关：秒回旧逻辑
        //    演示特征：紧急回滚——新逻辑在生产上出问题时，关闭开关立即退回旧逻辑，
        //    比"回滚代码重新发版"快得多，这是特性开关最有价值的能力
        System.out.println("--- 第 4 步：紧急回滚——关闭开关 → 立刻退回旧支付 ---");
        flags.setEnabled(NEW_PAYMENT_KEY, false);
        payWithToggle(toggleService, oldPayment, newPayment, 300);
        System.out.println();

        // 5. A/B 测试变体：两个用户分组使用两套开关配置
        //    演示特征：同一份代码、同一套服务，只给不同分组注入不同的开关配置，
        //    A 组（实验组）开新支付、B 组（对照组）保持旧支付——两组行为对比就是 A/B 测试
        System.out.println("--- 第 5 步：A/B 测试——实验组开新支付，对照组保持旧支付 ---");
        FeatureFlags flagsForGroupA = new FeatureFlags();
        flagsForGroupA.setEnabled(NEW_PAYMENT_KEY, true);   // 实验组：开新支付
        FeatureFlags flagsForGroupB = new FeatureFlags();   // 对照组：不设置，默认关闭
        System.out.println("[A 组（实验组）用户支付]");
        payWithToggle(new FeatureToggleService(flagsForGroupA), oldPayment, newPayment, 50);
        System.out.println("[B 组（对照组）用户支付]");
        payWithToggle(new FeatureToggleService(flagsForGroupB), oldPayment, newPayment, 50);
        System.out.println();

        // 6. 真实框架对照（仅注释讲解）：
        //    Spring Cloud Config / Nacos / Apollo：把开关值放到远程配置中心，改配置即时下发到各服务；
        //    Togglz / LaunchDarkly：专业的特性开关平台，提供按用户、按比例放量、审计等能力。
        System.out.println("--- 第 6 步：框架对照 —— Spring Cloud Config 管配置，Togglz/LaunchDarkly 管放量 ---");

        System.out.println("==================================================");
    }

    /**
     * 统一支付调用路径：先问开关，再选择新旧实现（真实业务代码中只有这一个方法，开关切换对它是透明的）
     * @param toggleService 开关服务
     * @param oldPayment    旧支付实现
     * @param newPayment    新支付实现
     * @param amount        支付金额（元）
     */
    private static void payWithToggle(FeatureToggleService toggleService, PaymentService oldPayment, PaymentService newPayment, int amount) {
        // 关键一行：路由判断（根据条件选一条执行路径）——开关开走新、关走旧；
        // 业务方法其余逻辑与开关完全无关，因此切换实现不需要改业务代码
        if (toggleService.isEnabled(NEW_PAYMENT_KEY)) {
            newPayment.pay(amount);
        } else {
            oldPayment.pay(amount);
        }
    }
}
