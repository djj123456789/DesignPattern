package com.example.designpattern.doublebuffer;

/**
 * 【双缓冲】(Double Buffer,架构类)——演示客户端:单缓冲演示撕裂问题,双缓冲用并发读写验证"永远读到完整帧"
 * 角色:客户端(Client)——组装缓冲、写者与读者,发起演示
 * 类结构:先确定性演示单缓冲"换幕换到一半"的撕裂;再用 WriterTask/ReaderTask 两个线程
 *         对 DoubleBufferDisplay 并发读写,统计双缓冲下的撕裂次数。
 * 设计思路:验收双缓冲的两个核心点——(1) 单缓冲的绘制过程暴露给观众,必然产生撕裂;
 *         (2) 双缓冲把绘制挪到后台、用原子 swap 换幕,读者永远读到完整画面(撕裂恒为 0)。
 * 适用场景:教学演示;真实对照 Swing 双缓冲与显卡 vsync(垂直同步)。
 * 通俗理解:先看"直接在舞台上搭布景"(单缓冲)被观众撞见半截场面的穿帮,
 *         再看"后台布置 + 幕布一拉"(双缓冲)让观众每场都看到完整舞台。
 */
public class DoubleBufferDemo {

    /** 演示用画面宽度 */
    private static final int WIDTH = 6;

    /** 演示用画面高度 */
    private static final int HEIGHT = 4;

    /**
     * 程序入口:演示单缓冲撕裂与双缓冲无撕裂
     * @param args 命令行参数(本演示不使用)
     */
    public static void main(String[] args) {
        System.out.println("========== 双缓冲模式(Double Buffer)演示 ==========");

        // 1. 变体一(单缓冲直写):第 1 帧整帧画完,观众看到完整画面
        //    演示特征:单缓冲只有一块画布,画布即屏幕——绘制过程观众全程可见
        System.out.println("--- 第 1 步:变体一(单缓冲直写)——第 1 帧(A)整帧绘制完成 ---");
        SingleBufferDisplay single = new SingleBufferDisplay(WIDTH, HEIGHT);
        single.renderFrame('A', 0);
        System.out.println("  观众此刻看到的画面:");
        printBuffer(single.getScreen());

        // 2. 写者开始画第 2 帧(B),刚画完上面 2 行——模拟"绘制进行到一半"
        //    演示特征:单缓冲下画面正处于"半新半旧"状态,此刻被读到就是撕裂
        System.out.println("--- 第 2 步:写者开始画第 2 帧(B),刚画完上面 2 行(绘制耗时中) ---");
        single.renderTopRows('B', 2);
        System.out.println("  观众此刻抬头,读到的画面:");
        printBuffer(single.getScreen());
        boolean torn = !ReaderTask.isUniform(single.getScreen());
        System.out.println("  完整性检查: " + (torn ? "撕裂!上面 2 行是 B(新帧)、下面 2 行是 A(旧帧)" : "完整"));

        // 3. 写者画完剩余行,画面恢复完整
        //    演示特征:只有"恰好画完"的瞬间观众才看到正确画面——真实并发中"正在画"与"正在看"
        //    的时刻不可控,单缓冲的闪烁与撕裂无法避免,这就是需要双缓冲的原因
        System.out.println("--- 第 3 步:写者画完剩余行,画面恢复完整 ---");
        single.renderTopRows('B', HEIGHT);
        printBuffer(single.getScreen());
        System.out.println("  结论:单缓冲下,绘制过程中任何时候被看到都会看到半新半旧的撕裂画面");
        System.out.println();

        // 4. 变体二(双缓冲):写者与读者两线程并发运行
        //    演示特征:写者连续写多帧(A/B 交替),读者以更快频率反复读前台——后台渲染+原子切换
        System.out.println("--- 第 4 步:变体二(双缓冲)——写者连续写 8 帧,读者并发读 20 次 ---");
        DoubleBufferDisplay display = new DoubleBufferDisplay(WIDTH, HEIGHT);
        WriterTask writer = new WriterTask(display, 8, 60);
        ReaderTask reader = new ReaderTask(display, 20, 25);
        Thread writerThread = new Thread(writer, "写者线程");
        Thread readerThread = new Thread(reader, "读者线程");
        System.out.println("  写者画满后台缓冲后 swap 换幕,读者只读前台——两线程同时启动...");
        writerThread.start();
        readerThread.start();
        joinQuietly(writerThread);
        joinQuietly(readerThread);

        // 5. 统计:双缓冲下撕裂次数恒为 0
        //    演示特征:swap 是原子引用切换且退役缓冲不再被改写,读者拿到的引用
        //    要么是完整旧帧、要么是完整新帧,绝无中间态——读者每帧读到的都是完整画面
        System.out.println("--- 第 5 步:统计结果 ---");
        System.out.println("  写者共换幕 8 帧,读者共读 20 次,读到撕裂画面 " + reader.getTearCount() + " 次");
        System.out.println("  为什么恒为 0: 写入只发生在后台缓冲;swap() 是原子引用切换;退役缓冲不再被改写");
        System.out.println("  → 读者拿到的前台引用,要么是完整旧帧,要么是完整新帧,绝无中间态");

        // 6. 总结:单缓冲 vs 双缓冲 + 真实框架对照
        //    演示特征:模式价值一句话——后台渲染+原子切换,避免画面闪烁与撕裂
        System.out.println("--- 第 6 步:总结与真实框架对照 ---");
        System.out.println("  单缓冲: 直写屏幕,绘制过程可见 → 闪烁、撕裂");
        System.out.println("  双缓冲: 后台备幕 + 原子换幕 → 观众永远看到完整画面");
        System.out.println("  Swing:  JComponent 默认双缓冲——先把组件画进内存缓冲,再整体贴屏,消除闪烁");
        System.out.println("  显卡:   vsync(垂直同步)在显示器刷新的间隙交换缓冲,避免画面撕裂");

        System.out.println("==================================================");
    }

    /**
     * 把一块帧缓冲打印成带边框的文字画面
     * @param buffer 要打印的帧缓冲
     */
    private static void printBuffer(FrameBuffer buffer) {
        for (int y = 0; y < buffer.getHeight(); y++) {
            StringBuilder line = new StringBuilder("    |");
            for (int x = 0; x < buffer.getWidth(); x++) {
                line.append(buffer.getPixel(x, y)).append(' ');
            }
            line.append("|");
            System.out.println(line.toString());
        }
    }

    /**
     * 安静地等待线程结束(最多等 2 秒)
     * @param thread 要等待的线程
     */
    private static void joinQuietly(Thread thread) {
        try {
            thread.join(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
