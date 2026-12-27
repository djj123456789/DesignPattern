package com.example.designpattern.readwritelock;

/**
 * 【读写锁模式】(Read-Write Lock，并发模式)——共享数据（SharedData）：被读写锁保护的数据
 * 职责：持有真正要被多线程读写的数据（StringBuffer），对外提供 read()/write() 两个操作，
 *      每个操作内部先拿锁、做完再放锁，保证数据安全。
 * 角色：共享数据（SharedData）——模式中"被保护的对象"，自己既是数据的容器又是加锁的守门人。
 * 类结构：持有 ReadWriteLock 一把锁 + StringBuffer 一份数据；read() 走 readLock/readUnlock，
 *         write() 走 writeLock/writeUnlock；读区内故意 sleep，把"多读者并发"演给你看；
 *         另提供 readSlowly() 教学辅助方法，用于演示写优先规则。
 * 设计思路：锁的获取与释放必须成对出现，用 try/finally 保证释放——这是所有锁的标准用法。
 *         读操作慢（模拟逐字阅读），是为了让多个读者同时在读区内交叠，证明"读-读并发"；
 *         写操作独占，任何读者、写者都进不来。
 * 适用场景：所有"读多写少"的共享数据，如在线文档、字典缓存、系统配置。
 * 通俗理解：公告栏——路过的人可以同时站在栏前看（并发读），谁都不影响谁；
 *         但管理员来换公告时，先把人群请开，换完再放行（独占写）。
 */
public class SharedData {

    /** 真正的数据：用 StringBuffer（线程安全的字符串缓冲区）模拟一份共享文档 */
    private final StringBuffer buffer;

    /** 自实现的读写锁：数据的所有访问都先经过它 */
    private final ReadWriteLock lock = new ReadWriteLock();

    /**
     * 构造共享数据，给定初始内容
     *
     * @param initContent 初始内容
     */
    public SharedData(String initContent) {
        this.buffer = new StringBuffer(initContent);
    }

    /**
     * 读操作：拿读锁 → 逐字读内容 → 放读锁
     * 演示要点：读区内的 sleep 模拟"读得很慢"，多名读者会同时留在读区内，证明读-读并发。
     *
     * @return 读到的内容快照
     * @throws InterruptedException 读锁等待/读过程被中断
     */
    public String read() throws InterruptedException {
        lock.readLock(); // 拿读锁：没有写者就能进，多个读者可以同时进来
        try {
            // 模拟"读得很慢"：故意让读者在读区内停留，方便观察多个读者交叠
            Thread.sleep(150L);
            return buffer.toString(); // 返回此刻的内容快照
        } finally {
            lock.readUnlock(); // 无论是否异常，读锁都必须释放
        }
    }

    /**
     * 写操作：拿写锁 → 追加一段内容 → 放写锁
     * 演示要点：写区独占——写者进来时所有读者、写者都被挡在门外。
     *
     * @param text 要追加的文本
     * @throws InterruptedException 写锁等待被中断
     */
    public void write(String text) throws InterruptedException {
        lock.writeLock(); // 拿写锁：没有任何读者、写者时才能进
        try {
            // 模拟"写得很慢"：写者独占写区期间，读者只能排队
            Thread.sleep(200L);
            buffer.append(text);
        } finally {
            lock.writeUnlock(); // 无论是否异常，写锁都必须释放
        }
    }

    /**
     * 慢读（教学辅助方法）：拿读锁后停留指定毫秒再返回
     * 用途：演示"写优先"规则时，让读者长时间占住读区，制造写者排队、新读者被挡的窗口。
     *
     * @param holdMillis 在读区内停留的毫秒数
     * @throws InterruptedException 等待/停留被中断
     */
    public void readSlowly(long holdMillis) throws InterruptedException {
        lock.readLock();
        try {
            System.out.println("    [共享数据] " + Thread.currentThread().getName()
                    + " 已进入读区，停留 " + holdMillis + " 毫秒");
            Thread.sleep(holdMillis);
        } finally {
            lock.readUnlock();
            System.out.println("    [共享数据] " + Thread.currentThread().getName() + " 离开读区，释放读锁");
        }
    }
}
