package com.example.designpattern.twophasetermination;

/**
 * 【两阶段终止模式】(Two-Phase Termination，并发模式)——体面工作者（GracefulWorker）：先请停、干完手头活再退
 * 职责：一个长命的工作线程——平时循环干活；收到"停止请求"后不硬拔电源，
 *      而是把手头任务做完，最后在 finally 里清理资源，体面退场。
 * 角色：工作者线程（Worker Thread）——模式的主体：被主线程"请停"，自己掌握"怎么停"。
 * 类结构：volatile boolean stopping 是停止请求标志（volatile：变量的修改对所有线程立即可见）；
 *      workerThread 保存本线程引用，供 shutdown() 从外部 interrupt 唤醒；
 *      run() 是"干活循环"：每轮先检查 stopping/中断，再处理任务；
 *      shutdown() 是第一阶段"请停一下"：置标志 + interrupt 唤醒；
 *      第二阶段由调用方执行：join 等线程真的退出；finally 里 cleanup() 保证资源必被释放。
 * 设计思路：线程不能从外部粗暴打死（Thread.stop() 已废弃——会留下烂摊子：锁不还、资源不关、状态写一半），
 *      唯一的正确姿势就是"两阶段"：第一阶段，主线程发"停止请求"（置 stopping 标志 + interrupt 唤醒正在睡眠的线程）；
 *      第二阶段，主线程 join 等待，worker 处理完手头任务后自己退出循环，finally 清理，双方体面收工。
 *      用 stopping 标志而不是只靠 interrupt 的原因：标志是"商量"（做完手头活再走），
 *      interrupt 是"叫醒"（防止线程正睡着听不到商量）；两者配合才优雅。
 * JDK 对照：ExecutorService 的两阶段终止就是本模式的现成实现——
 *      shutdown() 对应第一阶段（不再接新任务、温和停机），awaitTermination() 对应第二阶段（等待线程体面退出）。
 * 适用场景：任何需要"优雅停机"的长命线程/服务：后台批处理线程、消息消费者、Web 容器停服务、游戏主循环。
 * 通俗理解：半夜打扰正在打游戏的室友——不能直接拔电源（会烧坏主机、存档丢失），
 *      正确做法是拍拍他："这局打完就睡吧"（第一阶段：置停止标志 + 叫醒）；
 *      然后你坐旁边等他打完这局、存档、关电脑（第二阶段：join 等待），
 *      他关机前还不忘把灯关了（finally 清理资源）——这才是体面收工。
 */
public class GracefulWorker implements Runnable {

    /** 停止请求标志：主线程请停时置 true；volatile 保证 worker 线程每次都能立刻读到最新值 */
    private volatile boolean stopping = false;

    /** 本工作者线程的引用：run() 里记录，shutdown() 靠它从外部 interrupt 唤醒 worker */
    private volatile Thread workerThread;

    /** 工作者名字：输出时区分是哪个线程 */
    private final String name;

    /** 已处理的任务计数：演示进度用 */
    private int taskCount = 0;

    /**
     * 构造一名工作者
     *
     * @param name 工作者名字（仅用于打印）
     */
    public GracefulWorker(String name) {
        this.name = name;
    }

    /**
     * 工作者主循环：不断处理任务，直到收到停止请求才体面退出
     * 说明：循环顶部同时检查两路停止信号——stopping 标志（商量）与线程中断（叫醒）；
     *      无论哪种信号先到，都是"把手头任务做完再退出"；finally 保证清理一定执行。
     */
    @Override
    public void run() {
        workerThread = Thread.currentThread(); // 记录自己：好让 shutdown() 从外面 interrupt 我
        System.out.println("[" + name + "] 上岗，开始循环干活...");
        try {
            while (!stopping && !Thread.currentThread().isInterrupted()) {
                doTask(); // 处理手头任务：任务内部会"做完才返回"（这是本模式的关键）
            }
            System.out.println("[" + name + "] 收到停止请求，退出干活循环");
        } finally {
            cleanup(); // 无论正常退出还是被中断，清理资源都必做（体面收工的最后一步）
        }
    }

    /**
     * 第一阶段——请求停止（由主线程调用）：置停止标志 + interrupt 唤醒
     * 说明：只"请停"，不"硬杀"。stopping=true 是发通知；interrupt() 是确保通知送达——
     *      如果 worker 此刻正 Thread.sleep 睡大觉，光置标志它是听不见的（要等睡醒），
     *      interrupt 会立刻打断睡眠、抛出 InterruptedException 把它叫醒，让停止请求即时生效。
     */
    public void shutdown() {
        System.out.println("【第一阶段】主线程发出停止请求：置 stopping 标志 + interrupt 叫醒 worker");
        stopping = true;          // 置停止标志：这是"商量"的书面通知
        Thread t = workerThread;  // 拿到 worker 线程引用（volatile 保证读到最新值）
        if (t != null) {
            t.interrupt();        // interrupt 叫醒：防止 worker 正睡着听不到通知
        }
    }

    /**
     * 模拟处理一项任务：共 3 个小步骤，每步耗时 200ms
     * 说明：任务一旦开始就"有始有终"——中间收到 interrupt（停止请求）只是被打断睡眠，
     *      打印一句"先把当前任务做完"，然后继续把剩余步骤走完才返回。
     *      这正是"体面退出"与"粗暴中断"的分水岭：任务不会烂尾，数据不会写一半。
     */
    private void doTask() {
        taskCount++;
        System.out.println("[" + name + "] 开始处理 任务#" + taskCount);
        for (int step = 1; step <= 3; step++) {
            try {
                Thread.sleep(200); // 模拟任务的一小步（写文件、发请求...）
            } catch (InterruptedException e) {
                // 收到停止请求（interrupt 打断了睡眠）：不甩手不干，而是记下并把手头任务做完
                System.out.println("[" + name + "] 收到停止请求（interrupt 唤醒），但先把当前任务做完再退...");
            }
            System.out.println("[" + name + "] 任务#" + taskCount + " 步骤 " + step + "/3 完成");
        }
        System.out.println("[" + name + "] 任务#" + taskCount + " 全部步骤完成");
    }

    /**
     * 收尾清理：释放资源（关闭文件流、归还连接、刷新缓冲区...）
     * 说明：放在 finally 里，无论正常退出还是异常退出都必然执行——
     *      两阶段终止的最终价值就在这一句：资源绝不泄漏，状态保持一致。
     */
    private void cleanup() {
        System.out.println("[" + name + "] 清理资源：关闭文件流、归还数据库连接... 清理资源完成，线程体面退出");
    }
}
