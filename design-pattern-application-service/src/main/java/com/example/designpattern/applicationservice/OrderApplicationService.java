package com.example.designpattern.applicationservice;

/**
 * 【应用服务】(Application Service,J2EE/DDD 模式)——订单应用服务:一个用例一个方法,负责事务边界与用例编排。
 * <p>
 * 类结构:该订单应用服务扮演"应用服务 Application Service"角色,
 *         依赖两个领域服务(库存、支付),由客户端直接调用 placeOrder / cancelOrder 两个用例方法。
 * <p>
 * 设计思路:应用服务是"薄薄一层流程编排"——只决定步骤顺序(校验→扣库存→收款→下单)
 *         与事务边界(何时提交、何时回滚),不写任何领域算法(库存够不够、满减怎么算都在领域服务里);
 *         一个用例对应一个方法,方法名即业务意图,调用方无需了解内部步骤。
 * <p>
 * 适用场景:下单、注册、转账等需要跨多个领域服务协作的业务用例;
 *         对照 Spring 中标注 @Service + @Transactional 的应用服务层(事务边界正是 @Transactional 的职责)。
 * <p>
 * 通俗理解:餐厅值班经理——顾客点"下单"(用例),经理只负责指挥:
 *         "后厨看库存→收银算账收款→开小票",具体切菜算钱都是后厨(领域服务)的专业活。
 */
public class OrderApplicationService {

    /** 库存领域服务:用例编排第 2 步调用 */
    private final InventoryDomainService inventoryDomainService;

    /** 支付领域服务:用例编排第 3 步调用 */
    private final PaymentDomainService paymentDomainService;

    /** 订单序号:模拟数据库自增主键 */
    private int orderSeq = 0;

    /**
     * 构造订单应用服务:领域服务由外部传入(依赖注入思想:谁需要依赖,由外部递进来而不是自己 new)。
     * @param inventoryDomainService 库存领域服务
     * @param paymentDomainService 支付领域服务
     */
    public OrderApplicationService(InventoryDomainService inventoryDomainService, PaymentDomainService paymentDomainService) {
        this.inventoryDomainService = inventoryDomainService;
        this.paymentDomainService = paymentDomainService;
    }

    /**
     * 用例一:下单(placeOrder)——事务边界 + 四步编排:校验→扣库存→收款→下单。
     * 职责:只编排流程与把控事务,不写任何领域算法;领域规则由领域服务各自执行。
     * @param itemName 商品名称
     * @param quantity 购买数量
     * @param unitPrice 商品单价(元)
     * @param customer 下单客户
     * @return 下单成功的订单对象;任一步失败(事务回滚)时返回 null
     */
    public Order placeOrder(String itemName, int quantity, double unitPrice, String customer) {
        System.out.println("[应用服务] 用例[下单]开始,事务开始(begin)——事务边界由应用服务把控");
        try {
            // 编排第 1 步:参数校验(通用校验,不涉及领域规则)
            if (quantity <= 0) {
                throw new IllegalArgumentException("购买数量必须为正");
            }
            // 编排第 2 步:扣库存——"怎么判库存够不够"是领域服务的事,应用服务只调用
            boolean deducted = inventoryDomainService.checkAndDeduct(itemName, quantity);
            if (!deducted) {
                System.out.println("[应用服务] 库存不足,用例失败,事务回滚(rollback)");
                return null;
            }
            // 编排第 3 步:收款——"满减怎么算"是领域服务的事,应用服务只调用
            double payable = paymentDomainService.calculateAmount(quantity, unitPrice);
            paymentDomainService.charge(customer, payable);
            // 编排第 4 步:生成订单并置为已支付
            Order order = new Order("SO-" + (++orderSeq), itemName, quantity, unitPrice, customer);
            order.setStatus("已支付");
            System.out.println("[应用服务] 下单成功,事务提交(commit),订单 " + order.getOrderNo() + " 已生成");
            return order;
        } catch (IllegalArgumentException e) {
            System.out.println("[应用服务] 参数校验失败:" + e.getMessage() + ",事务回滚(rollback)");
            return null;
        }
    }

    /**
     * 用例二:取消订单(cancelOrder)——第二个用例方法,体现"一个用例一个方法"。
     * 职责:编排取消流程(回补库存→退款→改状态),同样不写领域算法。
     * @param order 要取消的订单
     */
    public void cancelOrder(Order order) {
        System.out.println("[应用服务] 用例[取消订单]开始,事务开始(begin)");
        // 取消编排第 1 步:回补库存(领域规则在领域服务里)
        inventoryDomainService.restore(order.getItemName(), order.getQuantity());
        // 取消编排第 2 步:退款(金额计算规则复用支付领域服务)
        double payable = paymentDomainService.calculateAmount(order.getQuantity(), order.getUnitPrice());
        paymentDomainService.refund(order.getCustomer(), payable);
        // 取消编排第 3 步:更新订单状态
        order.setStatus("已取消");
        System.out.println("[应用服务] 订单 " + order.getOrderNo() + " 已取消,事务提交(commit)");
    }
}
