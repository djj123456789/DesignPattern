package com.example.designpattern.guardedsuspension;

/**
 * 【保护性暂挂模式】(Guarded Suspension，并发模式)——演示客户端
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 RequestQueue（请求队列——守护条件"非空/不满"的所在地）、ServerThread（取数据线程——等队列非空）、ClientThread（放数据线程——等队列不满）等模式角色组装起来跑一遍
 * 类结构：GuardedSuspensionDemo 扮演编排者：先让取数据线程（ServerThread）上岗，
 *         对着空队列"暂挂"等待；再让放数据线程（ClientThread）快速投放 5 条请求，
 *         在容量只有 3 的队列前撞上"队列满 → 暂挂"；最后投放终止哨兵，双方收工。
 * 设计思路：刻意安排"两个方向的等待"——取数据线程等"队列非空"、放数据线程等"队列不满"，
 *         把保护性暂挂模式"条件不满足就等着、条件满足再继续"的核心一次看全。
 * 适用场景：教学演示，直观展示 wait/notify 的协作全过程。
 * 运行方式：java com.example.designpattern.guardedsuspension.GuardedSuspensionDemo
 * 通俗理解：像看一条流水线的交接实况——取货员先到位，对着空台面原地待命；
 *         送货员开始猛放货，台面很快堆满，送货员也被迫原地待命；
 *         取货员拿走一件，送货员立刻补上一件……直到送出"下班通知"，双方收工。
 */
public class GuardedSuspensionDemo {

    /**
     * 程序入口：演示"队列空 → 取数据线程等待"与"队列满 → 放数据线程等待"两种守护条件
     *
     * @param args 命令行参数（本演示不使用）
     * @throws InterruptedException 主线程 sleep/join 被中断
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 保护性暂挂模式(Guarded Suspension)演示 ==========");
        System.out.println("守护条件：队列非空才能取、队列不满才能放；条件不满足就 wait 暂挂，"
                + "条件满足被 notifyAll 唤醒再继续\n");

        // 容量只有 3 的请求队列：空间紧张，很容易触发"队列满 → 等待"
        RequestQueue queue = new RequestQueue(3);

        // ---- 第一步：取数据线程先上岗 ----
        // 演示特征：队列为空 → takeRequest 的守护条件(队列非空)不满足 → 线程 wait 暂挂，
        //          不报错、不空转（不消耗 CPU），耐心等数据到来
        System.out.println("【第一步】取数据线程先上岗，对着空队列暂挂等待");
        Thread server = new Thread(new ServerThread(queue), "取货员");
        server.start();

        // 主线程睡 1 秒，让取数据线程把"等待"展示充分（这期间它一直处于 wait 状态）
        Thread.sleep(1000);

        // ---- 第二步：放数据线程快速投放 5 条请求 ----
        // 演示特征：投放速度远快于处理速度，队列 3 个位置很快占满，
        //          第 4 条起 putRequest 的守护条件(队列不满)不满足 → 放数据线程暂挂
        System.out.println("\n【第二步】放数据线程上岗，快速投放 5 条请求(队列容量只有 3)");
        Thread client = new Thread(new ClientThread(queue, 5), "送货员");
        client.start();

        // ---- 第三步：等双方全部收工 ----
        // 演示特征：取数据线程每取走一条就 notifyAll → 放数据线程被唤醒、补位，如此接力；
        //          最后终止哨兵经队列送达，取数据线程退出循环，两个线程 join 收尾，
        //          程序自然结束、不会卡死
        client.join();
        server.join();
        System.out.println("\n==================================================");
        System.out.println("演示结束：等待-通知全流程跑通，双方线程均已正常退出");
    }
}
