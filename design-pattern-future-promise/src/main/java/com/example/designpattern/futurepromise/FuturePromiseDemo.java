package com.example.designpattern.futurepromise;

import java.util.concurrent.FutureTask;

/**
 * 【承诺模式】(Future Promise，并发模式)——演示客户端
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 AsyncExecutor（异步执行器——提交即开线程并返回凭证）、Promise（凭证——结果的占位，get 时同步等待）、SlowTaskFactory（任务工厂——提供成功/失败任务）等模式角色组装起来跑一遍
 * 类结构：FuturePromiseDemo 扮演编排者：创建 1 个 AsyncExecutor，依次提交"成功任务"与"失败任务"，
 *      拿凭证做别的事、再取结果；最后用 JDK 的 FutureTask 变体重演一遍。
 * 设计思路：演示五步走——(1) 提交任务秒拿凭证（证明不阻塞）；
 *      (2) 持凭证先干别的事（证明"提交与取结果解耦"）；
 *      (3) get() 取早已就绪的结果（证明"需要时才同步等待"）；
 *      (4) 失败任务 get() 抛异常（证明异常也走凭证）；
 *      (5) 变体对比：JDK FutureTask 实现同一玩法（证明思想通用）。
 * 适用场景：教学演示，直观感受"同步等待"与"异步提货"的差别。
 * 运行方式：java com.example.designpattern.futurepromise.FuturePromiseDemo
 * 通俗理解：点外卖全流程实况——下单（提交任务）→ 拿小票（Promise 凭证）→ 去开会（干别的）
 *      → 回取餐口凭票取餐（get() 取结果）→ 一单菜做砸了去讨说法（get() 抛异常）。
 */
public class FuturePromiseDemo {

    /**
     * 程序入口：演示"提交即返回凭证 → 先干别的 → 需要时凭凭证取结果/异常"的完整链路
     *
     * @param args 命令行参数（本演示不使用）
     * @throws Exception 演示中取失败任务结果时会抛出其原始异常（属预期行为）
     */
    public static void main(String[] args) throws Exception {
        System.out.println("========== 承诺模式（Future Promise）演示 ==========");
        System.out.println("玩法：提交任务 → 立即拿到取餐凭证（Promise）→ 先干别的 → 需要时凭凭证取结果\n");

        AsyncExecutor executor = new AsyncExecutor();

        // ---- 第一步：提交任务，秒拿凭证 ----
        // 演示特征：execute 开完线程立刻返回 Promise，主线程不被任务卡住——"提交"与"执行"解耦
        System.out.println("【第一步】提交「查询用户信息」任务（任务要跑 800ms）...");
        long submitStart = System.currentTimeMillis();
        Promise<User> promise = executor.execute(SlowTaskFactory.queryUserTask("张三"));
        long submitCost = System.currentTimeMillis() - submitStart;
        System.out.println("提交耗时 " + submitCost + " ms，立即拿到取餐凭证（不傻等任务跑完）");

        // ---- 第二步：持凭证先干别的事 ----
        // 演示特征：凭证在手，时间自由——主线程趁任务在跑，从容处理自己的事（打印 + 模拟忙碌 1 秒）
        System.out.println("\n【第二步】主线程先去做别的事：写周报、回邮件、倒杯咖啡...");
        Thread.sleep(1000); // 假装忙碌 1 秒（任务 800ms 就完成，此刻凭证早已就绪）
        System.out.println("别的事干完了。任务完成没？" + (promise.isDone() ? "已完成（isDone()==true，不阻塞的探询）" : "还没完成"));

        // ---- 第三步：get() 取结果 ----
        // 演示特征：任务早已完成，get() 一调就返回（约 0ms）——"需要结果时才等待"，此处根本不用等
        long getStart = System.currentTimeMillis();
        User user = promise.get();
        long getCost = System.currentTimeMillis() - getStart;
        System.out.println("\n【第三步】凭凭证取餐：get() 耗时 " + getCost + " ms，取到用户：" + user);
        System.out.println("（若第二步不做别的事直接 get()，则 get() 会阻塞约 800ms 直到任务完成——同步等待的体验）");

        // ---- 第四步：失败任务的异常处理 ----
        // 演示特征：这次不做别的事、提交完立刻 get()，亲眼看到 get() 阻塞约 300ms；
        //          任务抛出的异常经凭证"转交"回调用方，由调用方自己捕获处理
        System.out.println("\n【第四步】提交「失败任务」（查询途中数据库连接超时）...");
        Promise<User> failedPromise = executor.execute(SlowTaskFactory.failingTask());
        long failGetStart = System.currentTimeMillis();
        try {
            failedPromise.get(); // 阻塞约 300ms：任务没完成，只能死等；完成后把异常抛回来
        } catch (Exception e) {
            long failGetCost = System.currentTimeMillis() - failGetStart;
            System.out.println("get() 阻塞了约 " + failGetCost + " ms 后抛出异常：" + e.getMessage());
            System.out.println("调用方捕获并兜底处理：打印错误日志、提示用户稍后再试...（异常没有漏在执行线程里）");
        }

        // ---- 第五步：变体对比——JDK 现成的 FutureTask 实现同一玩法 ----
        // 演示特征：同样的"开线程 + 立即返回凭证 + get() 取结果"，换成 JDK 内置 FutureTask；
        //          对比两版 get() 的差异：手写 Promise 抛原始异常，FutureTask 抛 ExecutionException 包装异常
        System.out.println("\n【第五步】变体对比：JDK 内置的 FutureTask 重演「提交任务 → 先干别的 → 取结果」");
        FutureTask<User> jdkTicket = executor.executeWithJdkFutureTask(SlowTaskFactory.queryUserTask("李四"));
        System.out.println("同样秒拿 JDK 版凭证，先干 1 秒别的...");
        Thread.sleep(1000);
        try {
            User jdkUser = jdkTicket.get(); // 任务已就绪，立即返回
            System.out.println("JDK 版凭证取到用户：" + jdkUser + "——思想与本模块手写 Promise 完全一致");
        } catch (Exception e) {
            System.out.println("JDK 版异常：" + e);
        }

        System.out.println("\n==================================================");
        System.out.println("总结：同步等待=站着傻等上菜；承诺模式=拿号先办事，需要时凭号取餐（JDK FutureTask/CompletableFuture 是现成实现）");
    }
}
