package com.example.designpattern.featureflag;

/**
 * 【特性开关模式】（Feature Flag，架构类）——旧支付实现：模拟银行卡直连的存量逻辑
 * 意图：代表已经稳定运行多年的"存量功能"，是新功能灰度期间的兜底方案。
 * 角色：旧实现（Legacy Implementation），特性开关模式中被新实现替换的一方。
 * 类结构：实现 PaymentService 接口；开关关闭时被 FeatureFlagDemo 选择执行。
 * 设计思路：旧实现一行不改、保持原样——特性开关的核心价值正是"新逻辑渐进替换旧逻辑"，
 *         旧逻辑作为兜底始终可用，新逻辑出问题时关闭开关即可回退。
 * 适用场景：存量系统改造：银行直连、老支付网关、旧版算法等"运行多年但不敢直接删"的代码。
 * 通俗理解：旧支付就是店里那台用了十年的老收银机——笨重、慢，但熟门熟路不会出错；
 *         新机器（新支付）试用期里，老机器一直插着电备用，随时能顶上。
 */
public class OldPaymentService implements PaymentService {

    /**
     * 执行旧支付流程：模拟银行卡直连扣款（老逻辑：步骤多、到账慢）
     * @param amount 支付金额（元）
     */
    @Override
    public void pay(int amount) {
        // 模拟老逻辑：卡号直连银行、逐笔校验、人工对账——步骤多、到账慢
        System.out.println("[旧支付] 银行卡直连扣款 " + amount + " 元：校验卡号 → 调用银行接口 → 人工对账（到账慢，约 2 小时）");
    }
}
