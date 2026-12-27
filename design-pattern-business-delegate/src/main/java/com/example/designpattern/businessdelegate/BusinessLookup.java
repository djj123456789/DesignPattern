package com.example.designpattern.businessdelegate;

/**
 * 【业务代表】(Business Delegate,J2EE 模式)——业务查找服务(Lookup,按名字找到具体服务实现),按服务类型返回具体业务服务。
 * <p>
 * 类结构:该查询服务在本模式中扮演"查询服务 LookupService"角色,
 * 被 BusinessDelegate 持有并调用其 getBusinessService() 方法,
 * 负责创建 EjbService / JmsService 并返回;客户端不直接接触本类。
 * <p>
 * 设计思路:将"服务对象的定位与创建"集中到一个独立类中,
 * 业务代表无需知道服务如何被找到(查找注册表、JNDI 等),
 * 查找策略变化时只需改这一处,符合单一职责原则,
 * 解决了业务代表内部混杂服务定位逻辑、难以维护的痛点。
 * <p>
 * 适用场景:服务需要按类型、名称或环境动态定位时;
 * 对应实际框架中的 JNDI 查找封装、Spring 的 BeanFactory / ApplicationContext
 * 按名称获取 Bean,或 MyBatis 中 SqlSession 获取 Mapper 的机制。
 * <p>
 * 通俗理解:公司内部的"部门通讯录"——前台(业务代表)想派活时,
 * 按部门名字(服务类型)一查就知道该找哪个部门(具体服务);
 * 部门分工如何调整,只需改通讯录这一处,客户完全无感知。
 */
public class BusinessLookup {

    /**
     * 根据服务类型返回对应的具体业务服务:封装服务定位逻辑的唯一入口。
     * @param serviceType 服务类型("EJB" 或 "JMS")
     * @return 匹配的具体业务服务实现
     */
    public BusinessService getBusinessService(String serviceType) {
        // 类型匹配采用忽略大小写方式,提高客户端传参的容错性
        if ("EJB".equalsIgnoreCase(serviceType)) {
            return new EjbService();
        }
        // 未匹配 EJB 时默认返回 JMS 服务,保证调用方总能拿到一个可用服务
        return new JmsService();
    }
}
