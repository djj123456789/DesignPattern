package com.example.designpattern.applicationservice;

/**
 * 【应用服务】(Application Service,J2EE/DDD 模式)模式演示:薄薄一层流程编排,领域逻辑留在领域服务。
 * <p>
 * 类结构:本演示类作为程序入口(客户端 Client 角色),先装配两个领域服务并注入应用服务,
 *         再依次调用 下单(成功)、下单(库存不足)、取消订单 三个用例。
 * <p>
 * 设计思路:用一个成功用例演示 校验→扣库存→收款→下单 的完整编排与事务提交;
 *         再用一个失败用例演示事务回滚;取消订单用例演示"一个用例一个方法";
 *         最后以反例对比说明应用服务掺领域算法的坏处。
 * <p>
 * 适用场景:对照 Spring 中 @Service + @Transactional 的应用服务层(事务边界与流程编排)。
 * <p>
 * 通俗理解:餐厅点餐——经理(应用服务)指挥 后厨(库存领域服务)与收银(支付领域服务)各司其职,
 *         自己只走流程;要是经理既切菜又算账,店里就乱套了(应用服务掺领域逻辑的坏处)。
 * <p>
 * 运行方式:java com.example.designpattern.applicationservice.ApplicationServiceDemo
 */
public class ApplicationServiceDemo {

    /**
     * 程序入口:演示应用服务的用例编排、事务边界与领域服务分工。
     * @param args 命令行参数(本演示未使用)
     */
    public static void main(String[] args) {
        System.out.println("========== 应用服务（Application Service）演示 ==========");

        // 1. 装配:先建领域服务,再注入应用服务
        //    演示特征:应用服务依赖领域服务(依赖注入),自身不 new 任何领域对象
        System.out.println("--- 1. 装配应用服务与领域服务 ---");
        InventoryDomainService inventoryDomainService = new InventoryDomainService();
        PaymentDomainService paymentDomainService = new PaymentDomainService();
        OrderApplicationService applicationService = new OrderApplicationService(inventoryDomainService, paymentDomainService);

        // 2. 用例一:下单成功
        //    演示特征:应用服务按 校验→扣库存→收款→下单 四步编排,一步一打印;
        //    满减计算在支付领域服务、库存规则在库存领域服务——应用服务一行领域算法都没写
        System.out.println("--- 2. 用例一:下单(成功,触发满减) ---");
        Order order1 = applicationService.placeOrder("机械键盘", 2, 599.0, "张三");
        System.out.println("  [客户端] 拿到订单:" + order1);

        // 3. 用例二:下单(库存不足)
        //    演示特征:领域服务拒绝扣减→应用服务事务回滚,演示应用服务把控事务边界;
        //    同一个 placeOrder 方法,成功/失败两条路径
        System.out.println("--- 3. 用例二:下单(库存不足,事务回滚) ---");
        Order order2 = applicationService.placeOrder("显示器", 5, 899.0, "李四");
        System.out.println("  [客户端] 下单结果:" + (order2 == null ? "失败(返回 null)" : order2));

        // 4. 用例三:取消订单
        //    演示特征:"一个用例一个方法"——取消是独立的用例方法(cancelOrder),
        //    回补库存+退款+改状态 自成一条编排链,与下单方法互不干扰
        System.out.println("--- 4. 用例三:取消订单 ---");
        applicationService.cancelOrder(order1);
        System.out.println("  [客户端] 订单状态:" + order1.getStatus() + ",当前键盘库存:" + inventoryDomainService.currentStock("机械键盘"));

        // 5. 反例对比:应用服务掺领域算法会怎样
        //    演示特征辨析:应用服务应=薄薄一层流程编排;若把满减/库存规则写进应用服务,
        //    另一个用例也要这些规则时就得复制算法,规则变更要改遍所有用例方法
        System.out.println("--- 5. 反例:应用服务里掺领域算法会怎样 ---");
        System.out.println("  若把 满减计算/库存判断 写进 placeOrder:");
        System.out.println("  1) cancelOrder 退款时还要再复制一遍满减算法,重复且易不一致;");
        System.out.println("  2) 满减门槛变更(如满 2000 减 300)要翻遍每个用例方法逐处修改;");
        System.out.println("  3) 应用服务变胖,流程编排与领域规则混杂,难读难测。");
        System.out.println("  框架对照:Spring 中 @Service + @Transactional 正是把 事务边界 交给应用服务层,领域逻辑留在领域服务/领域对象。");

        System.out.println("==================================================");
    }
}
