package com.example.designpattern.commandprocessor;

/**
 * 【命令处理器模式】(Command Processor,架构类)——停机命令(毒丸哨兵):告诉处理器"队伍到此为止,收工"
 * 角色:停机哨兵(Poison Pill,白话:毒丸)——仍是 Command 接口的实现,但携带的不是业务而是"收工"信号;
 *      它是队列/处理器之间的内部协议,业务提交方永远不会 new 它。
 * 类结构:execute() 只打印一行停机提示、不做任何业务;shutdown 时由 CommandProcessor 自己入队。
 * 设计思路:队列 take 是阻塞的(白话:队列空时取命令的线程会原地等待,不空转烧 CPU),线程靠它"睡着";
 *         要唤醒并退出,要么 interrupt 打断(粗暴,可能打断正在执行的命令),
 *         要么毒丸(温和,排在队尾,天然保证前面的命令先执行完)——本模块选择毒丸,
 *         与 interrupt 式停机的对比在 CommandProcessorDemo 的注释中说明。
 * 适用场景:线程池的 shutdown 同样保证"已提交任务全部执行完再退出";Kafka 消费者靠关闭信号
 *         结束消费循环,思想一致。
 * 通俗理解:打单机打出的"打烊单"——厨师按顺序做菜,拿到打烊单就知道前面的单全做完了,洗手下班;
 *         打烊单本身不是菜,却是后厨与前台约定好的收工信号。
 */
public class ShutdownCommand implements Command {

    /**
     * 执行停机命令:打印收工提示——处理器线程看到本命令即退出消费循环
     */
    @Override
    public void execute() {
        System.out.println(Thread.currentThread().getName() + " 收到停机命令(毒丸哨兵),停止取命令,准备收工");
    }
}
