package com.example.designpattern.commandprocessor;

/**
 * 【命令处理器模式】(Command Processor,架构类)——邮件命令:模拟"发邮件"这个耗时 300ms 的具体命令
 * 角色:具体命令(Concrete Command)——与 LogCommand 并列的第二个具体命令,耗时不同便于观察排队与并发。
 * 类结构:持有命令编号 no 与邮件内容 content;execute() 打印开始、Thread.sleep(300) 模拟发邮件耗时、打印完成。
 * 设计思路:两个具体命令耗时一短一长(200ms vs 300ms),单线程消费时能清晰看到先进先出的排队顺序,
 *         多线程消费时能清晰看到"谁先做完谁先出"的交错效果——耗时不齐正是观察顺序问题的关键。
 * 适用场景:邮件、短信、推送等"慢 I/O 操作命令化"的场景;真实框架里对应 MQ 消息(生产者投递,消费者执行)。
 * 通俗理解:后厨里的一道"热菜单"——比凉菜单(日志命令)多炒一会儿(300ms),
 *         两个厨师(双线程)同时开工时,先出锅的不一定是先下单的那道。
 */
public class EmailCommand implements Command {

    /** 模拟耗时:发邮件固定 300ms(比日志命令长,便于观察顺序与并发) */
    private static final long COST_MILLIS = 300L;

    /** 命令编号:输出时区分第几个命令 */
    private final int no;

    /** 邮件内容:命令自携带的数据 */
    private final String content;

    /**
     * 构造邮件命令
     * @param no 命令编号(仅用于打印标识)
     * @param content 要发送的邮件内容
     */
    public EmailCommand(int no, String content) {
        this.no = no;
        this.content = content;
    }

    /**
     * 执行邮件命令:打印开始 → 模拟 300ms 发送 → 打印完成
     * 说明:命令只描述"做什么",不关心"哪个线程、什么时候做"——那是队列与处理器的职责。
     */
    @Override
    public void execute() {
        System.out.println(Thread.currentThread().getName() + " 开始执行邮件命令#" + no
                + ":" + content + "(模拟耗时 " + COST_MILLIS + " ms)");
        try {
            Thread.sleep(COST_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 恢复中断标志(并发编程的礼貌做法),并提前结束本命令
            System.out.println(Thread.currentThread().getName() + " 邮件命令#" + no + " 被中断");
            return;
        }
        System.out.println(Thread.currentThread().getName() + " 完成执行邮件命令#" + no);
    }
}
