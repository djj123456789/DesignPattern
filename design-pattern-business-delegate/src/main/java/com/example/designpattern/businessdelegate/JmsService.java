package com.example.designpattern.businessdelegate;

/**
 * 【业务代表】(Business Delegate,J2EE 模式)——JMS 业务服务,具体承担 JMS 方式的后端业务处理。
 * <p>
 * 类结构:该实现类在本模式中扮演"业务服务 BusinessService"的另一种具体实现角色,
 * 与 EjbService 并列实现 BusinessService 接口,由 BusinessLookup 在客户端选择
 * "JMS" 类型(或未匹配任何已知类型时的默认分支)时创建并返回,供 BusinessDelegate 调用。
 * <p>
 * 设计思路:与 EjbService 形成可互换的兄弟实现,
 * 用同一接口承载消息队列与 EJB 两种截然不同的后端调用方式,
 * 客户端切换后端只需改一个服务类型字符串,无需改动任何业务代码。
 * <p>
 * 适用场景:后端通过消息队列(如 ActiveMQ、RabbitMQ)异步处理业务时;
 * 对应实际框架中的 JmsTemplate 封装类或 Spring 中另一套 @Service 实现。
 * <p>
 * 通俗理解:公司里负责办事的"行政部"(与财务部并列的另一个具体部门)——与财务部
 * 遵循同一份"办事标准"(BusinessService 接口),只是办事方式各不相同;
 * 这里用打印模拟一次 JMS 消息处理,前台查到它即可派活,客户不关心今天是哪个部门在办事。
 */
public class JmsService implements BusinessService {

    /**
     * 执行业务处理:JMS 服务的具体业务逻辑入口。
     * 此处仅打印提示信息,模拟一次 JMS 消息发送与处理。
     */
    @Override
    public void doProcessing() {
        System.out.println("正在通过 JMS 服务执行业务处理...");
    }
}
