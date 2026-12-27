package com.example.designpattern.businessdelegate;

/**
 * 【业务代表】(Business Delegate,站在客户端面前的中间人,J2EE 模式)——业务服务接口(约定类必须提供哪些方法的合同),定义统一的业务处理契约。
 * <p>
 * 类结构:该接口在本模式中扮演"业务服务 BusinessService"角色,
 * 由 EjbService、JmsService 两个具体服务实现,由 BusinessLookup 负责创建并返回,
 * 最终由 BusinessDelegate 持有引用并调用其 doProcessing() 方法。
 * 它位于业务代表与具体后端服务之间,是解耦(客户端与具体业务实现互不认识,改实现不影响客户端)的关键抽象层。
 * <p>
 * 设计思路:将"能处理业务"抽象成接口而非直接依赖某个具体服务类,
 * 使业务代表与客户端只面向契约编程——后端换成 EJB(Java 企业级组件标准,一种服务器端业务组件技术)或 JMS(Java 消息服务,基于消息队列的通信方式)时,
 * 上层代码一行都不用改,解决了客户端与远程服务实现强耦合的痛点。
 * <p>
 * 适用场景:客户端需要透明切换多种后端服务实现时;
 * 对应实际框架中 Service 接口与 @Service 实现类的关系(Spring),
 * 以及 @EJB 本地/远程接口等 J2EE 服务契约。
 * <p>
 * 通俗理解:公司各部门通用的"办事标准"——不管财务部(EJB)还是行政部(JMS),
 * 都得会"办事"这个动作(doProcessing);前台(业务代表)只认这份标准派活,
 * 客户永远不用知道公司内部谁在办事。
 */
public interface BusinessService {

    /**
     * 执行业务处理:定义所有具体业务服务必须实现的统一处理方法。
     * 具体执行逻辑由实现类(EJB/JMS)各自决定。
     */
    void doProcessing();
}
