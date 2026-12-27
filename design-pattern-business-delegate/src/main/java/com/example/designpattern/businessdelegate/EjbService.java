package com.example.designpattern.businessdelegate;

/**
 * 【业务代表】(Business Delegate,J2EE 模式)——EJB 业务服务,具体承担 EJB 方式的后端业务处理。
 * <p>
 * 类结构:该实现类在本模式中扮演"业务服务 BusinessService"的具体实现角色,
 * 实现 BusinessService 接口,由 BusinessLookup 在客户端选择 "EJB" 类型时创建并返回,
 * 供 BusinessDelegate 调用,处于业务代表之下、真实 EJB 组件之上的最底层。
 * <p>
 * 设计思路:把真实的 EJB 远程调用细节(查找 Home 接口、建立连接等)
 * 全部封装在本类内部,客户端与业务代表根本不知道背后是 EJB,
 * 从而隐藏远程调用复杂度、降低客户端与 EJB 容器的耦合。
 * <p>
 * 适用场景:后端服务由 EJB 会话 Bean 提供、客户端希望透明调用时;
 * 对应实际框架中的 @Stateless Bean 实现类或 Spring 中注入的具体 @Service 实现。
 * <p>
 * 通俗理解:公司里负责办事的"财务部"(两个具体部门之一)——财务部内部
 * 怎么走流程,客户和前台都不用关心;这里用打印模拟一次 EJB 远程调用,
 * 只要按公司统一的"办事标准"(BusinessService 接口)把事办完即可。
 */
public class EjbService implements BusinessService {

    /**
     * 执行业务处理:EJB 服务的具体业务逻辑入口。
     * 此处仅打印提示信息,模拟一次 EJB 远程业务调用。
     */
    @Override
    public void doProcessing() {
        System.out.println("正在通过 EJB 服务执行业务处理...");
    }
}
