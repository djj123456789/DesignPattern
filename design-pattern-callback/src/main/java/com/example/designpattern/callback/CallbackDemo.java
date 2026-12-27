package com.example.designpattern.callback;

import java.util.concurrent.CountDownLatch;

/**
 * 【回调模式】演示：任务异步执行，完成后"反打"回调通知——含成功、失败与回调链三种用法。
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 Task（任务执行器，被调用方）与
 *         Callback（回调接口，main 中匿名内部类现场实现）等模式角色组装起来跑一遍。
 * <p>
 * 演示场景：三个任务依次提交——下载报表（成功回调）、发送短信（失败回调）、
 *          "生成清单完成后在回调里再启动发送邮件"的回调链（在 onSuccess 中再提交新任务）。
 *          提交后主线程立刻继续干自己的活，不被慢任务阻塞；任务完成后回调自动触发。
 * 类结构：本类为演示入口，依赖任务执行器 Task 与回调接口 Callback；
 *         回调实现用 JDK 8 匿名内部类内联编写（也可用 Lambda 表达式进一步简写），
 *         配合 CountDownLatch（JDK 8 并发工具：计数器减到 0 时唤醒等待它的线程）
 *         保证"主线程等所有回调都触发完再退出"，否则程序可能在任务完成前就结束了。
 * 设计思路：把验证要点拆成"成功回调→失败回调→回调链→主线程异步不阻塞"四个场景逐步演示，
 *         每一步打印一行输出并配行注释，让学习者对照输出理解"任务完成后反打回调通知，提交方不被慢任务拖住"。
 * 适用场景：学习回调模式时直接运行本类 main 方法，对照输出与注释理解异步执行，
 *         以及成功回调/失败回调/回调链三种用法。
 * 运行方式：java com.example.designpattern.callback.CallbackDemo
 * <p>
 * 【通俗理解】本类就是顾客的一天：给饭店留了电话就出门逛街（主线程不等待），
 * 路上接到"饭好了"的电话（成功回调）、接到"做砸了"的道歉电话（失败回调）；
 * 还有"饭好之后让饭店顺手再热个汤"的连环安排（回调链：一次回调里安排下一件事）。
 */
public class CallbackDemo {

