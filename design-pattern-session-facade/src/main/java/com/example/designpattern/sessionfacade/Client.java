package com.example.designpattern.sessionfacade;

/**
 * 【会话外观】(Session Facade,J2EE 模式)——客户端:只依赖会话外观,一行调用完成整个下单流程。
 * <p>
 * 意图:演示外观模式给客户端带来的收益——调用极简、零编排负担。
 * 角色:客户端(Client),会话外观三大角色之一。
 * 类结构:只持有 OrderFacade(不持有任何子系统服务),buy(...) 内仅一行 placeOrder;
 *         被 SessionFacadeDemo 的 main 调用。
 * 设计思路:客户端对子系统一无所知:不知道有几个子系统、不知道调用顺序,
 *         只知道"想买东西就找外观"——这是"降低客户端与子系统耦合度"的直接体现;
 *         客户端与外观之间只有一个依赖点,外观内部如何重构都不影响客户端。
 * 适用场景:表示层(界面/接口层)代码调用后端复杂业务逻辑的通用写法。
 * <p>
 * 通俗理解:只会按一个按钮的顾客——把"办婚礼"整件事委托给管家,
 *         顾客连花店酒店在哪都不用知道,按下按钮,婚礼办完。
 */
public class Client {

    /** 会话外观:客户端唯一依赖的对象(依赖从 3 个类收敛为 1 个类) */
    private final OrderFacade facade = new OrderFacade();

    /**
     * 买东西:一行 placeOrder 完成"扣库存→支付→下单"全部流程。
     * @param product 商品名
     * @param quantity 购买数量
     * @param amount 支付金额(元)
     * @return 订单号
     */
    public String buy(String product, int quantity, double amount) {
        return facade.placeOrder(product, quantity, amount);   // 一行完成全流程,这就是外观的价值
    }
}
