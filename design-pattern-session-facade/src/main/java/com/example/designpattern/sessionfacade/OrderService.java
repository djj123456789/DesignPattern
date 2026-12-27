package com.example.designpattern.sessionfacade;

/**
 * 【会话外观】(Session Facade,J2EE 模式)——子系统服务:订单服务,负责创建订单。
 * <p>
 * 意图:作为电商下单业务中的一个独立子系统(系统中相对独立的业务模块),只负责"创建订单"一件事。
 * 角色:子系统服务(Subsystem Service),会话外观三大角色之一。
 * 类结构:被会话外观 OrderFacade 以组合(外观内部持有并调用子系统对象)方式持有;
 *         也可被客户端绕过外观直接调用(SessionFacadeDemo 的对比演示)。
 * 设计思路:每个子系统服务职责单一、独立演进;
 *         对外提供的是细粒度(动作很细、一次只做一小步)方法,
 *         客户端若直接调用需自己排顺序、自己保证一致性,容易出错。
 * 适用场景:下单、支付、库存等可独立开发部署的业务模块;
 *           对应实际开发中的订单模块/支付模块微服务。
 * <p>
 * 通俗理解:超市里的"收银台""仓库""配货部"三个部门——各管一摊事,
 *         顾客(客户端)自己去跑三个部门也能办成,但要自己排队、自己传话,累且容易漏。
 */
public class OrderService {

    /**
     * 创建订单:模拟生成一条订单记录。
     * @param product 商品名
     * @param quantity 购买数量
     * @return 新订单号
     */
    public String createOrder(String product, int quantity) {
        // 用当前毫秒数模拟订单号,仅作演示
        String orderId = "ORD" + (System.currentTimeMillis() % 100000);
        System.out.println("    订单服务:创建订单 " + orderId + "（商品:" + product + " x" + quantity + "）");
        return orderId;
    }
}