    /**
     * 程序入口：演示回调的异步通知、失败通知与回调链
     * @param args 命令行参数（未使用）
     * @throws Exception 等待演示线程结束期间被中断时抛出
     */
    public static void main(String[] args) throws Exception {
        System.out.println("========== 回调模式（Callback）演示 ==========");

        // 门闩计数器（JDK 8 并发工具）：countDown() 减一，await() 原地等待减到 0 再继续；
        // 这里用于"主线程等 3 次回调都触发完再退出"，否则程序可能在任务完成前就结束了
        final CountDownLatch latch = new CountDownLatch(3);

        // 1. 成功回调：提交"下载报表"任务（模拟耗时 1000 毫秒）
        System.out.println("\n--- 场景一：任务成功，回调 onSuccess ---");
        Task downloadTask = new Task("下载报表", 1000);
        // 回调用匿名内部类实现（JDK 8 也支持更简短的 Lambda 写法，原理相同）：
        // 把"任务完成后要做的两件事（成功怎么办/失败怎么办）"整个交给执行方
        downloadTask.execute(new Callback<TaskResult>() {
            /**
             * 成功回调：任务顺利完成时由 Task 反调——打印结果并把门闩计数减一放行主线程。
             * @param result 任务成功返回的结果（任务名与耗时信息）
             */
            @Override
            public void onSuccess(TaskResult result) {
                System.out.println("  [回调·成功] 收到通知：" + result);
                latch.countDown();
            }

            /**
             * 失败回调：任务执行中抛异常时由 Task 反调——打印异常信息并放行主线程。
             * @param e 任务执行过程中抛出的异常
             */
            @Override
            public void onFailure(Exception e) {
                System.out.println("  [回调·失败] " + e.getMessage());
                latch.countDown();
            }
        });

        // 2. 失败回调：提交"发送短信"任务，构造时标记 willFail=true 模拟执行中抛异常
        System.out.println("\n--- 场景二：任务失败，回调 onFailure ---");
        Task smsTask = new Task("发送短信", 500, true);
        smsTask.execute(new Callback<TaskResult>() {
            /**
             * 成功回调：短信任务顺利完成时由 Task 反调——打印结果并把门闩计数减一放行主线程。
             * @param result 任务成功返回的结果（任务名与耗时信息）
             */
            @Override
            public void onSuccess(TaskResult result) {
                System.out.println("  [回调·成功] 收到通知：" + result);
                latch.countDown();
            }

            /**
             * 失败回调：短信任务执行中抛异常时由 Task 反调——打印异常信息并放行主线程。
             * @param e 任务执行过程中抛出的异常
             */
            @Override
            public void onFailure(Exception e) {
                System.out.println("  [回调·失败] 收到通知：" + e.getMessage());
                latch.countDown();
            }
        });

        // 3. 回调链：生成清单任务成功后，在 onSuccess 里再提交"发送邮件"任务——
        //    演示"回调中安排下一件事"，让任务像接力赛一样一环扣一环
        System.out.println("\n--- 场景三：回调链（一次回调中安排下一件事） ---");
        Task chainTask = new Task("生成清单", 600);
        chainTask.execute(new Callback<TaskResult>() {
            /**
             * 成功回调：生成清单任务完成后反调——打印结果，并在回调里再提交"发送邮件"任务形成回调链。
             * @param result 生成清单任务返回的结果（任务名与耗时信息）
             */
            @Override
            public void onSuccess(TaskResult result) {
                System.out.println("  [回调·成功] 收到通知：" + result);
                System.out.println("  [回调链] 在 onSuccess 里继续提交下一个任务：发送邮件");
                // 在回调内部再调用另一个任务的 execute：形成"任务 A 完成 → 自动启动任务 B"的链
                new Task("发送邮件", 300).execute(new Callback<TaskResult>() {
                    /**
                     * 成功回调：回调链上的第二环——邮件任务完成时反调，打印结果并放行主线程。
                     * @param result2 发送邮件任务返回的结果（任务名与耗时信息）
                     */
                    @Override
                    public void onSuccess(TaskResult result2) {
                        System.out.println("  [回调·成功] 收到通知：" + result2);
                        latch.countDown();
                    }

                    /**
                     * 失败回调：回调链上的第二环失败时反调——打印异常信息并放行主线程。
                     * @param e 发送邮件任务执行过程中抛出的异常
                     */
                    @Override
                    public void onFailure(Exception e) {
                        System.out.println("  [回调·失败] " + e.getMessage());
                        latch.countDown();
                    }
                });
            }

            /**
             * 失败回调：生成清单任务执行中抛异常时由 Task 反调——打印异常信息并放行主线程。
             * @param e 生成清单任务执行过程中抛出的异常
             */
            @Override
            public void onFailure(Exception e) {
                System.out.println("  [回调·失败] " + e.getMessage());
                latch.countDown();
            }
        });

        // 4. 提交完所有任务后，主线程立刻继续干自己的活——演示"异步"：
        //    execute 不会阻塞调用方，任务在后台线程里自己跑
        System.out.println("\n>>> 三个任务已全部提交，主线程立刻继续干自己的活（没有被任何任务拖住）...");
        for (int i = 1; i <= 3; i++) {
            System.out.println("  [主线程] 处理别的业务 " + i);
            Thread.sleep(200);
        }

        // 5. 等待 3 次回调全部触发完毕再退出，保证回调的输出完整打印
        latch.await();
        System.out.println("\n所有回调均已触发，演示结束。");
        System.out.println("==================================================");
    }
}
