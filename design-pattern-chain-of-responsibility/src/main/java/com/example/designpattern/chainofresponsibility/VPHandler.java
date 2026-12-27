package com.example.designpattern.chainofresponsibility;

/**
 * 【责任链模式】（Chain of Responsibility，行为型）——具体处理者：副总裁
 * 职责：承接总监无法审批的请假请求，15 天以内的请假直接审批，超过则转交总经理。
 * 角色：具体处理者（Concrete Handler），本示例中作为链上新插入的中间节点。
 * 类结构：继承抽象处理者 Handler；通过 Handler.setNext(...) 挂接到链上（本示例中
 *         前驱是总监 DirectorHandler、后继是总经理 GeneralManagerHandler），与前驱/
 *         后继之间只通过抽象类型 Handler 交互，互不感知对方具体类型。
 * 设计思路：本类是"后加入"的节点，专门用来演示责任链对扩展的开放性——业务上
 *         新增"副总裁"这一审批层级时，无需改动经理/总监/总经理任何一行代码，
 *         只需新建本类并在组装链时把它插入到总监与总经理之间，链条即升级为
 *         四级审批。这正是开闭原则的体现：对扩展开放（新增节点类）、对修改
 *         关闭（既有节点类纹丝不动）。
 * 适用场景：组织架构或审批层级发生调整、需要在既有链的任意位置插入新处理者时；
 *         与总监节点互为参照，说明链上节点越多、每个节点职责越单一、权限粒度
 *         可以切得越细。
 * 通俗理解：本类就是审批链上新提拔的"副总裁"——经理、总监批不了的大假（超过
 *         7 天）由他把关，15 天以内当场批掉，再往上还有总经理兜底。最有意思的
 *         是：他"半路插队"进链条时，经理和总监根本不知道多了这么一号人——链上
 *         其他人马照跑、代码照旧，新增一个节点就像给项链多串一颗珠子，这就是
 *         责任链"灵活增减节点"的本事。
 */
public class VPHandler extends Handler {

    /** 副总裁的审批上限：15 天 */
    private static final int MAX_DAYS = 15;

    /**
     * 处理请假请求：天数在权限内则直接审批，否则转交下一个处理者（总经理）。
     *
     * @param days 请假天数
     */
    @Override
    public void handleRequest(int days) {
        if (days <= MAX_DAYS) {
            // 在自己权限范围内，处理请求并终止传递
            System.out.println("副总裁审批通过：" + days + " 天请假");
        } else if (next != null) {
            // 超出权限，沿链转交下一个处理者
            System.out.println("副总裁无权审批 " + days + " 天，转交上级……");
            // 接力棒继续往下传：副总裁同样只认识抽象类型 next，不知道下一环
            // 具体是谁——将来若再插入"总裁"节点，本类代码依然一个字都不用改
            next.handleRequest(days);
        }
    }
}
