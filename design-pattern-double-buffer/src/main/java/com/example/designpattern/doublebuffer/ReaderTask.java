package com.example.designpattern.doublebuffer;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【双缓冲】(Double Buffer,架构类)——读者任务:反复读取前台画面并校验是否完整(无撕裂)
 * 角色:读者(Reader)——并发演示中的消费者线程
 * 类结构:implements Runnable;持 DoubleBufferDisplay;run() 里循环 readCount 次:
 *         先取前台引用(原子读)→ 逐像素校验画面内所有字符是否一致 → 一致=完整帧,不一致=撕裂并计数;
 *         撕裂次数用 AtomicInteger(原子整数:跨线程安全的自增计数器)累计,供主线程结束后查询。
 * 设计思路:读者故意采用"先拿到前台引用,再慢慢逐格读"这种最容易被"写一半"坑害的读法——
 *         双缓冲下拿到的引用要么是完整旧帧要么是完整新帧(swap 是原子引用交换,且退役缓冲不再被改写),
 *         因此撕裂计数恒为 0;前 3 次读取把画面打印出来,直观展示读者看到的完整帧。
 * 适用场景:显示器刷新电路读取帧缓冲;教学演示中作为撕裂的检测器。
 * 通俗理解:读者就是台下观众——每场都抬头看舞台,一眼扫过全场看有没有"半新半旧"的穿帮画面。
 */
public class ReaderTask implements Runnable {

    /** 要读取的双缓冲显示器 */
    private final DoubleBufferDisplay display;

    /** 一共读取的次数 */
    private final int readCount;

    /** 每两次读取之间的间隔毫秒 */
    private final long readIntervalMs;

    /** 撕裂计数:AtomicInteger 保证写者线程与主线程都能安全读写同一个计数 */
    private final AtomicInteger tearCount = new AtomicInteger();

    /**
     * 创建读者任务
     * @param display 要读取的双缓冲显示器
     * @param readCount 一共读取的次数
     * @param readIntervalMs 每两次读取之间的间隔毫秒
     */
    public ReaderTask(DoubleBufferDisplay display, int readCount, long readIntervalMs) {
        this.display = display;
        this.readCount = readCount;
        this.readIntervalMs = readIntervalMs;
    }

    /**
     * 读者线程体:反复读取前台画面,逐像素校验画面是否完整,撕裂则计数
     */
    @Override
    public void run() {
        for (int i = 0; i < readCount; i++) {
            // 关键读法:先拿一次前台引用,再慢慢逐格读——若缓冲在读取途中被改写,就会读到混帧(撕裂)
            FrameBuffer front = display.getFront();
            char first = front.getPixel(0, 0);
            boolean torn = false;
            for (int y = 0; y < front.getHeight() && !torn; y++) {
                for (int x = 0; x < front.getWidth(); x++) {
                    if (front.getPixel(x, y) != first) {
                        torn = true;   // 画面里同时出现两种内容:半新半旧,即撕裂
                        break;
                    }
                }
            }
            if (torn) {
                tearCount.incrementAndGet();
                System.out.println("  [读者] 第 " + (i + 1) + " 次读取: 撕裂!画面里混有新旧两种内容");
            } else if (i < 3) {
                // 前 3 次读取打印画面内容,直观展示读者读到的完整帧
                System.out.println("  [读者] 第 " + (i + 1) + " 次读取: 完整帧(内容=" + first + "),无撕裂");
            }
            try {
                Thread.sleep(readIntervalMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    /**
     * 查询本次任务读到的撕裂次数(供主线程在任务结束后统计)
     * @return 撕裂帧数
     */
    public int getTearCount() {
        return tearCount.get();
    }

    /**
     * 校验一块画面是否完整(所有像素同字符);静态工具方法,演示代码与读者共用同一把"尺子"
     * @param buffer 要校验的帧缓冲
     * @return true=画面完整统一,false=画面混有不同内容(撕裂)
     */
    public static boolean isUniform(FrameBuffer buffer) {
        char first = buffer.getPixel(0, 0);
        for (int y = 0; y < buffer.getHeight(); y++) {
            for (int x = 0; x < buffer.getWidth(); x++) {
                if (buffer.getPixel(x, y) != first) {
                    return false;
                }
            }
        }
        return true;
    }
}
