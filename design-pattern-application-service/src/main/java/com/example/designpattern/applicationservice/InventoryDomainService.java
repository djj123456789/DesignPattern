package com.example.designpattern.applicationservice;

import java.util.HashMap;
import java.util.Map;

/**
 * 【应用服务】(Application Service,J2EE/DDD 模式)——库存领域服务:封装库存校验与扣减的领域逻辑。
 * <p>
 * 类结构:该库存领域服务扮演"领域服务 Domain Service"角色,
 *         被应用服务 OrderApplicationService 在用例编排中调用,是库存领域规则的唯一归属地。
 * <p>
 * 设计思路:库存够不够、扣多少,这些属于业务领域知识,应集中在领域服务里;
 *         应用服务只喊一句"帮我扣 2 台",至于怎么判、怎么扣,一概不掺和,
 *         领域规则变了(如改为可透支)只改本类,应用服务编排代码不动。
 * <p>
 * 适用场景:库存、风控、定价等承载业务规则的领域逻辑;
 *         对照 DDD(领域驱动设计)中的领域服务,以及 Spring 项目中注入到 @Service 里的仓储类。
 * <p>
 * 通俗理解:仓库管理员——经理(应用服务)只交代"出库 2 台显示器",
 *         货够不够、怎么登记,都是管理员(领域服务)的专业活。
 */
public class InventoryDomainService {

    /** 库存表:商品名 → 剩余库存(演示用内存表,真实项目里是数据库) */
    private final Map<String, Integer> stockTable = new HashMap<String, Integer>();

    /**
     * 构造库存领域服务:预置演示用初始库存。
     */
    public InventoryDomainService() {
        stockTable.put("机械键盘", 10);
        stockTable.put("显示器", 2);
        stockTable.put("鼠标", 50);
    }

    /**
     * 校验并扣减库存:库存不足时拒绝且不扣减,库存足够时扣除相应数量。
     * 职责:这是领域规则——"库存不足不能卖",规则代码只此一份。
     * @param itemName 商品名称
     * @param quantity 需要扣减的数量(必须为正)
     * @return 扣减是否成功(库存不足返回 false)
     */
    public boolean checkAndDeduct(String itemName, int quantity) {
        Integer stock = stockTable.get(itemName);
        if (stock == null || stock < quantity) {
            int current = (stock == null) ? 0 : stock;
            System.out.println("  [库存领域服务] 商品[" + itemName + "] 当前库存 " + current + ",不足 " + quantity + ",拒绝扣减");
            return false;
        }
        stockTable.put(itemName, stock - quantity);
        System.out.println("  [库存领域服务] 商品[" + itemName + "] 扣减 " + quantity + ",剩余库存 " + (stock - quantity));
        return true;
    }

    /**
     * 回补库存:取消订单时把数量退回(取消用例的领域操作)。
     * @param itemName 商品名称
     * @param quantity 回补数量
     */
    public void restore(String itemName, int quantity) {
        Integer stock = stockTable.get(itemName);
        int current = (stock == null) ? 0 : stock;
        stockTable.put(itemName, current + quantity);
        System.out.println("  [库存领域服务] 商品[" + itemName + "] 回补 " + quantity + ",当前库存 " + stockTable.get(itemName));
    }

    /**
     * 查询当前库存:供演示打印库存变化。
     * @param itemName 商品名称
     * @return 剩余库存数,商品不存在时为 0
     */
    public int currentStock(String itemName) {
        Integer stock = stockTable.get(itemName);
        return stock == null ? 0 : stock;
    }
}
