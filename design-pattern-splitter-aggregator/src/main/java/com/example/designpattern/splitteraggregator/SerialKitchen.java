package com.example.designpattern.splitteraggregator;

/**
 * 【拆分聚合模式】(Splitter-Aggregator，EIP 企业集成模式)——变体对比：串行厨房（反例），不拆分整单顺序加工
 * 职责：演示"不拆分"时整笔订单被一个处理器从头到尾顺序加工——菜一道一道做，
 *      总耗时 = 每道菜耗时之和，档口再多也帮不上忙。
 * 角色：反例写法——不是模式角色，是拿来与"拆分+并行+聚合"方案对比的"反面教材"。
 * 类结构：持有 ItemProcessor 引用，cookOrder() 里对订单每条明细顺序调用 process()。
 * 设计思路：故意让大订单阻塞在单一线程里顺序执行，用来反衬拆分聚合的两大收益：
 *         并行加工提高吞吐（同一时间多个档口开火）、聚合收口保证结果完整归拢。
 * 适用场景：只用于对比演示，说明为什么大批量任务要拆开并行做。
 * 通俗理解：只有一个灶台的食堂——一桌菜必须一道一道炒，客人干等；
 *         而拆分聚合方案是"一条订单撕成多张单，多个档口同时开火"。
 */
public class SerialKitchen {

    /** 唯一的灶台师傅：整单顺序加工都靠他一个人 */
    private final ItemProcessor processor;

    /**
     * 构造串行厨房
     *
     * @param processor 菜品处理器（与并行方案共用同一个处理器，保证对比公平）
     */
    public SerialKitchen(ItemProcessor processor) {
        this.processor = processor;
    }

    /**
     * 串行加工整笔订单：逐条顺序做菜（反例演示）
     * 职责：不拆分的做法——一个大循环从头做到尾，并统计总耗时供对比。
     *
     * @param order 待加工的大订单
     * @return 串行加工总耗时（毫秒）
     * @throws InterruptedException 模拟做菜的 sleep 被中断
     */
    public long cookOrder(OrderMessage order) throws InterruptedException {
        long start = System.currentTimeMillis();
        for (int i = 0; i < order.getItems().size(); i++) {
            processor.process(new ItemMessage(order.getOrderNo(), i, order.getItems().get(i)));
        }
        return System.currentTimeMillis() - start;
    }
}
