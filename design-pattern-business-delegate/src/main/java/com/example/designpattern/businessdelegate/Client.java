package com.example.designpattern.businessdelegate;

/**
 * 【业务代表】(Business Delegate,业务代表模式,J2EE 模式)——客户端,只与业务代表交互。
 * <p>
 * 角色:客户端 Client——调用链最上游的请求发起方。
 * <p>
 * 类结构:本类持有 BusinessDelegate 引用并通过构造函数注入
 * (依赖注入,把依赖对象从外部传进来,而不是自己 new),
 * 处于调用链最上游,不接触 BusinessLookup 与任何具体业务服务。
 * <p>
 * 设计思路:客户端被刻意设计成"只认识业务代表",
 * 演示如何把远程调用的复杂度与脆弱性隔离在客户端之外;
 * 即使后端协议、位置、实现全部变化,客户端的表现层代码也无需修改。
 * <p>
 * 适用场景:前端/表示层组件需要以稳定接口调用可变后端时;
 * 对应实际框架中 Controller 只依赖 Service 接口、不依赖 DAO 与数据源的写法。
 * <p>
 * 通俗理解:到公司办事的访客——只找前台(业务代表)提需求,
 * 不关心具体由哪个部门、哪位员工来完成。
 */
public class Client {

    /** 客户端持有的业务代表:唯一的后端访问入口 */
    private BusinessDelegate delegate;

    /**
     * 构造客户端并注入业务代表:体现"依赖注入"思想,便于替换代表实现。
     * @param delegate 客户端将要使用的业务代表
     */
    public Client(BusinessDelegate delegate) {
        this.delegate = delegate;
    }

    /**
     * 客户端发起任务:只需调用代表的 doTask(),
     * 说明客户端对"服务定位 + 服务调用"的细节完全透明。
     */
    public void doTask() {
        // 只把任务转交给业务代表:演示客户端与查询服务、具体服务彻底解耦,后端怎么换都不影响这一行
        delegate.doTask();
    }
}
