package com.example.designpattern.sessionfacade;

/**
 * 【会话外观】(Session Facade,J2EE 模式)——子系统服务:库存服务,负责扣减库存。
 * <p>
 * 意图:作为电商下单业务中的一个独立子系统,只负责"扣库存"一件事。
 * 角色:子系统服务(Subsystem Service),会话外观三大角色之一。
 * 类结构:被会话外观 OrderFacade 以组合方式持有;
 *         也可被客户端绕过外观直接调用(SessionFacadeDemo 的对比演示)。
 * 设计思路:库存校验、扣减、防超卖等细节封闭在本服务内;
 *         外观与客户端只需知道"扣一批库存"这一件事。
 * 适用场景:库存、仓储等可独立演进的业务模块。
 * <p>
 * 通俗理解:超市仓库——只管货架上少了什么、少几件,
 *         顾客自己跑流程时,扣库存只是整条链路上的一环。
 */
public class InventoryService {

    /**
     * 扣减库存:模拟把商品库存减掉对应数量。
     * @param product 商品名
     * @param quantity 扣减数量
     * @return true 表示库存足够并扣减成功(演示恒成功)
     */
    public boolean deductStock(String product, int quantity) {
        System.out.println("    库存服务:扣减 [" + product + "] 库存 " + quantity + " 件");
        return true;
    }
}
