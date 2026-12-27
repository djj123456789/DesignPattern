package com.example.designpattern.timeout;

import java.util.concurrent.Callable;
import java.util.concurrent.TimeoutException;

/**
 * 【超时模式】（Timeout，架构类）——演示客户端：快任务正常返回、慢任务超时取消，并对比“不设超时”的后果
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 SlowService（慢服务）、TimeoutExecutor（超时执行器）等模式角色组装起来跑一遍
 * 类结构：TimeoutDemo 扮演调用方：创建 1 个 SlowService 与 1 个 TimeoutExecutor，
 *         依次演示快任务、慢任务超时、无超时直连（变体对比）、阈值放宽四种情况。
 * 设计思路：演示按“对比才有说服力”组织——（1）快任务（200ms）在 1000ms 阈值内正常返回（超时不误伤正常任务）；
 *         （2）慢任务（3000ms）撞上 1000ms 阈值被取消并抛 TimeoutException（超时止损）；
 *         （3）变体对比：不设超时直接调用同一个慢任务，调用线程干等 3000ms——超时保护的代价一目了然；
 *         （4）同一个慢任务把阈值放宽到 5000ms 又能正常返回（阈值要按服务能力 SLA 设置）。
 * 适用场景：教学演示，直观感受“设超时”与“不设超时”的差异。
 * 运行方式：java com.example.designpattern.timeout.TimeoutDemo
 * 通俗理解：餐厅催菜现场——3 分钟的菜顺利上桌（快任务）；10 分钟的菜超过忍耐上限直接催单走人（超时取消）；
 *         再来一次“没设上限死等 10 分钟”（不设超时）的反面对比；最后把忍耐上限放宽到 15 分钟，菜又“正常”上桌了（阈值影响）。
 */
public class TimeoutDemo {

    /**
     * 程序入口：演示带超时的任务执行（快/慢）与不设超时的对比
     * @param args 命令行参数（本演示不使用）
     * @throws Exception 超时异常与任务异常统一抛出（演示预期行为）
     */
    public static void main(String[] args) throws Exception {
        System.out.println("========== 超时模式（Timeout）演示 ==========");
        System.out.println("核心思想：任何跨服务调用都要设超时（最多等多久），超时立即取消，防止线程无限等待堆积成雪崩\n");

        SlowService slowService = new SlowService();
        TimeoutExecutor timeoutExecutor = new TimeoutExecutor();

        // ---- 场景一：快任务在阈值内完成，正常返回 ----
        // 演示特征：任务 200ms 就完成，远小于 1000ms 阈值——超时机制“不误伤”正常任务，结果照常返回
        System.out.println("【场景一】快任务（200ms）+ 超时阈值 1000ms → 正常返回...");
        Callable<String> fastTask = new Callable<String>() {
            /**
             * 场景一任务：快任务——200ms 内返回结果，供超时执行器在阈值内正常取回。
             * @return 服务处理返回的结果字符串
             */
            @Override
            public String call() throws Exception {
                return slowService.handle("快任务：查询用户积分", 200); // 200ms 就完成：远快于阈值
            }
        };
        long fastStart = System.currentTimeMillis();
        System.out.println("  结果：" + timeoutExecutor.execute(fastTask, 1000)
                + "（调用方实际等待 " + (System.currentTimeMillis() - fastStart) + " ms，未触发超时）");

        // ---- 场景二：慢任务超过阈值，超时取消并抛异常 ----
        // 演示特征：任务要 3000ms，阈值只给 1000ms——调用方等待 1000ms 后果断放弃：
        //          取消任务（中断任务线程）+ 抛 TimeoutException（超时异常），绝不死等（快速失败：尽早失败止损）
        System.out.println("\n【场景二】慢任务（3000ms）+ 超时阈值 1000ms → 超时取消...");
        Callable<String> slowTask = new Callable<String>() {
            /**
             * 场景二任务：慢任务——需要 3000ms 才返回，超过 1000ms 阈值，用于演示超时取消。
             * @return 服务处理返回的结果字符串（本场景等不到返回就被超时取消）
             */
            @Override
            public String call() throws Exception {
                return slowService.handle("慢任务：第三方支付回调", 3000); // 3000ms 才完成：远超阈值
            }
        };
        long slowStart = System.currentTimeMillis();
        try {
            timeoutExecutor.execute(slowTask, 1000);
        } catch (TimeoutException e) {
            // 捕获超时异常：调用方只等了约 1000ms 就止损（实际等待时间远小于任务自身耗时 3000ms）
            System.out.println("  调用方捕获 TimeoutException（超时异常）：等待 " + (System.currentTimeMillis() - slowStart)
                    + " ms 即止损——任务线程已被中断取消，不会继续白占资源");
        }

        // ---- 场景三：变体对比——不设超时，直接调用同一个慢任务 ----
        // 演示特征：没有超时保护时，调用线程被同一个 3000ms 慢任务硬生生占住整整 3000ms——
        //          一个慢服务就能拖住一条线程，大量请求堆积时线程耗尽、整个系统雪崩（连锁崩溃）
        System.out.println("\n【场景三】变体对比：不设超时，直接调用同一个慢任务（3000ms）...");
        long directStart = System.currentTimeMillis();
        String directResult = slowService.handle("慢任务：第三方支付回调", 3000);
        System.out.println("  结果：" + directResult);
        System.out.println("  调用线程被占住 " + (System.currentTimeMillis() - directStart)
                + " ms，期间什么都干不了——对比场景二：设了超时只需等 1000ms 就止损");

        // ---- 场景四：阈值按服务能力放宽，慢任务又能正常完成 ----
        // 演示特征：同一个 3000ms 任务，阈值放宽到 5000ms 后不再超时——超时阈值要按服务实际能力
        //          （SLA：服务等级协议，承诺的响应时间上限）设置：太短误杀正常任务（场景二），太长起不到保护作用（场景三）
        System.out.println("\n【场景四】同一个慢任务（3000ms）+ 阈值放宽到 5000ms → 正常返回...");
        Callable<String> slowTask2 = new Callable<String>() {
            /**
             * 场景四任务：同一个慢任务——阈值放宽到 5000ms 后不再超时，正常返回结果。
             * @return 服务处理返回的结果字符串
             */
            @Override
            public String call() throws Exception {
                return slowService.handle("慢任务：第三方支付回调", 3000);
            }
        };
        System.out.println("  结果：" + timeoutExecutor.execute(slowTask2, 5000));

        timeoutExecutor.shutdown(); // 演示结束：释放线程池（生产应用中线程池由框架统一管理）

        System.out.println("\n==================================================");
        System.out.println("总结：任何跨服务调用都要设超时——超时即取消+抛异常（快速失败），防止线程无限等待堆积成雪崩；阈值按服务能力（SLA）设置");
    }
}
