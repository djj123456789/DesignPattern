package com.example.designpattern.saga;

/**
 * 【SAGA 模式】（Saga，架构类）——局部事务步骤：扣款，从用户账户扣除订单金额（模拟）
 * 意图：把长事务拆成可独立提交的局部事务，失败靠逆序补偿保证最终一致；本步骤负责“扣款”这一段。
 * 角色：局部事务步骤（SagaStep）的具体实现——支付步骤。
 * 类结构：实现 SagaStep；execute() 模拟“账户扣款已提交”并返回 true，compensate() 模拟“退款回账户”；
 *         由 SagaOrchestrator 编排调用，是链条的第二步——它成功但后续失败时，必须把扣走的钱退回去（补偿）。
 * 设计思路：扣款是最敏感的一步——一旦扣了钱而后续步骤失败，不补偿就会“钱货两空”；
 *         因此它的 compensate() 就是“退款”，语义与 execute() 完全相反（一扣一退，数据回到原样）。
 * 适用场景：微服务订单支付链路中的支付域；所有“扣钱”类局部事务。
 * 通俗理解：接力搬箱子的第二棒——支付小哥把箱子搬到账房扣了钱（扣款），本子上记下
 *         “若后面出事，把钱原路退回去”（退款就是本步骤的补偿）。
 */
public class PaymentStep implements SagaStep {

    /**
     * 执行扣款：模拟从用户账户扣款并立即提交（支付库已落库）
     * @return 恒为 true（模拟扣款成功）
     */
    @Override
    public boolean execute() {
        System.out.println("  [扣款] 账户扣款 6999 元并提交（支付库已落库）");
        return true;
    }

    /**
     * 补偿扣款：模拟把扣走的钱原路退回账户（撤销扣款）
     */
    @Override
    public void compensate() {
        System.out.println("  [补偿-扣款] 退款 6999 元回账户，支付库已恢复（撤销扣款）");
    }
}
