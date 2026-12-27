package com.example.designpattern.businessdelegate;

/**
 * 【业务代表】(Business Delegate,J2EE 模式)——业务代表,屏蔽后端服务的定位与调用细节。
 * <p>
 * 角色:业务代表 BusinessDelegate——业务代表模式的核心角色,客户端与业务服务之间的中间协调者。
 * <p>
 * 类结构:本类持有 BusinessLookup(查询服务)引用与当前服务类型,被 Client 持有并调用;
 * 位于客户端与业务服务之间,是调用链上的中间协调者。
 * <p>
 * 设计思路:把"查服务、调服务"两步封装成一个 doTask() 对外暴露,
 * 客户端只关心"我要做任务",不关心"谁来做、怎么找到它";
 * 后端实现、查找策略、甚至服务调用异常处理都可在此集中变化而不影响客户端。
 * <p>
 * 适用场景:表示层需要调用远程业务组件(EJB、Web 服务、消息队列)时;
 * 对应实际框架中的 Spring 注入的 Service 门面、Feign/OpenFeign 接口代理等。
 * <p>
 * 通俗理解:公司前台——客户(客户端)只找前台(业务代表)提需求,
 * 由前台负责联系具体部门(具体服务),部门换人、换办公室客户都无需知道。
 */
public class BusinessDelegate {

    /** 业务查找:负责按类型定位具体服务,业务代表不直接 new 服务对象 */
    private BusinessLookup lookup = new BusinessLookup();

    /** 当前选用的服务类型(EJB/JMS),决定后端走哪条实现 */
    private String serviceType;

    /**
     * 设置服务类型,模拟客户端选择后端实现。
     * @param serviceType 服务类型字符串("EJB" 或 "JMS")
     */
    public void setServiceType(String serviceType) {
        // 记录客户端选用的服务类型:客户端只传一个字符串,不用知道"谁在办事、怎么找到它"
        this.serviceType = serviceType;
    }

    /**
     * 执行任务:先经查询服务获得具体服务,再调用其处理方法,
     * 客户端全程无感知后端是谁——后端切换只影响代表内部。
     */
    public void doTask() {
        // 按类型查找服务:"找哪个服务、怎么找"的细节全部拦在代表层,客户端一行都不用改
        BusinessService service = lookup.getBusinessService(serviceType);
        // 委托执行:代表拿到具体服务后代为调用,客户端全程不知道是谁在办事
        service.doProcessing();
    }
}
