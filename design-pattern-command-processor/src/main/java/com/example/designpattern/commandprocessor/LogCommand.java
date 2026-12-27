package com.example.designpattern.commandprocessor;

/**
 * 【命令处理器模式】(Command Processor,架构类)——日志命令:模拟"写日志"这个耗时 200ms 的具体命令
 * 角色:具体命令(Concrete Command)——LogCommand 与 EmailCommand 是两个具体命令实现。
 * 类结构:持有命令编号 no 与日志内容 content(执行所需数据全在命令里,白话:数据跟着命令走);
 *         execute() 打印开始日志、Thread.sleep(200) 模拟写日志耗时、打印完成日志。
 * 设计思路:耗时动作(模拟 I/O)放在 execute() 里;提交方 new 一个命令交给队列立即返回,
 *         200ms 的等待被转嫁给后台处理器线程——"提交方不被执行耗时拖累"由此而来。
 * 适用场景:异步日志落盘(logback 的 AsyncAppender 就是"日志命令队列 + 后台线程写盘")、
 *         异步发短信/邮件、消息生产等一切"慢操作异步化"的场景。
 * 通俗理解:后厨里的一道"凉菜单"——单子上写着菜名和做法(数据+逻辑),厨师拿到单照做即可,不用回头问点菜的人。
 */
public class LogCommand implements Command {

    /** 模拟耗时:写日志固定 200ms */
    private static final long COST_MILLIS = 200L;

    /** 命令编号:输出时区分第几个命令 */
    private final int no;

    /** 日志内容:命令自携带的数据 */
    private final String content;

    /**
     * 构造日志命令
     * @param no 命令编号(仅用于打印标识)
     * @param content 要写入的日志内容
     */
    public LogCommand(int no, String content) {
        this.no = no;
        this.content = content;
    }

    /**
     * 执行日志命令:打印开始 → 模拟 200ms 写盘 → 打印完成
     * 说明:命令只描述"做什么",不关心"哪个线程、什么时候做"——那是队列与处理器的职责。
     */
    @Override
    public void execute() {
        System.out.println(Thread.currentThread().getName() + " 开始执行日志命令#" + no
                + ":" + content + "(模拟耗时 " + COST_MILLIS + " ms)");
        try {
            Thread.sleep(COST_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 恢复中断标志(并发编程的礼貌做法),并提前结束本命令
            System.out.println(Thread.currentThread().getName() + " 日志命令#" + no + " 被中断");
            return;
        }
        System.out.println(Thread.currentThread().getName() + " 完成执行日志命令#" + no);
    }
}
