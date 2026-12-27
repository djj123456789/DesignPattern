package com.example.designpattern.guardedsuspension;

/**
 * 【保护性暂挂模式】(Guarded Suspension，并发模式)——请求（Request）：队列中流转的数据对象
 * 职责：封装一条待处理的数据（编号 + 内容），作为"放数据线程"与"取数据线程"之间传递的货物。
 * 角色：数据载体（Request）——模式中唯一的"货物"角色，自身没有任何同步逻辑，
 *      线程同步完全由 RequestQueue（条件变量容器）负责。
 * 类结构：Request 只有两个 final 字段（编号、内容）与对应 getter，创建后内容不再变化
 *         （不可变对象，白话：造好之后改不了的东西），多线程间共享天然安全。
 * 设计思路：把"数据"与"同步"分离——数据类保持简单，等待/通知逻辑全部收敛到 RequestQueue，
 *         这样 RequestQueue 可以被任意类型的"货物"复用（换一种请求只需新建一个数据类）。
 * 适用场景：任何"一方生产数据、一方消费数据"的中间传递物，如日志记录、订单消息、网络包等。
 * 通俗理解：餐厅的点菜单——服务员（放数据线程）写一张单子放进台面，厨师（取数据线程）拿走做菜；
 *         单子本身只是信息载体，排队、等单由"台面"（RequestQueue）管。
 */
public class Request {

    /** 请求编号：按提交顺序递增，输出时一眼看清谁先谁后；负数表示终止哨兵 */
    private final int id;

    /** 请求内容：模拟一条业务数据（如用户名） */
    private final String content;

    /**
     * 构造一条请求
     *
     * @param id      请求编号（负数表示终止哨兵）
     * @param content 请求内容
     */
    public Request(int id, String content) {
        this.id = id;
        this.content = content;
    }

    /**
     * 取请求编号
     *
     * @return 请求编号
     */
    public int getId() {
        return id;
    }

    /**
     * 取请求内容
     *
     * @return 请求内容
     */
    public String getContent() {
        return content;
    }

    /**
     * 转为可读字符串，便于输出观察
     *
     * @return 形如"请求#3(内容)"的字符串
     */
    @Override
    public String toString() {
        return "请求#" + id + "(" + content + ")";
    }
}
