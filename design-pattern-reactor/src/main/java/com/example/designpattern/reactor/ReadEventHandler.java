package com.example.designpattern.reactor;

/**
 * 【反应器模式】(Reactor，并发模式)——读取事件处理器（ReadEventHandler）：处理"数据读取"事件
 * 职责：处理 READ 类型事件——打印读取到的内容，并模拟一段读取耗时（约 200ms），
 *       让"单线程事件循环逐个处理事件"的过程肉眼可见。
 * 角色：具体处理器（ConcreteHandler）——只认 READ 这一类事件的"资料核对员"。
 * 类结构：实现 EventHandler，持有名字；handle() 打印"开始读取 → 内容 → 读取完成"三步。
 * 设计思路：处理器的业务要尽量"轻"——反应器是单线程事件循环，处理器若耗时过长，
 *         排在它后面的所有事件都得等（这正是反应器模式对处理器的一条铁律：不要阻塞事件循环，
 *         对应 Redis 官方文档"一条长命令会卡住整个服务"的告诫）。
 * 适用场景：读取网络数据包、解析消息体、处理文件 IO 结果等数据型事件。
 * 通俗理解：酒店前台的工作人员——接过客人递来的资料（READ 事件）逐页核对（打印内容）；
 *         他核对期间，后面排队的事件只能等着，所以他办得越快，整个前台转得越快。
 */
public class ReadEventHandler implements EventHandler {

    /** 模拟读取一条数据的耗时（毫秒）：让"逐个处理"的过程可见 */
    private static final long READ_MILLIS = 200L;

    /** 处理器名字：打印输出时表明是谁在处理 */
    private final String name;

    /**
     * 构造读取事件处理器
     *
     * @param name 处理器名字（用于输出）
     */
    public ReadEventHandler(String name) {
        this.name = name;
    }

    /**
     * 处理读取事件：打印读取到的数据，模拟约 200ms 读取耗时
     *
     * @param event 读取事件（数据部分为读取到的内容）
     */
    @Override
    public void handle(Event event) {
        System.out.println("    [" + name + "] 开始读取：" + event.getData());
        try {
            Thread.sleep(READ_MILLIS); // 模拟读取耗时：期间事件循环不会处理别的事件
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
        }
        System.out.println("    [" + name + "] 读取完成：" + event.getData());
    }
}
