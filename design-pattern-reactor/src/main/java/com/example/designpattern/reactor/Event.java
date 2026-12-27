package com.example.designpattern.reactor;

/**
 * 【反应器模式】(Reactor，并发模式)——事件（Event）：事件循环要分发处理的一条消息
 * 职责：封装一条待处理的事件——由"事件类型"（type）和"事件数据"（data）两部分组成，
 *       在事件队列（BlockingQueue）中传递，供反应器按类型分发给对应的处理器。
 * 角色：事件（Event）——模式中的"信件"：投递方把信件投入队列，反应器取出信件、
 *       按信封上的类型找到对应的"收件人"（处理器）。
 * 类结构：两个 final 字段（类型、数据）与 getter，创建后不可变，多线程共享天然安全；
 *         类上集中定义三种事件类型常量（CONNECT 接入 / READ 读取 / EXIT 退出），
 *         类型用 String 表示——直观、灵活，是模式最简形式的做法。
 * 设计思路：事件 = 类型 + 数据。类型是"信封"（决定交给谁处理），数据是"信纸"
 *         （处理时用到的内容）；两者打包成一个不可变对象后，队列里传递的永远是完整信息，
 *         处理器无需回头问投递方，投递方也无需关心处理器。
 * 适用场景：网络框架的连接建立/数据可读事件、GUI 的点击/键盘事件、游戏引擎的帧事件等。
 * 通俗理解：酒店前台收到的"服务请求单"——单子上写着"类型：入住登记，数据：客人张三"，
 *         前台按单子类型把活分给对应的服务员；本类就是这张请求单本身。
 */
public class Event {

    /** 事件类型常量：连接接入（有客人来到前台） */
    public static final String TYPE_CONNECT = "CONNECT";

    /** 事件类型常量：数据读取（有客人递来资料） */
    public static final String TYPE_READ = "READ";

    /** 事件类型常量：退出事件（前台打烊，事件循环收到后停机） */
    public static final String TYPE_EXIT = "EXIT";

    /** 事件类型：决定这条事件交给哪个处理器 */
    private final String type;

    /** 事件数据：处理这条事件时用到的内容 */
    private final String data;

    /**
     * 构造一条事件
     *
     * @param type 事件类型（如 TYPE_CONNECT / TYPE_READ / TYPE_EXIT）
     * @param data 事件数据（如"连接1001-客人张三"）
     */
    public Event(String type, String data) {
        this.type = type;
        this.data = data;
    }

    /**
     * 取事件类型
     *
     * @return 事件类型
     */
    public String getType() {
        return type;
    }

    /**
     * 取事件数据
     *
     * @return 事件数据
     */
    public String getData() {
        return data;
    }

    /**
     * 转为可读字符串，便于输出观察
     *
     * @return 形如"事件[CONNECT](连接1001-客人张三)"的字符串
     */
    @Override
    public String toString() {
        return "事件[" + type + "](" + data + ")";
    }
}
