package com.example.designpattern.splitteraggregator;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * 【拆分聚合模式】(Splitter-Aggregator，EIP 企业集成模式)——聚合器：按订单号把分散的处理结果拼回汇总
 * 职责：collect() 收集各小消息的处理结果，按订单号归拢；当某订单的全部菜品到齐时，
 *      自动输出该订单的汇总（相当于"出餐完成"信号）。
 * 角色：聚合器（Aggregator）——模式第三环：只负责"拼"，不负责拆和做。
 * 类结构：内部用 Map&lt;String, Map&lt;Integer, String&gt;&gt;（订单号 → 菜品序号 → 结果）暂存
 *         已到齐的结果；collect() 用 synchronized 保证多线程交结果时共享状态不被写坏。
 * 设计思路：聚合器需要知道"什么时候算齐"——由调用方在 collect() 时传入该订单的菜品总数
 *         （total），到齐后立即输出汇总并清理暂存，防止内存残留；
 *         多线程并行交结果，共享 Map 必须同步（synchronized 互斥锁），这是本模式的并发要点。
 * 适用场景：批量任务的收尾汇总。对照：MapReduce 的 reduce 阶段按 key 归并结果、
 *         Spring Integration 的 &lt;aggregator&gt; 组件（按关联键聚合、到齐后释放）。
 * 通俗理解：大锅菜配餐里的出菜口——各档口的菜都送到出菜口，服务员按桌号归拢；
 *         一桌的菜全齐了才端上桌（输出汇总），少一道都不叫"齐"。
 */
public class Aggregator {

    /** 订单号 → (菜品序号 → 处理结果)：聚合的暂存区，多线程访问必须加锁保护 */
    private final Map<String, Map<Integer, String>> results = new HashMap<String, Map<Integer, String>>();

    /**
     * 收集一条小消息的处理结果，全部到齐时输出该订单汇总
     * 职责：按订单号+序号归拢结果；synchronized 保证多线程同时交结果时不丢不串。
     *
     * @param orderNo 订单号（归拢依据）
     * @param index   菜品序号（辨认"到齐没有、缺哪条"）
     * @param result  该道菜的处理结果
     * @param total   该订单的菜品总数（到齐判定依据）
     */
    public synchronized void collect(String orderNo, int index, String result, int total) {
        Map<Integer, String> orderResults = results.get(orderNo);
        if (orderResults == null) {
            // TreeMap 按序号自动排序：出餐汇总时按"第1道、第2道..."顺序打印
            orderResults = new TreeMap<Integer, String>();
            results.put(orderNo, orderResults);
        }
        orderResults.put(index, result);
        System.out.println("    [聚合器] 收到 订单" + orderNo + " 第" + (index + 1) + "道结果, 已到齐 "
                + orderResults.size() + "/" + total);
        if (orderResults.size() == total) {
            // 全部到齐 → 输出整单汇总，并清理暂存防止内存残留
            System.out.println("    [聚合器] ★ 订单" + orderNo + " 全部菜品到齐, 出餐汇总:");
            for (Map.Entry<Integer, String> entry : orderResults.entrySet()) {
                System.out.println("            第" + (entry.getKey() + 1) + "道 " + entry.getValue());
            }
            results.remove(orderNo);
        }
    }
}
