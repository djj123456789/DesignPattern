package com.example.designpattern.balking;

/**
 * 【阻止模式】(Balking，并发模式)——演示客户端
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 Data（数据对象——内容 + 变更标志）、DataFile（保存者——save 里做"改过才存"的阻止判断）、SaverThread（自动保存线程）等模式角色组装起来跑一遍
 * 类结构：BalkingDemo 扮演编排者：第一幕用单线程串行走完 保存→修改→再保存 的完整链路，
 *         第二幕启动 SaverThread 自动保存线程，与主线程的修改操作并发交错，观察"阻止"如何发生。
 * 设计思路：分两幕演示——第一幕（单线程）把阻止判断暴露得最清楚：同一份数据连续保存两次，
 *         第二次必然被阻止；第二幕（多线程）还原真实自动保存场景：保存线程按点巡逻，
 *         数据没变就白跑一趟（balk），变了才真正写盘。
 * 适用场景：教学演示，直观对比"有变更的保存"与"无变更的阻止"两种分支。
 * 运行方式：java com.example.designpattern.balking.BalkingDemo
 * 通俗理解：像看一台带"变更检测"的自动保存演示机——先手动试三次：没改就存（被挡回）、
 *         改了再存（真存了）、再存一次（又被挡回）；然后打开自动保存开关，
 *         看它每隔一会儿来检查一次，没动静就走、有动静才动手。
 */
public class BalkingDemo {

    /**
     * 程序入口：先单线程演示保存/修改/再保存的阻止行为，再启动自动保存线程并发演示
     *
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 阻止模式（Balking）演示 ==========");

        // ---- 第一幕：单线程串行演示，把"阻止"看个明白 ----
        System.out.println("\n【第一幕】单线程演示：保存 → 修改 → 再保存");
        Data data = new Data("《设计模式学习笔记》第 1 版");
        DataFile dataFile = new DataFile(data);

        // 1. 第一次保存：数据刚创建、从未修改（changed=false）
        //    演示特征：条件不满足 → 立即返回（balk），不执行保存——这就是"阻止"的本来面目
        System.out.println("1. 创建数据后立即保存（内容从未修改）：");
        dataFile.save();

        // 2. 修改数据：changed 被置为 true
        //    演示特征：change() 打上"脏标记"，为下一步保存创造条件
        System.out.println("\n2. 修改数据内容（置变更标志）：");
        data.change("《设计模式学习笔记》第 2 版（新增阻止模式章节）");

        // 3. 第二次保存：有变更 → 真正执行保存
        //    演示特征：条件满足 → 执行保存并在完成后复位标志
        System.out.println("3. 修改后再保存：");
        dataFile.save();

        // 4. 第三次保存：刚保存完、内容没再变 → 再次被阻止
        //    演示特征：保存完成后标志已复位，重复保存同一内容纯属浪费，被直接挡回
        System.out.println("\n4. 保存完成后立刻再保存一次（内容没再变）：");
        dataFile.save();

        // ---- 第二幕：自动保存线程 + 主线程修改并发交错 ----
        System.out.println("\n【第二幕】自动保存线程演示：每 400ms 发起一次保存，共 6 次");
        Data autoData = new Data("自动保存场景：初始内容");
        DataFile autoFile = new DataFile(autoData);
        // 启动自动保存线程：它像定时器一样每 400ms 发起一次保存请求，共 6 次
        // 演示特征：保存请求由独立线程"按点发起"，与主线程的修改动作并发交错
        Thread saver = new Thread(new SaverThread(autoFile, 6, 400), "SaverThread");
        saver.start();

        // 主线程错峰修改两次：让"有变更的保存"和"被阻止的保存"交替出现
        // 演示特征：修改发生在两次自动保存之间 → 下一次保存发现变更、真正保存；
        //          之后主线程不动了 → 后续几次保存请求全部被阻止
        Thread.sleep(900);   // 让自动保存线程先发 2~3 次请求（都无变更，应全部被阻止）
        autoData.change("自动保存场景：第 1 次修改（约 0.9 秒处）");
        System.out.println(">>> 主线程第 1 次修改数据（约 0.9 秒处）\n");
        Thread.sleep(1300);  // 让自动保存线程再发约 2 次请求（其中 1 次应真正保存）
        autoData.change("自动保存场景：第 2 次修改（约 2.2 秒处）");
        System.out.println(">>> 主线程第 2 次修改数据（约 2.2 秒处）\n");

        saver.join(); // 等自动保存线程把 6 次请求发完
        System.out.println("\n==================================================");
    }
}
