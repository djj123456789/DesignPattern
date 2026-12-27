package com.example.designpattern.businessdelegate;

/**
 * 【业务代表】(Business Delegate,J2EE 模式)模式演示:
 * 客户端经业务代表透明切换 EJB/JMS 后端服务。
 * <p>
 * 类结构:本演示类作为程序入口,业务代表与客户端角色由同包独立类
 * BusinessDelegate、Client 承担(角色见各自类注释),对外部类无依赖。
 * <p>
 * 设计思路:通过一个可运行的示例,直观展示"客户端 → 业务代表 → 查询服务 → 具体服务"
 * 的完整调用链,以及切换后端时客户端代码零改动的解耦效果。
 * <p>
 * 适用场景:该演示对应真实项目中"前端控制器/表示层组件 → 业务代表 → Session Bean/JMS"
 * 的分层调用场景;类似 Spring MVC 中 Controller 注入 Service 接口、由容器选择实现的思路。
 * <p>
 * 通俗理解:公司前台——客户(客户端)只找前台(业务代表),由前台联系具体部门
 * (EJB/JMS 服务);部门内部如何调整,客户完全无需关心。
 * <p>
 * 运行方式:java com.example.designpattern.businessdelegate.BusinessDelegateDemo
 */
public class BusinessDelegateDemo {

    /**
     * 程序入口:按步骤演示业务代表模式的完整工作流程。
     * @param args 命令行参数(本演示未使用)
     */
    public static void main(String[] args) {
        System.out.println("========== 业务代表（Business Delegate）演示 ==========");

        // 1. 创建业务代表并让客户端持有:展示"客户端只依赖代表"这一核心结构
        BusinessDelegate delegate = new BusinessDelegate();
        Client client = new Client(delegate);

        // 2. 选择 EJB 后端:切换服务类型后,客户端代码一行不改——展示代表的"透明切换"能力
        delegate.setServiceType("EJB");
        System.out.println("[客户端请求任务，后端：EJB]");
        client.doTask();

        // 3. 切换 JMS 后端:客户端依旧调用同一 doTask,证明后端实现细节被代表完全隐藏
        delegate.setServiceType("JMS");
        System.out.println("[客户端请求任务，后端：JMS]");
        client.doTask();

        // 4.【新增演示】后端再加一种 MAIL 邮件服务:只新增 MailService 实现类与 ExtendedBusinessLookup 扩展查找分支,
        // 原有 Client、BusinessDelegate、BusinessLookup 三个类一字未改——
        // 演示"后端再加一种,客户端与代表结构不变"的开放封闭特性(对扩展开放、对修改封闭)
        System.out.println("[客户端请求任务，后端：MAIL（新增后端）]");
        new ExtendedBusinessLookup().getBusinessService("MAIL").doProcessing();

        // 5.【新增演示】新增后端后,原客户端与代表照常工作:再次经 Client→BusinessDelegate 发起任务,
        // 证明新增 MailService 对既有调用链毫无影响(客户端与代表结构不变)
        delegate.setServiceType("EJB");
        System.out.println("[客户端请求任务，后端：EJB（验证原链路不受影响）]");
        client.doTask();

        System.out.println("==================================================");
    }
}
