package com.example.designpattern.activeobject;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * 【主动对象模式】(Active Object，并发模式)——演示客户端
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 ActiveObjectProxy（代理——接收方法调用、内部转成消息交给调度线程）、Task（方法请求——自带 Future 式结果的占位）等模式角色组装起来跑一遍
 * 类结构：ActiveObjectDemo 扮演编排者：连续提交 4 个耗时不同的任务（模拟 4 次方法调用），
 *         每次提交都立即返回；随后主线程先"忙别的"（等 1 秒），再提交一个慢任务并立刻
 *         取它的结果，现场演示"结果未就绪时 getResult 会阻塞等待"；最后取回其余结果并关闭。
 * 设计思路：提交与执行的时间线刻意错开：提交任务总共不到 1 毫秒，
 *         而执行要几秒钟——时间戳证明"调用立即返回、执行在另一条线程异步完成"；
 *         取结果时故意先取一个刚提交的慢任务，用计时展示 Future 的等待行为。
 * 适用场景：教学演示，直观感受"方法调用变成消息排队"。
 * 运行方式：java com.example.designpattern.activeobject.ActiveObjectDemo
 * 通俗理解：像看餐厅点餐全过程——顾客一口气点 4 道菜，前台每接一单就递回一张小票，
 *         顾客点完 4 单只花了几秒钟；菜是后厨一道道做的，顾客可以先刷手机，
 *         等叫号了再去取菜；打烊时前台递上"收工单"，后厨做完手里最后一道菜下班。
 */
public class ActiveObjectDemo {

    /** 时间格式：HH:mm:ss.SSS，用时间戳证明"提交"与"执行"发生在不同时刻 */
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    /**
     * 程序入口：提交 4 个任务（立即返回）→ 主线程忙别的 → 提交慢任务并现场等待 →
     *         取回其余结果 → 关闭主动对象
     *
     * @param args 命令行参数（本演示不使用）
     * @throws InterruptedException 主线程 sleep/getResult/join 被中断
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 主动对象模式(Active Object)演示 ==========");
        System.out.println("体验：方法调用变成消息排队，提交立即返回，执行在线程中异步完成\n");

        ActiveObjectProxy proxy = new ActiveObjectProxy();

        // ---- 第一步：连续提交 4 个任务 ----
        // 演示特征：每次 submitTask 都是"造消息 → 入队 → 立即返回"，
        //          4 次提交瞬间完成，而真正的计算由调度线程慢慢排队执行
        System.out.println("【第一步】主线程连续提交 4 个任务(相当于调用 4 个方法)");
        Task t1 = proxy.submitTask("任务A-计算平方", 800L, 5);   // 慢任务：800ms
        Task t2 = proxy.submitTask("任务B-计算平方", 300L, 7);   // 快任务：300ms
        Task t3 = proxy.submitTask("任务C-计算平方", 500L, 9);   // 中速任务：500ms
        Task t4 = proxy.submitTask("任务D-计算平方", 100L, 11);  // 最快任务：100ms
        System.out.println("[" + LocalTime.now().format(TIME) + "] 4 个任务全部提交完毕，"
                + "提交总共只花了几毫秒(提交 != 执行，执行由调度线程慢慢做)");

        // ---- 第二步：主线程先去忙别的 ----
        // 演示特征：调用方不等结果——提交完就干自己的事，与执行线程并行前进
        System.out.println("\n【第二步】主线程不等结果，先忙别的(模拟业务处理 1 秒)");
        Thread.sleep(1000);

        // ---- 第三步：现场演示"结果未就绪时取结果会阻塞等待" ----
        // 演示特征：任务E 刚提交、前面还有 C、D 排队，getResult 会 wait 阻塞，
        //          直到调度线程执行完 E、notifyAll 唤醒主线程——这正是"未来结果"(Future)
        System.out.println("\n【第三步】主线程提交慢任务E，并立刻取它的结果(未就绪则阻塞等待)");
        Task t5 = proxy.submitTask("任务E-计算平方", 1200L, 12); // 1200ms 慢任务
        long waitStart = System.currentTimeMillis();
        String resultE = t5.getResult(); // 结果没好 → 主线程在这里阻塞等待(等待-通知)
        long waited = System.currentTimeMillis() - waitStart;
        System.out.println("[" + LocalTime.now().format(TIME) + "] 主线程拿到 " + resultE
                + "，等待了约 " + waited + " 毫秒(期间调度线程先做完了 C、D 才轮到 E)");

        // ---- 第四步：取回其余结果 ----
        // 演示特征：此刻 A~D 早已执行完，getResult 立即返回，不再阻塞
        System.out.println("\n【第四步】主线程取回其余 4 个任务的结果(均已就绪，立即返回)");
        System.out.println("[" + LocalTime.now().format(TIME) + "] " + t1.getResult());
        System.out.println("[" + LocalTime.now().format(TIME) + "] " + t2.getResult());
        System.out.println("[" + LocalTime.now().format(TIME) + "] " + t3.getResult());
        System.out.println("[" + LocalTime.now().format(TIME) + "] " + t4.getResult());

        // ---- 第五步：关闭主动对象 ----
        // 演示特征：停机哨兵排在所有任务之后，调度线程干完手里和排队的活才退出；
        //          join 保证主线程等到调度线程结束，程序干净退出、不会卡死
        System.out.println("\n【第五步】关闭主动对象(投递停机哨兵，等调度线程干完活再下班)");
        proxy.shutdown();
        System.out.println("\n==================================================");
        System.out.println("演示结束：5 个任务全部异步执行完毕，调度线程已安全退出");
    }
}
