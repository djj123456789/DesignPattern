package com.example.designpattern.featureflag;

/**
 * 【特性开关模式】（Feature Flag，架构类）——新支付实现：模拟聚合支付的灰度新逻辑
 * 意图：代表正在灰度上线的新功能，被开关控制着逐步放量。
 * 角色：新实现（New Implementation），特性开关模式中准备替换旧实现的一方。
 * 类结构：实现 PaymentService 接口；开关开启时被 FeatureFlagDemo 选择执行。
 * 设计思路：新实现上线初期不敢全量放开（怕有坑），先放进开关后面小范围验证；
 *         验证 OK 再逐步放量（灰度发布：新功能先给一小部分用户用，没问题再慢慢扩大到全员），
 *         出问题随时关闭开关回到旧逻辑（紧急回滚）。
 * 适用场景：聚合支付、新算法、新接口等"新版功能"的上线过渡期。
 * 通俗理解：新支付就是刚买的新收银机——更快更好用（到账快），但没经受过大规模考验；
 *         老板给它接了个独立电闸（开关），先让少数顾客体验，稳了再全面启用。
 */
public class NewPaymentService implements PaymentService {

    /**
     * 执行新支付流程：模拟聚合支付（新逻辑：一次调用、到账快）
     * @param amount 支付金额（元）
     */
    @Override
    public void pay(int amount) {
        // 模拟新逻辑：聚合支付平台一次调用完成路由与扣款——步骤少、到账快
        System.out.println("[新支付] 聚合支付 " + amount + " 元：一键路由最优渠道 → 实时扣款（到账快，约 2 秒）");
    }
}
