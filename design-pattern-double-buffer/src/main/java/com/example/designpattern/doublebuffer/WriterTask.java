package com.example.designpattern.doublebuffer;

/**
 * 【双缓冲】(Double Buffer,架构类)——写者任务:连续产出多帧画面,画进后台缓冲并换幕
 * 角色:写者(Writer)——并发演示中的生产者线程
 * 类结构:implements Runnable(可运行任务:实现了 run() 方法、能交给线程执行的对象);
 *         持 DoubleBufferDisplay;run() 里循环 renderFrame(...) 共 frameCount 帧,
 *         帧间停顿 frameIntervalMs 模拟真实渲染耗时;与 ReaderTask 同时运行,读者永远读到完整帧。
 * 设计思路:写者只接触后台缓冲(经 renderFrame 间接写入),永远不直接改前台;
 *         帧号循环选字符(A/B 交替),让读者能凭"画面内字符是否统一"判断是否撕裂。
 * 适用场景:游戏渲染线程持续产帧;视频解码器持续产帧送显。
 * 通俗理解:写者就是话剧后台的布景工——一帧一帧把下一幕布置好,每布置完一幕就拉一次幕布(swap)。
 */
public class WriterTask implements Runnable {

    /** 要写入的双缓冲显示器 */
    private final DoubleBufferDisplay display;

    /** 一共要产出的帧数 */
    private final int frameCount;

    /** 每两帧之间的间隔毫秒(模拟真实渲染耗时) */
    private final long frameIntervalMs;

    /**
     * 创建写者任务
     * @param display 要写入的双缓冲显示器
     * @param frameCount 一共要产出的帧数
     * @param frameIntervalMs 每两帧之间的间隔毫秒
     */
    public WriterTask(DoubleBufferDisplay display, int frameCount, long frameIntervalMs) {
        this.display = display;
        this.frameCount = frameCount;
        this.frameIntervalMs = frameIntervalMs;
    }

    /**
     * 写者线程体:连续产 frameCount 帧(A/B 交替),每帧画满后台缓冲后 swap 换幕
     */
    @Override
    public void run() {
        for (int i = 0; i < frameCount; i++) {
            char frameChar = (i % 2 == 0) ? 'A' : 'B';   // 相邻两帧内容不同,读者才能凭内容判断读到的是哪一帧
            display.renderFrame(frameChar);
            System.out.println("  [写者] 第 " + (i + 1) + " 帧画完(内容=" + frameChar + "),已 swap 换幕");
            try {
                Thread.sleep(frameIntervalMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}
