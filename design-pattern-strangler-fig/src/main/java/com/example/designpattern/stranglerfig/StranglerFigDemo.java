package com.example.designpattern.stranglerfig;

/**
 * 【绞杀者模式】（Strangler Fig，架构模式）模式演示：
 * 门面按路由表把用户查询分给新系统、订单查询分给遗留系统；
 * 迁移一项功能只需改路由表一项，出问题随时回退，并演示按用户灰度分流的变体。
 * <p>
 * 职责：作为程序入口，演示绞杀者模式"渐进替换、风险可控、随时可回退"的完整机制。
 * <p>
 * 角色：客户端（Client）——扮演只与门面打交道的业务调用方。
 * <p>
 * 类结构：本类初始化新旧两个系统与门面，全程只调门面的方法；
 * 通过"迁移前 → 迁移 → 迁移后 → 回退"四连拍，直观展示路由表如何控制流量走向。
 * <p>
 * 设计思路：演示遵循真实改造节奏——先看初始路由表（哪些已迁哪些未迁），
 * 再验证已迁移/未迁移功能各走各的后端，然后用 migrate 迁移订单功能（只改一项配置），
 * 最后 rollback 回退（证明可逆）；中间穿插灰度分流变体（按用户分批切流量）。
 * <p>
 * 适用场景：理解微服务化改造、网关路由分流（Spring Cloud Gateway / Nginx）的入门演示。
 * <p>
 * 通俗理解：客户只打"总机"（门面）——话务员看转接表（路由表）把"用户"电话接进新办公室，
 * "订单"电话仍接进老办公室；订单部门搬家后改一行转接表，客户号码不用变；
 * 搬过去发现网线没接好？改回转接表，电话立刻回老办公室。
 * <p>
 * 运行方式：java com.example.designpattern.stranglerfig.StranglerFigDemo
 */
public class StranglerFigDemo {

    /**
     * 程序入口：演示按路由表分流、迁移一项功能、灰度分流变体、随时回退
     * @param args 命令行参数（本演示未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 绞杀者（Strangler Fig）演示 ==========");

        // 1. 初始化新旧系统与门面：演示"门面是所有请求的唯一入口"——客户端只认门面，不感知背后有两个系统
        System.out.println("[1. 初始化遗留系统、新系统与绞杀者门面]");
        StranglerProxy proxy = new StranglerProxy(new LegacySystem(), new NewSystem());
        proxy.printRouteTable();

        // 2. 用户查询：演示"已迁移功能走新系统"——路由表 user=true，请求被转发给新系统
        System.out.println("[2. 用户查询（已迁移功能）]");
        proxy.queryUser(1001);

        // 3. 订单查询：演示"未迁移功能继续走遗留系统"——业务不断档，老功能原地服役
        System.out.println("[3. 订单查询（未迁移功能）]");
        proxy.queryOrder(9001);

        // 4. 灰度分流变体：演示"按用户分批切流量"——偶数编号用户走新系统、奇数走旧系统，先小范围验证
        System.out.println("[4. 变体对比：按用户灰度分流]");
        proxy.queryUserByGray(1002);
        proxy.queryUserByGray(1003);

        // 5. 迁移订单功能：演示"渐进替换"——一次只迁移一块，而且只需改路由表一项，代码零修改
        System.out.println("[5. 迁移订单功能（只改路由表一项）]");
        proxy.migrate("order");
        proxy.printRouteTable();

        // 6. 再查订单：演示"迁移后流量自动切到新系统"——客户端调用代码完全不变
        System.out.println("[6. 订单查询（迁移后）]");
        proxy.queryOrder(9001);

        // 7. 回退订单功能：演示"风险可控、随时可回退"——新系统出问题，改回路由表即可，业务秒回老系统
        System.out.println("[7. 回退订单功能（随时可回退）]");
        proxy.rollback("order");
        proxy.queryOrder(9001);

        // 8. 小结：绞杀者像绞杀榕一样一块块"缠住"旧系统，直到旧系统枯死退役
        System.out.println("[8. 小结]");
        System.out.println("  绞杀者模式 = 门面统一入口 + 路由表控制流量：新系统一块块长出来，老系统一块块退役；");
        System.out.println("  渐进替换、风险可控、随时可回退——这正是单体老系统微服务化改造的主流打法。");

        System.out.println("==================================================");
    }
}
