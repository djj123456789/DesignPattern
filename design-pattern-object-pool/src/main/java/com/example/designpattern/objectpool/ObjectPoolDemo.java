package com.example.designpattern.objectpool;

/**
 * 【对象池模式】演示：数据库连接池模拟——借出（borrow）复用旧连接，池满时等待归还。
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 ObjectPool（对象池）、
 *         PooledResource（被池化对象）与 ResourceFactory（工厂，main 中匿名内部类现场实现）等模式角色组装起来跑一遍。
 * <p>
 * 演示场景：容量上限为 2 的连接池。演示四条主线：池空时 borrow 触发新建；
 *          归还后再 borrow 拿到的是同一个旧连接（复用，连接号相同，证明没有新建）；
 *          两个连接都被借走时第三个借用线程进入等待；有人归还后等待线程被唤醒拿到连接。
 * 类结构：本类为演示入口，依赖对象池 ObjectPool 与被池化对象 PooledResource，
 *         并通过匿名内部类现场提供 ResourceFactory 工厂实现——池的管理与资源创建彻底解耦。
 * 设计思路：把验证要点拆成"池空新建→归还复用→池满等待→归还唤醒"四个场景逐步演示，
 *         每一步打印一行输出并配行注释，让学习者对照输出理解"借出复用旧对象、池满时等待归还"。
 * 适用场景：学习对象池模式时直接运行本类 main 方法，对照输出与注释理解借出/归还的
 *         复用、新建与等待三条核心路径。
 * 运行方式：java com.example.designpattern.objectpool.ObjectPoolDemo
 * <p>
 * 【通俗理解】本类就是游泳馆的一天：泳圈管理处（容量 2 的池）先是给前两位游客
 * 现场造泳圈（新建连接）；第一位游客还回来后，第三位游客借到的还是那个 1 号泳圈
 * （复用）；当两个泳圈都在外面时，第四位游客只能排队（等待），管理处一收到归还
 * 就立刻喊他进场（notifyAll 唤醒）。全程管理处手里的泳圈总数从不超过 2 个。
 */
public class ObjectPoolDemo {

    /**
     * 程序入口：演示对象池的复用、新建与等待三条核心路径
     * @param args 命令行参数（未使用）
     * @throws Exception 借用资源等待期间线程被中断时抛出
     */
    public static void main(String[] args) throws Exception {
        System.out.println("========== 对象池模式（Object Pool）演示：连接池模拟 ==========");

        // 1. 创建容量上限为 2 的连接池；工厂用匿名内部类现场实现（JDK 8 写法）
        ObjectPool<PooledResource> pool = new ObjectPool<PooledResource>(2, new ResourceFactory<PooledResource>() {
            /** 匿名内部类可以有自己的字段：给每条新建的连接编号 */
            private int nextId = 1;

            /**
             * 工厂方法：真正"建立连接"的地方，编号自增保证每条连接号唯一
             * @return 新建立的模拟连接
             */
            @Override
            public PooledResource create() {
                return new PooledResource(nextId++);
            }
        });

        // 2. 连续借两次：池里没有空闲资源且未达上限 → 演示"池空则新建"
        System.out.println("\n--- 场景一：池空时 borrow，触发两次新建 ---");
        PooledResource r1 = pool.borrow();
        PooledResource r2 = pool.borrow();
        System.out.println("  当前空闲：" + pool.getIdleCount() + " 个（两个连接全部借出中）");

        // 3. 归还 r1 再借：借到的是同一个连接（编号相同）→ 演示"复用"是对象池的核心价值
        System.out.println("\n--- 场景二：归还后再借，复用的是旧连接 ---");
        pool.returnResource(r1);
        PooledResource r3 = pool.borrow();
        System.out.println("  r1 编号=" + r1.getId() + "，r3 编号=" + r3.getId() + "（编号相同=复用成功，没有新建）");

        // 4. 此时 r2、r3 都在外面，池已空且达上限 → 第三个借用线程只能等待
        System.out.println("\n--- 场景三：池空且达上限，借用线程进入等待 ---");
        Thread worker = new Thread(new Runnable() {
            /**
             * 工作线程：向池借连接——池空且达上限，borrow 会阻塞在这里，
             * 直到有人归还连接并唤醒它
             */
            @Override
            public void run() {
                try {
                    PooledResource r4 = pool.borrow(); // 池空且达上限：这里会阻塞等待
                    System.out.println("      [线程] 被唤醒，借到编号=" + r4.getId() + " 的连接");
                    r4.query("SELECT * FROM orders"); // 用完必须归还：不归还其他人永远借不到
                    pool.returnResource(r4);
                } catch (InterruptedException e) {
                    System.out.println("      [线程] 等待被中断：" + e.getMessage());
                }
            }
        });
        worker.start();

        // 主线程睡 800 毫秒：worker 仍被阻塞（借不到资源），证明"等待"真的发生了
        Thread.sleep(800);
        System.out.println("  800ms 后 worker 仍没拿到连接（池中 0 空闲）——等待中");

        // 5. 主线程归还 r2：演示"归还唤醒等待者"——worker 立刻被 notifyAll 唤醒拿到连接
        System.out.println("\n--- 场景四：归还一个连接，唤醒等待线程 ---");
        pool.returnResource(r2);
        worker.join(); // 等 worker 用完归还后再继续，保证输出顺序稳定

        // 6. 归还 r3，全部回池：演示池的"总量守恒"——自始至终最多只存在过 2 条连接
        pool.returnResource(r3);
        System.out.println("\n最终空闲：" + pool.getIdleCount() + " 个（2 个连接全部回池，全程只新建过 2 次）");

        System.out.println("==================================================");
    }
}
