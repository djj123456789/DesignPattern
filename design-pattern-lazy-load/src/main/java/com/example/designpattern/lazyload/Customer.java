package com.example.designpattern.lazyload;

import java.util.List;

/**
 * 【懒加载模式】(Lazy Load,PoEAA 架构类)——客户聚合:聚合根,持有一份"先占位不加载"的订单列表代理
 * 角色:聚合/聚合根(Aggregate Root)——领域模型里把客户与订单捆成整体、对外统一入口的对象;
 *      懒加载模式中,它是持有懒加载代理的宿主。
 * 类结构:id、name 是立即加载的"轻"数据(构造时就填好),订单列表是 LazyOrderList 代理(先占位);
 *         getOrders() 委托代理的 getData()——首次调用触发查库,再次调用命中缓存。
 * 设计思路:客户基本信息与订单的"重量"不同:查客户一行就能带回 id/name,
 *         订单却可能要查几十行——若加载客户时连带订单全部查出,大量订单可能根本不会被看(浪费);
 *         因此用代理把订单数据"推迟到真正需要时再加载",加载用不上的数据就不加载(白话:不点的菜不做)。
 * 适用场景:DDD(领域驱动设计)聚合与 JPA 的一对多关联:Hibernate 中 Customer.getOrders()
 *         返回的正是集合代理,session 打开期间首次遍历才发 SQL;若 session 已关闭才首次访问,
 *         会抛 LazyInitializationException(白话:菜店打烊了才来点菜)——Spring 项目中常见对策
 *         是配置 open-in-view(请求结束前一直开着 session)。
 * 通俗理解:外卖订单小票——你接过小票(加载客户)时,上面只写了"订单详情见后厨"(代理);
 *         你真要看订单内容(首次 getOrders)后厨才按小票号找单现做(查库),
 *         看完把菜摆你面前(缓存),再看第二眼不用重新做。
 */
public class Customer {

    /** 客户编号:主键,属于构造时立即加载的轻数据 */
    private final int id;

    /** 客户姓名:同样是立即加载的轻数据 */
    private final String name;

    /** 订单列表代理:先占位不加载,首次 getOrders() 才触发查库(懒加载的藏身处) */
    private final LazyOrderList orders;

    /**
     * 构造客户:只填充轻数据,订单列表只创建代理、绝不查库
     * @param id 客户编号
     * @param name 客户姓名
     * @param repository 订单仓库引用,留给订单代理在真正需要时使用(构造时不会发生任何查询)
     */
    public Customer(int id, String name, OrderRepository repository) {
        this.id = id;
        this.name = name;
        this.orders = new LazyOrderList(id, repository); // 只登记"要数据找谁",不真正查库
    }

    /**
     * 获取订单列表:委托给懒加载代理——首次调用触发真实查询,之后命中缓存
     * @return 该客户的订单列表(首次访问时从数据库加载)
     */
    public List<Order> getOrders() {
        return orders.getData(); // 代理负责"首次才查库":Customer 里没有任何加载逻辑
    }

    /**
     * 查询订单是否已加载:只问状态、绝不触发查库——演示"没访问就零查询"的验证手段
     * @return true 表示订单数据已经加载过(查过库并缓存),false 表示仍只是代理占位
     */
    public boolean isOrdersLoaded() {
        return orders.isLoaded();
    }

    /**
     * 获取客户编号
     * @return 客户编号
     */
    public int getId() {
        return id;
    }

    /**
     * 获取客户姓名
     * @return 客户姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 重写 toString:只打印轻数据与"是否已加载"状态——绝不能在 toString 里调 getOrders(),
     * 否则日志/调试打印会悄悄触发查库,懒加载就"漏懒"了(这也是真实框架里常见的坑)。
     * @return 形如 Customer[id=1, name=张三, 订单未加载] 的字符串
     */
    @Override
    public String toString() {
        return "Customer[id=" + id + ", name=" + name + ", 订单" + (isOrdersLoaded() ? "已加载" : "未加载") + "]";
    }
}
