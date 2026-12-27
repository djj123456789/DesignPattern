package com.example.designpattern.businessdelegate;

/**
 * 【业务代表】(Business Delegate,J2EE 模式)——扩展业务查找服务,在原查找规则上追加 MAIL 邮件服务分支。
 * <p>
 * 类结构:该扩展查询服务在本模式中扮演"查询服务 LookupService"的扩展角色,
 * 继承 BusinessLookup 并重写 getBusinessService() 方法,
 * 与原查询服务并列存在于查询层,只被需要支持新后端的调用方使用。
 * <p>
 * 设计思路:通过继承而非修改原类来扩展服务定位规则——新增 "MAIL" 分支后,
 * 原有 EJB/JMS 分支仍委托 super 处理,BusinessLookup 原类一行未改,
 * 体现了"对扩展开放、对修改封闭"的开闭原则;
 * 真实框架中这一步等价于在容器里多注册一个服务实现。
 * <p>
 * 适用场景:业务系统需要在不改动既有代码的前提下新增一种后端服务时;
 * 对应实际框架中新增 @Service 实现并注册到 Spring 容器、由容器扩展查找范围的机制。
 * <p>
 * 通俗理解:通讯录的"增补页"——原通讯录(原查询服务)照旧用,
 * 新开的邮件部只在增补页上登记,查部门时先查增补页、查不到再翻原通讯录,
 * 老规矩一个字都不用改。
 */
public class ExtendedBusinessLookup extends BusinessLookup {

    /**
     * 根据服务类型返回对应的具体业务服务:在原查找规则之上追加 MAIL 分支,其余类型仍走原逻辑。
     * @param serviceType 服务类型("EJB"、"JMS" 或 "MAIL")
     * @return 匹配的具体业务服务实现
     */
    @Override
    public BusinessService getBusinessService(String serviceType) {
        // 新增分支:类型为 MAIL 时返回新增的邮件服务,这是本次"后端再加一种"的唯一定位改动
        if ("MAIL".equalsIgnoreCase(serviceType)) {
            return new MailService();
        }
        // 原有类型不变:其余类型全部委托父类原查找规则处理,保证老行为一字不改
        return super.getBusinessService(serviceType);
    }
}
