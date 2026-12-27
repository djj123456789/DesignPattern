package com.example.designpattern.saga;

/**
 * 【SAGA 模式】（Saga，架构类）——局部事务步骤：下单，创建订单并落库（模拟）
 * 意图：把长事务拆成可独立提交的局部事务，失败靠逆序补偿保证最终一致；本步骤负责“创建订单”这一段。
 * 角色：局部事务步骤（SagaStep）的具体实现——订单步骤。
 * 类结构：实现 SagaStep；execute() 模拟“创建订单已落库”并返回 true，compensate() 模拟“取消订单”；
 *         由 SagaOrchestrator 编排调用，是整个 SAGA 链条的第一步。
 * 设计思路：下单成功后订单数据立刻提交到订单库（局部事务独立提交），不等后续步骤——
 *         这正是 SAGA 与“全局大事务”的区别：每一步单独提交，失败靠补偿兜底而不是靠回滚（回滚：未提交前的撤销；
 *         补偿：已提交后的反向操作）。
 * 适用场景：微服务订单支付链路中的订单域；下单成功与否决定整个链路是否继续。
 * 通俗理解：接力搬箱子的第一棒——订单小哥把箱子搬起来（创建订单）后，在本子上记下
 *         “若后面出事，我把订单取消掉”（取消订单就是本步骤的补偿）。
 */
public class OrderStep implements SagaStep {

    /**
     * 执行下单：模拟创建订单并立即提交（局部事务提交，不等待后续步骤）
     * @return 恒为 true（模拟下单成功）
     */
    @Override
    public boolean execute() {
        System.out.println("  [下单] 创建订单 NO.20260823001 并提交（订单库已落库）");
        return true;
    }

    /**
     * 补偿下单：模拟取消已创建的订单，把订单库数据改回去（撤销下单）
     */
    @Override
    public void compensate() {
        System.out.println("  [补偿-下单] 取消订单 NO.20260823001，订单库已恢复（撤销下单）");
    }
}
