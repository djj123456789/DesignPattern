package com.example.designpattern.businessdelegate;

/**
 * 【业务代表】(Business Delegate,J2EE 模式)——MAIL 邮件业务服务,具体承担邮件方式的后端业务处理。
 * <p>
 * 类结构:该实现类在本模式中扮演"业务服务 BusinessService"的又一种具体实现角色,
 * 与 EjbService、JmsService 并列实现 BusinessService 接口,
 * 由扩展的查询服务 ExtendedBusinessLookup 在客户端选择 "MAIL" 类型时创建并返回,
 * 供业务代表或客户端调用,处于业务代表之下、真实邮件服务之上的最底层。
 * <p>
 * 设计思路:演示"后端再加一种"时的扩展方式——后端服务种类从两种变为三种,
 * 只需新增本实现类并在查询服务中追加一个分支(此处通过 ExtendedBusinessLookup 继承扩展,
 * 原 BusinessLookup 一字未改),客户端与业务代表的结构完全不变,
 * 体现了面向接口编程带来的开放封闭特性(对扩展开放、对修改封闭)。
 * <p>
 * 适用场景:后端服务种类需要持续扩展、而调用方希望保持稳定时;
 * 对应实际框架中新增一个 @Service 实现类并注册到容器、由容器按名称查找的做法。
 * <p>
 * 通俗理解:公司里新开的"邮件部"——与财务部(EJB)、行政部(JMS)一样遵循同一份
 * "办事标准"(BusinessService 接口),只是办事方式改成发邮件;
 * 通讯录(查询服务)里补上这一条,前台与客户都不用换任何流程。
 */
public class MailService implements BusinessService {

    /**
     * 执行业务处理:MAIL 邮件服务的具体业务逻辑入口。
     * 此处仅打印提示信息,模拟一次邮件发送与处理。
     */
    @Override
    public void doProcessing() {
        System.out.println("正在通过 MAIL 邮件服务执行业务处理...");
    }
}
