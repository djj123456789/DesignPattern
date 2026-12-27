package com.example.designpattern.saga;

/**
 * 【SAGA 模式】（Saga，架构类）——局部事务步骤：扣库存，可注入“模拟失败”演示失败补偿
 * 意图：把长事务拆成可独立提交的局部事务，失败靠逆序补偿保证最终一致；本步骤负责“扣库存”这一段，
 *      并充当演示中的“失败点”。
 * 角色：局部事务步骤（SagaStep）的具体实现——库存步骤。
 * 类结构：实现 SagaStep；构造器接收 boolean fail 开关——fail=true 时 execute() 模拟“库存不足，扣减失败”
 *         返回 false，触发 SagaOrchestrator 的逆序补偿；compensate() 模拟“回补库存”；
 *         由 SagaOrchestrator 编排调用，是链条的第三步（最后一步）。
 * 设计思路：库存不足是电商链路里最常见的失败点，把它设计成“可注入失败”（测试时人为制造失败的能力，
 *         也称故障注入）能直观演示 SAGA 的核心价值：前两步已提交的数据，靠补偿自动改回去，而不是烂在半路。
 * 适用场景：微服务订单支付链路中的库存域；教学演示中人为制造失败以观察补偿流程。
 * 通俗理解：接力搬箱子的第三棒——库存小哥搬的时候脚一滑摔了（execute 返回 false），
 *         前两棒的小哥们翻开本子，逆序把箱子搬回原位（补偿）。
 */
public class InventoryStep implements SagaStep {

    /** 失败开关：true 表示本步骤模拟“扣库存失败”，用于演示补偿流程 */
    private final boolean fail;

    /**
     * 创建库存步骤
     * @param fail 是否模拟失败：true 时 execute() 返回 false（模拟库存不足）
     */
    public InventoryStep(boolean fail) {
        this.fail = fail;
    }

    /**
     * 执行扣库存：模拟库存扣减（可注入失败）
     * @return fail 为 false 时返回 true（扣减成功）；fail 为 true 时返回 false（模拟库存不足，扣减失败）
     */
    @Override
    public boolean execute() {
        if (fail) {
            System.out.println("  [扣库存] 失败！库存不足，扣减未提交（本步失败，将触发前面步骤的逆序补偿）");
            return false;
        }
        System.out.println("  [扣库存] 扣减 1 件商品并提交（库存库已落库）");
        return true;
    }

    /**
     * 补偿扣库存：模拟回补库存（只有本步 execute() 成功后被补偿时才调用；本步失败时不调用，因为没扣成）
     */
    @Override
    public void compensate() {
        System.out.println("  [补偿-扣库存] 回补 1 件商品，库存库已恢复（撤销扣减）");
    }
}
