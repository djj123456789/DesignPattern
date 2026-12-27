package com.example.designpattern.splitteraggregator;

/**
 * 【拆分聚合模式】(Splitter-Aggregator，EIP 企业集成模式)——菜品处理器：逐条加工小消息
 * 职责：process() 处理一条 ItemMessage（模拟档口做菜：耗时 150ms），返回加工结果字符串；
 *      多条小消息由不同线程并行调用本方法，各不干扰。
 * 角色：处理器（ItemProcessor）——模式第二环：只负责"做"，不关心拆和拼。
 * 类结构：被 SplitterAggregatorDemo 通过线程池并行调用；处理结果交给 Aggregator 归拢。
 * 设计思路：处理器保持无状态（不保存任何成员变量），同一条小消息给谁做结果都一样，
 *         因此可以放心地并行执行——这是"并行安全"最简单的实现方式；
 *         模拟 150ms 耗时是为了让"串行 vs 并行"的时间差在演示中肉眼可见。
 * 适用场景：批量任务中单条任务的处理逻辑。对照：Spring Integration 的 service-activator
 *         （服务激活器：收到消息后调用业务方法处理）、MapReduce 的 map 函数。
 * 通俗理解：大锅菜配餐里的档口师傅——拿到一张菜品单就炒一道菜，各档口同时开火互不干扰，
 *         做完把菜连同单子递到出菜口（交给聚合器）。
 */
public class ItemProcessor {

    /**
     * 加工一条小消息（模拟档口做菜 150ms）
     * 职责：小消息的处理逻辑——耗时模拟 + 打印加工过程，返回加工结果。
     *
     * @param item 待加工的小消息
     * @return 加工结果字符串（"商品名已完成"）
     * @throws InterruptedException 模拟耗时的 sleep 被中断
     */
    public String process(ItemMessage item) throws InterruptedException {
        System.out.println("    [档口] 开始加工 订单" + item.getOrderNo() + " 第" + (item.getIndex() + 1) + "道: " + item.getItem());
        Thread.sleep(150); // 模拟做菜耗时：串行 3 道要 450ms，并行 3 个档口约 150ms
        String result = item.getItem() + "已完成";
        System.out.println("    [档口] " + result + ", 交回聚合器");
        return result;
    }
}
