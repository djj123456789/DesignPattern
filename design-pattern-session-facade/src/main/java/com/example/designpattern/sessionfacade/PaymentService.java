package com.example.designpattern.sessionfacade;

/**
 * 【会话外观】(Session Facade,J2EE 模式)——子系统服务:支付服务,负责处理付款。
 * <p>
 * 意图:作为电商下单业务中的一个独立子系统,只负责"收钱"一件事。
 * 角色:子系统服务(Subsystem Service),会话外观三大角色之一。
 * 类结构:被会话外观 OrderFacade 以组合方式持有;
 *         也可被客户端绕过外观直接调用(SessionFacadeDemo 的对比演示)。
 * 设计思路:支付渠道、金额校验等细节封闭在本服务内;
 *         外观与客户端只需知道"付一笔钱"这一件事,不必关心钱怎么流转。
 * 适用场景:支付、结算等可独立演进的业务模块。
 * <p>
 * 通俗理解:超市收银台——只管收钱,顾客要自己挨个窗口跑时,收钱只是其中一站。
 */
public class PaymentService {

    /**
     * 处理支付:模拟从账户扣款。
     * @param amount 支付金额(元)
     * @return true 表示支付成功(演示恒成功)
     */
    public boolean pay(double amount) {
        System.out.println("    支付服务:支付 " + amount + " 元成功");
        return true;
    }
}
