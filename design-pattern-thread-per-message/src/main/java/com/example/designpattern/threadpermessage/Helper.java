package com.example.designpattern.threadpermessage;

/**
 * 【每消息一线程模式】(Thread Per Message，并发模式)——实际处理者（Helper）：真正干活的人
 * 职责：对每条消息做"真正的处理"——模拟耗时业务（sleep 300ms），并打印哪个线程在处理哪条消息。
 * 角色：实际处理者（Helper）——只关心"怎么把一件事做完"，不关心谁来调用、也不关心外面排了多少队。
 * 类结构：process(Request) 一个方法：打印"开始处理" → sleep 300ms 模拟耗时 → 打印"处理完成"。
 * 设计思路：Helper 与线程无关——在每消息一线程模式里它被"每人一条的新线程"调用；
 *      在变体二里它被"线程池的复用线程"调用；Helper 代码一个字都不用改（逻辑与执行方式解耦）。
 * 适用场景：业务处理单元：订单履约、图片处理、报表计算等"拿到一件做一件"的活。
 * 通俗理解：店里的掌勺师傅——小票递到谁手上（哪个线程），谁就照着做这道菜（process）；
 *      师傅不管外面排不排队，把手头的菜做好就行。
 */
public class Helper {

    /**
     * 处理一条请求消息：模拟耗时 300ms 的业务操作
     *
     * @param request 要处理的消息
     */
    public void process(Request request) {
        String threadName = Thread.currentThread().getName();
        System.out.println("  [" + threadName + "] 开始处理 " + request + "（耗时约 300ms）");
        try {
            Thread.sleep(300); // 模拟耗时业务：做菜、调接口、写文件...
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断：恢复中断标志（并发编程的礼貌做法）
            System.out.println("  [" + threadName + "] 处理 " + request + " 时被中断");
            return;
        }
        System.out.println("  [" + threadName + "] 处理完成 " + request);
    }
}
