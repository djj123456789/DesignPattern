package com.example.designpattern.chainofresponsibility;

/**
 * 【责任链模式】（Chain of Responsibility，行为型）——具体处理者：总监
 * 角色：具体处理者（Concrete Handler），链上的中间节点。
 * 类结构：继承抽象处理者 Handler；由 Handler.setNext(...) 挂接到链上（本示例中
 *         前驱是经理 ManagerHandler、后继是总经理 GeneralManagerHandler），
 *         与前驱/后继之间只通过抽象类型 Handler 交互，互不感知对方具体类型。
 * 设计思路：中间节点体现责任链"各司其职、逐级上报"的协作方式——请求在经理处
 *         未被处理时自动流转到本节点，本节点处理不了再继续后传；链的走向可以在
 *         组装阶段灵活调整（如绕过总监直达总经理），而无需修改任何节点代码。
 * 适用场景：处于审批层级中段、需要同时承接"上级转来的请求"和"继续向上转交"
 *         的角色；当权限边界需要随时调整（如 7 天改为 5 天）时，只需改动本类
 *         常量，不影响链上其他节点。
 * 通俗理解：本类就是审批链上的"总监"这一环——经理批不了的假条递到他桌上，
 *         7 天以内的他直接批；再大的假他也做不了主，就照例签个字继续往上传
 *         给总经理。注意他对"上一环是谁、下一环是谁"完全无感，只是守着 next
 *         这根接力棒——无论链怎么重组，他这一环的代码一个字都不用改。
 */
public class DirectorHandler extends Handler {

    /** 总监的审批上限：7 天 */
    private static final int MAX_DAYS = 7;

    /**
     * 处理请假请求：天数在权限内则直接审批，否则转交下一个处理者。
     *
     * @param days 请假天数
     */
    @Override
    public void handleRequest(int days) {
        if (days <= MAX_DAYS) {
            // 在自己权限范围内，处理请求并终止传递
            System.out.println("总监审批通过：" + days + " 天请假");
        } else if (next != null) {
            // 超出权限，沿链转交下一个处理者
            System.out.println("总监无权审批 " + days + " 天，转交上级……");
            // 接力棒继续往下传：总监只需知道"交给 next"，不必知道 next 是谁，
            // 因此把链条重组为"经理→总经理"（绕过总监）也完全不用改动本类代码
            next.handleRequest(days);
        }
    }
}
