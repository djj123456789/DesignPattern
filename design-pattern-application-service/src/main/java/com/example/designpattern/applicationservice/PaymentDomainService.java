package com.example.designpattern.applicationservice;

/**
 * 【应用服务】(Application Service,J2EE/DDD 模式)——支付领域服务:封装收款金额计算与扣款/退款的领域逻辑。
 * <p>
 * 类结构:该支付领域服务扮演"领域服务 Domain Service"角色,
 *         与库存领域服务并列,被应用服务 OrderApplicationService 在用例编排中调用。
 * <p>
 * 设计思路:满减怎么算、钱怎么扣,属于支付领域知识,集中在领域服务里;
 *         应用服务不写计算公式,只负责"先叫库存、再叫支付"的顺序;
 *         满减规则变更(如满 2000 减 300)只改本类常量,所有用例自动生效。
 * <p>
 * 适用场景:定价、满减、风控、积分等承载业务规则的领域逻辑;
 *         对照 DDD 领域服务,以及 Spring 项目中对接支付网关的服务类。
 * <p>
 * 通俗理解:收银员——满 1000 减 100 的算法装在收银员(领域服务)脑子里,
 *         经理(应用服务)只喊"收钱",至于优惠怎么算,收银员自有章程。
 */
public class PaymentDomainService {

    /** 满减门槛金额(元):满 1000 减 100,领域规则常量 */
    private static final double DISCOUNT_THRESHOLD = 1000.0;

    /** 满减优惠金额(元) */
    private static final double DISCOUNT_AMOUNT = 100.0;

    /**
     * 计算应收金额:单价×数量,满 1000 元减 100 元。
     * 职责:这是领域规则——"满减怎么算"只此一份,应用服务不写计算公式。
     * @param quantity 购买数量
     * @param unitPrice 商品单价(元)
     * @return 应收金额(元)
     */
    public double calculateAmount(int quantity, double unitPrice) {
        double rawAmount = quantity * unitPrice;
        if (rawAmount >= DISCOUNT_THRESHOLD) {
            double payable = rawAmount - DISCOUNT_AMOUNT;
            System.out.println("  [支付领域服务] 原价 " + rawAmount + " 元,满 " + DISCOUNT_THRESHOLD + " 减 " + DISCOUNT_AMOUNT + ",应收 " + payable + " 元");
            return payable;
        }
        System.out.println("  [支付领域服务] 原价 " + rawAmount + " 元,未达满减门槛,应收 " + rawAmount + " 元");
        return rawAmount;
    }

    /**
     * 执行扣款:模拟从客户账户划走金额(真实项目里对接支付网关)。
     * @param customer 客户名
     * @param amount 扣款金额(元)
     * @return 扣款是否成功(演示中恒为 true)
     */
    public boolean charge(String customer, double amount) {
        System.out.println("  [支付领域服务] 从客户[" + customer + "] 账户扣款 " + String.format("%.2f", amount) + " 元(模拟调用支付网关)");
        return true;
    }

    /**
     * 执行退款:取消订单时把钱退回客户账户。
     * @param customer 客户名
     * @param amount 退款金额(元)
     */
    public void refund(String customer, double amount) {
        System.out.println("  [支付领域服务] 向客户[" + customer + "] 账户退款 " + String.format("%.2f", amount) + " 元(模拟)");
    }
}
