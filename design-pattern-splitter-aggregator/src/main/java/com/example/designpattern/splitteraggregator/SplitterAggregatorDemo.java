package com.example.designpattern.splitteraggregator;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * 【拆分聚合模式】(Splitter-Aggregator，EIP 企业集成模式)——演示客户端：大锅菜配餐全流程
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 OrderMessage（大订单消息）、Splitter（拆分器）、ItemProcessor（处理器）、Aggregator（聚合器）、SerialKitchen（串行厨房反例）等模式角色组装起来跑一遍
 * 类结构：SplitterAggregatorDemo 扮演编排者：创建一笔 3 道菜的大订单，用拆分器撕成 3 张小单，
 *         线程池 3 个档口并行加工并实时交回聚合器，聚合器按订单号归拢、到齐自动出餐；
 *         最后用串行厨房（SerialKitchen）做变体对比。
 * 设计思路：演示按"拆分 → 并行加工+聚合 → 计时 → 优雅停机 → 串行对比"组织，
 *         让"大任务拆小并行处理再汇总，提高吞吐"的收益肉眼可见；
 *         线程池 shutdown + awaitTermination 保证演示确定、干净退出。
 * 适用场景：教学演示，直观感受拆分聚合"拆开并行做、按号拼回来"的价值。
 * 运行方式：java com.example.designpattern.splitteraggregator.SplitterAggregatorDemo
 * 通俗理解：看大锅菜配餐的完整流水——大订单撕单（拆分）、多档口同时炒菜（并行）、
 *         出菜口按桌号拼齐上桌（聚合）；再对比只有一个灶台的食堂（串行反例）。
 */
public class SplitterAggregatorDemo {

    /**
     * 程序入口：大订单拆 3 条 → 3 档口并行处理 → 聚合器按订单号汇总，最后与串行做法对比耗时
     *
     * @param args 命令行参数（本演示不使用）
     * @throws Exception 等待线程池/任务结果时被中断
     */
    public static void main(String[] args) throws Exception {
        System.out.println("========== 拆分聚合模式（Splitter-Aggregator）演示 ==========");
        System.out.println("场景：大锅菜配餐——大订单拆成菜品单(拆分), 各档口并行做菜(处理), 按订单号拼回(聚合)\n");

        // 1. 一笔大订单：订单号 8801，点了 3 道菜
        //    演示特征：大消息携带多条明细——"拆"的原材料
        List<String> items = new ArrayList<String>();
        items.add("红烧肉");
        items.add("清蒸鲈鱼");
        items.add("干煸豆角");
        final OrderMessage order = new OrderMessage("8801", items);
        System.out.println("【第一幕】大订单进店：订单" + order.getOrderNo() + " 共 " + items.size() + " 道菜\n");

        // 2. 拆分：大订单撕成 3 张菜品单（每条带订单号+序号）
        //    演示特征：拆分器只负责拆，订单号与序号是日后"拼回"的凭证
        System.out.println("【第二幕】拆分器撕单...");
        Splitter splitter = new Splitter();
        final List<ItemMessage> itemMessages = splitter.split(order);

        // 3. 并行加工：线程池 3 个档口同时做菜；档口做完直接交回聚合器（交回顺序不定）
        //    演示特征：拆开后的小消息互不依赖、可并行处理——吞吐提升的来源；聚合器是并发交回的"收口"
        System.out.println("\n【第三幕】3 个档口并行做菜并实时交回聚合器（每道菜模拟耗时 150ms）...");
        final ItemProcessor processor = new ItemProcessor();
        final Aggregator aggregator = new Aggregator();
        ExecutorService kitchen = Executors.newFixedThreadPool(3);
        long start = System.currentTimeMillis();
        List<Future<Void>> futures = new ArrayList<Future<Void>>();
        for (final ItemMessage item : itemMessages) {
            // 每个档口线程：做菜 → 立即把结果交到出菜口（聚合器）——交回顺序可能乱，聚合器靠订单号+序号归位
            futures.add(kitchen.submit(new Callable<Void>() {
                /**
                 * 档口任务：加工一道菜，完成后立即把结果交到聚合器按订单号归位。
                 * @return 无返回值（Void），加工结果通过聚合器收集
                 */
                @Override
                public Void call() throws Exception {
                    String result = processor.process(item);
                    aggregator.collect(order.getOrderNo(), item.getIndex(), result, itemMessages.size());
                    return null;
                }
            }));
        }

        // 4. 主线程只等 3 个档口全部交回——"到齐出餐"的汇总由聚合器在最后一道菜到齐时自动输出
        //    演示特征：并行结果乱序交回，聚合器按订单号+序号拼回，与交回顺序无关
        System.out.println("\n【第四幕】主线程等待 3 个档口全部交回（聚合器到齐自动出餐）...");
        for (Future<Void> future : futures) {
            future.get(); // 阻塞直到该档口交回结果（含聚合器归拢动作）
        }
        long parallelCost = System.currentTimeMillis() - start;
        System.out.println("[计时] 拆分+并行+聚合 总耗时 " + parallelCost + " ms（3 道菜并行, 接近 1 道菜耗时 150ms）");

        // 5. 优雅停机：不再接新单，等 3 个档口线程自然退出（干净退出）
        kitchen.shutdown();
        boolean finished = kitchen.awaitTermination(10, TimeUnit.SECONDS);
        System.out.println(finished ? "[线程池] 3 个档口线程已全部正常退出"
                : "[线程池] 警告: 线程未在 10 秒内结束");

        // 6. 变体对比：不拆分的串行厨房——同一笔订单一道一道做
        //    演示特征：不拆分就没有并行度，总耗时 = 各道菜耗时之和（约 3 × 150ms = 450ms）
        System.out.println("\n【第五幕】变体对比：不拆分, 串行厨房一道一道做...");
        SerialKitchen serialKitchen = new SerialKitchen(processor);
        long serialCost = serialKitchen.cookOrder(order);
        System.out.println("[计时] 串行加工 总耗时 " + serialCost + " ms（3 道菜顺序做, 每道 150ms 累加）");
        System.out.println("[对比] 并行约 " + parallelCost + " ms vs 串行约 " + serialCost
                + " ms——大任务拆小并行处理再汇总, 提高吞吐");

        System.out.println("\n==================================================");
        System.out.println("总结：拆(释放并行机会) + 做(各档口并行) + 拼(按订单号聚合)，大任务吞吐成倍提升");
    }
}
