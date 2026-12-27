package com.example.designpattern.chainofresponsibility;

/**
 * 【责任链模式】（Chain of Responsibility，行为型）——具体处理者：总经理
 * 角色：具体处理者（Concrete Handler），链尾的"兜底"节点。
 * 类结构：继承抽象处理者 Handler；由 Handler.setNext(...) 挂到链尾，本示例中
 *         没有后继节点（next 恒为 null），也不再把请求转交给任何人。
 * 设计思路：责任链必须有一个"最终兜底"的处理者，保证任何请求都不会掉出链外
 *         而无人处理；本类完全忽略权限判断、一律审批，向调用方承诺"请求进入
 *         链条后必然有结果"，这是链式结构可靠性的关键保障。
 * 适用场景：作为链的最后一个节点承接所有剩余请求（如最高审批人、默认/兜底
 *         处理器、异常日志的最终记录者）。
 * 通俗理解：本类就是审批链尽头的"总经理"——请假条一路传到他这里必然被批，
 *         他从不把请求再往外传（next 恒为空）。就像公司规定"任何假条必须有
 *         最终结论"，总经理这一环保证链条有始有终，任何请求都不会"掉链子"。
 */
public class GeneralManagerHandler extends Handler {

    /**
     * 处理请假请求：作为链尾节点兜底审批，不再向下传递。
     *
     * @param days 请假天数
     */
    @Override
    public void handleRequest(int days) {
        // 兜底：到达链尾，不再传递，直接处理
        System.out.println("总经理审批通过：" + days + " 天请假（兜底处理）");
    }
}
