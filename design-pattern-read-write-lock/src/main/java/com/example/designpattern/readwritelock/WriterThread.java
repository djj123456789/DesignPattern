package com.example.designpattern.readwritelock;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * 【读写锁模式】(Read-Write Lock，并发模式)——写者线程（WriterThread）：独占写者
 * 职责：反复向共享数据追加内容；每次写入独占整个数据，任何读者、写者都必须等待。
 * 角色：写者（Writer）——模式的"写少"一方，写入时独占（互斥）。
 * 类结构：实现 Runnable，run() 循环 writeCount 次调用 sharedData.write(...)，并打印写入内容；
 *         用时间戳展示"写前排队、写完放行"的时间线。
 * 设计思路：写者调用 write() 时先在锁上登记排队（waitingWriters++），这一步实现"写优先"：
 *         一旦有写者在等，新来的读者就不能插队，保证写者不会被源源不断的读者饿死。
 * 适用场景：模拟缓存更新方、配置修改方等"偶尔改写"的线程。
 * 通俗理解：图书馆里整理书架的管理员——进去整理前先关好门（独占），读者都等在门外；
 *         他整理完开门（notifyAll），等在外面的人再按规则进来。
 */
public class WriterThread implements Runnable {

    /** 时间格式：HH:mm:ss.SSS，用于观察写者排队与独占的时间线 */
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    /** 要写入的共享数据 */
    private final SharedData data;

    /** 本线程要执行的写入次数 */
    private final int writeCount;

    /**
     * 构造写者线程
     *
     * @param data       要写入的共享数据
     * @param writeCount 写入次数
     */
    public WriterThread(SharedData data, int writeCount) {
        this.data = data;
        this.writeCount = writeCount;
    }

    /**
     * 线程执行体：循环向共享数据追加内容并打印
     */
    @Override
    public void run() {
        try {
            for (int i = 1; i <= writeCount; i++) {
                String text = "[" + Thread.currentThread().getName() + " 第 " + i + " 次写入] ";
                System.out.println("[" + LocalTime.now().format(TIME) + "] "
                        + Thread.currentThread().getName() + " 申请写锁，准备追加：" + text);
                data.write(text); // 写锁在 write() 内部获取与释放，读者此刻只能排队
                Thread.sleep(80L); // 两次写入间稍作休息，给读者留出阅读窗口
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
        }
    }
}
