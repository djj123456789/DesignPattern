package com.example.designpattern.balking;

/**
 * 【阻止模式】(Balking，并发模式)——保存线程（SaverThread）：模拟"自动保存"定时器
 * 职责：模拟编辑器/办公软件的自动保存机制——每隔固定时间触发一次保存请求；
 *       具体要不要真保存，完全交给 DataFile 的阻止逻辑判断。
 * 角色：保存线程（SaverThread）——保存请求的发起者；它不关心内容改没改，
 *       每次都规规矩矩地发起保存请求，被"阻止"也不恼。
 * 类结构：SaverThread 实现 Runnable，持有 DataFile 引用、发起次数与间隔，
 *         run() 中循环调用 dataFile.save() 并在每次请求间 sleep。
 * 设计思路：自动保存线程是"定时发请求"的完美例子：大多数时刻文档并没有变化，
 *         若无阻止逻辑，每次都会白写一遍磁盘；有了阻止判断，没变化的那几次请求
 *         在一行判断后立即返回，几乎零开销。
 * 适用场景：定时任务里大量"可能不需要执行"的请求：心跳、缓存刷新、日志刷盘等。
 * 通俗理解：办公室里每小时巡逻一次的保安——到点就去问一句"有情况吗"（发保存请求），
 *         没情况就记录一下走人（被阻止），有情况才处理（真正保存）。
 */
public class SaverThread implements Runnable {

    /** 保存的执行者：每次发起保存请求的目标 */
    private final DataFile dataFile;

    /** 总共发起多少次保存请求 */
    private final int saveTimes;

    /** 每次请求之间的间隔（毫秒）：模拟"每隔一段时间自动保存一次" */
    private final long intervalMillis;

    /**
     * 构造保存线程
     *
     * @param dataFile       保存请求的目标
     * @param saveTimes      发起保存请求的总次数
     * @param intervalMillis 相邻两次请求的间隔（毫秒）
     */
    public SaverThread(DataFile dataFile, int saveTimes, long intervalMillis) {
        this.dataFile = dataFile;
        this.saveTimes = saveTimes;
        this.intervalMillis = intervalMillis;
    }

    /**
     * 自动保存逻辑：按固定节奏发起 saveTimes 次保存请求
     * 说明：每次请求间隔用 Thread.sleep 模拟"定时"；线程只负责"按时发请求"，
     *      请求被接受还是被阻止，由 DataFile.save() 决定。
     */
    @Override
    public void run() {
        for (int i = 1; i <= saveTimes; i++) {
            System.out.print("  [" + Thread.currentThread().getName() + " 第 " + i + " 次自动保存] ");
            dataFile.save();
            try {
                Thread.sleep(intervalMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}
