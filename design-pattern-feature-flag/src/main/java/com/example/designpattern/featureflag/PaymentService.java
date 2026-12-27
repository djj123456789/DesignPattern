package com.example.designpattern.featureflag;

/**
 * 【特性开关模式】（Feature Flag，架构类）——抽象支付服务：声明统一的支付行为契约
 * 意图：新旧两种支付实现共用同一个接口，开关切换时调用方代码零改动。
 * 角色：抽象服务（Service Interface），特性开关模式中"被切换的功能"的抽象。
 * 类结构：被旧支付 OldPaymentService 与新支付 NewPaymentService 实现；
 *         被 FeatureFlagDemo 在开关开/关两种状态下选择调用。
 * 设计思路：特性开关要切换的"新/旧逻辑"必须实现同一接口——开关只决定
 *         "用哪个实现对象"，不关心实现细节；这也是"面向接口编程"在灰度发布中的价值。
 * 适用场景：任何有新旧两版实现、需要灰度切换的功能；
 *          Spring 对照：同一接口多个实现 bean 用 @ConditionalOnProperty 按配置选择装配。
 * 通俗理解：本接口就是收银台统一的"付款"动作——旧收银机和新收银机都必须支持
 *         "刷一下就把钱收了"（pay），换机器（切换实现）时收银流程不用重学。
 */
public interface PaymentService {

    /**
     * 执行支付
     * @param amount 支付金额（元）
     */
    void pay(int amount);
}
