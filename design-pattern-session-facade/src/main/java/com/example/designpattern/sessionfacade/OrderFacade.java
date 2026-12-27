package com.example.designpattern.sessionfacade;

/**
 * 【会话外观】(Session Facade,J2EE 模式)——会话外观:下单统一入口,编排三个子系统完成下单流程。
 * <p>
 * 意图:为客户端提供一个粗粒度(动作很大、一次办完一件事)的统一入口,
 *      隐藏子系统细节、降低耦合、减少网络往返、统一事务边界。
 * 角色:会话外观(Session Facade),会话外观三大角色之一。
 * 类结构:以组合方式持有 OrderService/PaymentService/InventoryService 三个子系统服务,
 *         placeOrder(...) 按"扣库存→支付→下单"固定顺序编排它们;
 *         被 Client 与 SessionFacadeDemo 调用。
 * 设计思路:客户端一行 placeOrder 即可完成原本需要三行且顺序敏感的操作;
 *         业务编排逻辑(先做什么后做什么)从客户端收敛到外观内部,
 *         子系统实现变化时只需改外观,客户端无感知;
 *         若流程需纳入事务(要么全成功、要么全回滚),边界统一画在外观方法上,易于控制。
 * 适用场景:电商下单、银行转账、注册登录等"多子系统协作"的业务流程。
 * EJB 对照:EJB 的 Session Bean(会话 Bean,负责业务逻辑的企业级组件)常以会话外观
 *           暴露粗粒度接口给远程客户端,减少分布式调用的网络往返次数。
 * Spring 对照:Spring 的 @Service 聚合层(业务层里负责串起多个服务/仓库的类)就是同样的思想。
 * <p>
 * 通俗理解:酒店的一站式婚礼管家——你只说一句"帮我办婚礼"(placeOrder),
 *         管家(外观)自己按顺序跑花店、酒店、车队(子系统);
 *         你自己挨个跑(直接调用子系统)也能办成,但要自己记顺序、自己对接,还容易出错。
 */
public class OrderFacade {

    /** 子系统:订单服务(组合:外观把子系统对象"装"进自己内部持有,而非继承它们) */
    private final OrderService orderService = new OrderService();

    /** 子系统:支付服务 */
    private final PaymentService paymentService = new PaymentService();

    /** 子系统:库存服务 */
    private final InventoryService inventoryService = new InventoryService();

    /**
     * 下单统一入口:按"扣库存→支付→下单"固定顺序编排三个子系统。
     * 为什么固定顺序:跨子系统的业务流程必须有统一编排者,顺序出错(如先下单后才发现没库存)
     * 会产生脏数据;编排收敛在外观内部后,客户端不可能再排错。
     * @param product 商品名
     * @param quantity 购买数量
     * @param amount 支付金额(元)
     * @return 下单成功的订单号
     */
    public String placeOrder(String product, int quantity, double amount) {
        System.out.println("  [外观] 收到下单请求,开始按固定顺序编排三个子系统...");
        inventoryService.deductStock(product, quantity);   // 第 1 步:先扣库存,避免超卖
        paymentService.pay(amount);                        // 第 2 步:再支付,库存已锁定才收钱
        return orderService.createOrder(product, quantity); // 第 3 步:最后创建订单,交易落库
    }
}
