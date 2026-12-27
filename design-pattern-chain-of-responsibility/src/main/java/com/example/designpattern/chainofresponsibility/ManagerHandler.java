package com.example.designpattern.chainofresponsibility;

/**
 * 【责任链模式】（Chain of Responsibility，行为型）——具体处理者：经理
 * 角色：具体处理者（Concrete Handler），链上的第一个节点。
 * 类结构：继承（子类自动获得父类已有的能力）抽象处理者 Handler；由
 *         Handler.setNext(...) 挂接到链上（本示例中其后继是总监 DirectorHandler），
 *         请求由链头调用方传入 handleRequest，超出权限时调用父类字段 next
 *         把请求转交给后继处理者。
 * 设计思路：把"审批权限"封装在每个节点内部，节点只关心自己能否处理；客户端
 *         不用写"如果经理不能批就找总监、再找总经理"的分支逻辑，链条自动完成
 *         逐级传递，符合开闭原则——新增审批层级只需新加一个节点类。
 * 适用场景：权限粒度固定、需要逐级上报的审批流；作为链的入口节点，先拦截小
 *         额/低风险请求，避免无谓的层层传递。
 * 通俗理解：本类就是审批链上的"经理"这一环——请假条先递到他手里（链头），
 *         3 天以内的小假他当场批掉；超过权限他就签个"转上级"的字，把纸条
 *         原封不动递给下一环（总监）。他只管自己的审批标准和"下一个找谁"，
 *         至于总监怎么批、后面还有几环，他一概不关心。
 */
public class ManagerHandler extends Handler {

    /** 经理的审批上限：3 天 */
    private static final int MAX_DAYS = 3;

    /**
     * 处理请假请求：天数在权限内则直接审批，否则转交下一个处理者。
     *
     * @param days 请假天数
     */
    @Override
    public void handleRequest(int days) {
        if (days <= MAX_DAYS) {
            // 在自己权限范围内，处理请求并终止传递
            System.out.println("经理审批通过：" + days + " 天请假");
        } else if (next != null) {
            // 超出权限，沿链转交下一个处理者
            System.out.println("经理无权审批 " + days + " 天，转交上级……");
            // 关键一行：next 是抽象类型引用，这里调用时本节点不知道下一环到底
            // 是谁、怎么批——"只认接力棒、不认接棒人"正是责任链解耦的关键
            next.handleRequest(days);
        }
    }
}
