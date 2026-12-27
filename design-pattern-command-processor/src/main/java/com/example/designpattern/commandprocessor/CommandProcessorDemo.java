package com.example.designpattern.commandprocessor;

/**
 * 【命令处理器模式】(Command Processor,架构类)——演示客户端:提交瞬间返回、处理器按序异步执行、优雅停机
 * 角色:客户端(Client)——提交命令的"前台",组装队列与处理器,演示提交与执行解耦。
 * 类结构:创建两个 CommandQueue 与两个 CommandProcessor(单线程/双线程两种变体),
 *         依次演示:提交 4 个命令瞬间返回、处理器按序异步执行、毒丸优雅停机、
 *         双线程并发消费的顺序代价、与命令模式/Worker Thread 的对比。
 * 设计思路:演示主线是"命令的提交与执行解耦(提交方不被执行耗时拖累)"——
 *         4 条命令同步执行共需 1000ms,提交却瞬间完成;停机用毒丸哨兵保证"先干完活再关门";
 *         双线程变体展示"吞吐换顺序"的权衡(需要严格顺序时用单线程消费,对照 Kafka 分区内有序)。
 * 适用场景:教学演示,直观观察命令排队、异步消费、优雅停机三大特性。
 * 运行方式:java com.example.designpattern.commandprocessor.CommandProcessorDemo
 * 通俗理解:餐厅后厨打单机——服务员下的单(命令)先排队,厨师(处理器)按单顺序一道一道做,
 *         前台不用站在窗口等菜。
 */
public class CommandProcessorDemo {

    /**
     * 程序入口:分 5 步演示命令处理器的解耦、排队、停机与两种变体
     * @param args 命令行参数(本演示不使用)
     * @throws InterruptedException 演示中途主线程被意外打断时抛出(正常演示不会发生)
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 命令处理器模式（Command Processor）演示 ==========");
        System.out.println("场景:餐厅后厨打单机——服务员下单(命令)先排队,厨师(处理器)按单顺序做,前台不用等\n");

        // 1. 组装:命令队列 + 单线程命令处理器(先创建,不急着启动)
        //    演示特征:队列与处理器分工——队列只管缓冲,处理器只管消费
        System.out.println("[1. 创建命令队列与单线程处理器]");
        CommandQueue queue1 = new CommandQueue();
        CommandProcessor single = new CommandProcessor("单线程处理器", queue1, 1);

        // 2. 连续提交 4 个命令,每次提交瞬间返回
        //    演示特征:命令的提交与执行解耦——4 条命令执行共需 200+300+200+300=1000ms,
        //    提交却瞬间完成(下面打印排队数 1→2→3→4),提交方不被执行耗时拖累
        System.out.println("\n[2. 提交 4 个命令(瞬间返回,不等执行)]");
        long submitStart = System.currentTimeMillis();
        single.submit(new LogCommand(1, "订单创建日志"));
        single.submit(new EmailCommand(2, "订单确认邮件"));
        single.submit(new LogCommand(3, "支付成功日志"));
        single.submit(new EmailCommand(4, "发货通知邮件"));
        long submitCost = System.currentTimeMillis() - submitStart;
        System.out.println("  4 条命令提交总耗时 " + submitCost + " ms;若同步执行需 1000ms——提交方零等待,耗时全转嫁给后台线程");

        // 3. 启动处理器按序异步执行,随后优雅停机
        //    演示特征:处理器按入队顺序(先进先出)逐条异步执行;shutdown 是温和停机(白话:先干完活再关门)——
        //    毒丸排在队尾,4 条命令先执行完,处理器线程才收工退出(对比 interrupt 打断的粗暴停机)
        System.out.println("\n[3. 启动处理器:按序异步执行,随后优雅停机]");
        single.start();
        single.shutdown();
        System.out.println("  观察上面输出:命令严格按 1→2→3→4 的顺序执行——单线程消费的顺序保证");

        // 4. 变体对比:双线程处理器(2 个消费线程共享同一队列)
        //    演示特征:吞吐更高(4 条命令约 500ms 并发消化),但顺序不保证——谁抢到谁先做,
        //    输出出现交错;需要严格顺序的场景应使用单线程消费(对照 Kafka:单分区内有序,多分区并发消费)
        System.out.println("\n[4. 变体对比:双线程处理器并发消费(顺序不保证)]");
        CommandQueue queue2 = new CommandQueue();
        CommandProcessor parallel = new CommandProcessor("双线程处理器", queue2, 2);
        parallel.submit(new LogCommand(1, "订单创建日志"));
        parallel.submit(new EmailCommand(2, "订单确认邮件"));
        parallel.submit(new LogCommand(3, "支付成功日志"));
        parallel.submit(new EmailCommand(4, "发货通知邮件"));
        parallel.start();
        Thread.sleep(600); // 让两个工人先并发干一会儿,观察输出交错
        parallel.shutdown(); // 入队 2 颗毒丸:每个工人各吃一颗,各自收工
        System.out.println("  观察上面输出:两个工人线程并发执行、完成顺序与提交顺序不再一致——多线程消费的顺序代价");

        // 5. 总结与相邻模式对比
        //    演示特征:收束全篇——命令处理器 = 命令对象 + 队列 + 后台消费线程
        System.out.println("\n[5. 总结]");
        System.out.println("  命令处理器 = 命令对象 + 队列 + 后台消费线程:提交与执行解耦,耗时操作异步化;");
        System.out.println("  与命令模式对比:命令模式管'封装请求、支持撤销'(GoF 行为型),命令处理器管'排队异步';");
        System.out.println("  与 Worker Thread 对比:worker-thread 强调固定工作者复用线程,命令处理器强调命令对象排队;");
        System.out.println("  真实框架对照:游戏引擎命令队列(输入先入队按帧消费)、Kafka 消费者(消息按序消费)。");
        System.out.println("\n==================================================");
    }
}
