package com.example.designpattern.readwritelock;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * 【读写锁模式】(Read-Write Lock，并发模式)——读者线程（ReaderThread）：并发读者
 * 职责：反复读取共享数据；与其他读者并发进入读区，与写者互斥。
 * 角色：读者（Reader）——模式的"读多"一方，多个读者同时读互不干扰。
 * 类结构：实现 Runnable，run() 循环 readCount 次调用 sharedData.read()，并打印读到的内容；
 *         用时间戳让输出顺序一目了然。
 * 设计思路：读者线程本身不知道锁的存在——加锁逻辑全部封装在 SharedData.read() 里，
 *         这是读写锁模式"对使用者透明"的体现：调用方只关心读，不关心同步细节。
 * 适用场景：模拟缓存读取方、页面浏览方等"只读不改"的线程。
 * 通俗理解：图书馆里的读者——进阅览室前管理员（锁）看一眼：里面没有整理人员（写者），
 *         就可以进去；几个读者同时在里面看书完全没问题。
 */
public class ReaderThread implements Runnable {

    /** 时间格式：HH:mm:ss.SSS，用于观察多个读者是否"同时"在读 */
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    /** 要读的共享数据 */
    private final SharedData data;

    /** 本线程要执行的读取次数 */
    private final int readCount;

    /**
     * 构造读者线程
     *
     * @param data      要读取的共享数据
     * @param readCount 读取次数
     */
    public ReaderThread(SharedData data, int readCount) {
        this.data = data;
        this.readCount = readCount;
    }

    /**
     * 线程执行体：循环读取共享数据并打印
     */
    @Override
    public void run() {
        try {
            for (int i = 1; i <= readCount; i++) {
                String content = data.read(); // 读锁在 read() 内部获取与释放，调用方无感知
                System.out.println("[" + LocalTime.now().format(TIME) + "] "
                        + Thread.currentThread().getName() + " 第 " + i + " 次读到：" + content);
                Thread.sleep(50L); // 两次读取间稍作休息，让不同读者的读区自然交叠
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
        }
    }
}
