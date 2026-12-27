package com.example.designpattern.servicestub;

/**
 * 【服务桩模式】(Service Stub,架构类)——真实支付服务:对接真实支付网关的实现,当前尚未部署上线
 * 角色:真实服务(Real Service)——最终要接入生产环境的实现;本演示中它是"迟迟无法联调"的那一方。
 * 类结构:deployed 标志模拟"网关是否部署上线";pay() 未部署时打印提示并抛 IllegalStateException,
 *         已部署时模拟真实网关调用(随机耗时 300~600ms)并返回带随机流水号的结果——慢与不可预期正是真实依赖的特征。
 * 设计思路:真实服务两个特征让联调无法进行:(1) 未就绪就报错,业务代码一调就崩;
 *         (2) 就绪后也慢、结果不可复现,无法支撑反复调试。
 *         因此引入服务桩顶替——桩响应快且可预期,等真实服务可用时再无缝替换(替身与真身同一接口)。
 * 适用场景:第三方支付、短信、物流查询等外部网关对接;Dubbo 远程服务未上线时
 *         用本地存根先行联调、真实服务上线后自动切回,即本模式的生产版。
 * 通俗理解:还没交付的"真楼"——现在进去看,电梯没通电(调用报错);
 *         就算哪天通电了,上楼也要等半天、每层停靠还不一样(慢且不可预期);
 *         所以先看样板间(桩),真楼交付后直接搬进去住。
 */
public class RealPaymentService implements PaymentService {

    /** 部署标志:模拟"真实支付网关是否上线"(false=尚未部署,true=已上线可用) */
    private boolean deployed;

    /**
     * 构造:默认未部署(外部依赖未就绪正是引入桩的前提)
     */
    public RealPaymentService() {
        this.deployed = false;
    }

    /**
     * 模拟支付网关"部署上线"(由运维/发布流程触发,演示时手动调用)
     */
    public void deploy() {
        this.deployed = true;
        System.out.println("  【真实支付网关】部署上线完成,可以对外提供服务");
    }

    /**
     * 执行真实支付:未部署时直接失败,已部署时模拟网关调用(慢 + 结果随机)
     * @param amount 支付金额(元)
     * @return 支付成功时返回带网关流水号的结果描述
     */
    @Override
    public String pay(int amount) {
        if (!deployed) {
            // 未部署:真实依赖最常见的状态——联调阶段一调就崩,这正是必须先造桩的原因
            System.out.println("  【真实支付网关】尚未部署上线,调用失败!");
            throw new IllegalStateException("真实支付网关未部署,无法完成支付(联调阶段请使用服务桩)");
        }
        long cost = 300 + (long) (Math.random() * 300); // 300~600ms:真实网络调用又慢又不可预期
        try {
            Thread.sleep(cost);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 恢复中断标志(并发编程的礼貌做法)
        }
        String flowNo = "REAL-" + (100000 + (int) (Math.random() * 900000)); // 随机流水号:每次结果都不同,无法复现
        System.out.println("  【真实支付网关】处理完成(耗时 " + cost + " ms)");
        return "真实支付成功,网关流水号 " + flowNo;
    }
}
