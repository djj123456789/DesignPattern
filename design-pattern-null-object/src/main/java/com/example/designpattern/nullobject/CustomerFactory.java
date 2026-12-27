package com.example.designpattern.nullobject;

/**
 * 【空对象模式】（Null Object，行为型）——客户工厂：按姓名查询客户，查无此人时返回空客户
 * <p>
 * 意图：用一个"行为合法"的空对象来代替 null，让调用方永远不用判空。
 * 角色：工厂类（Factory，负责创建对象的地方），模式的入口——把"查询失败"翻译成"返回空对象"。
 * 类结构：内置一份已注册客户名单（字符串数组模拟数据库表）；
 *         对外只提供一个查询方法 getCustomer()，返回类型统一为抽象父类
 *         AbstractCustomer——找到则 new RealCustomer(name)，找不到则 new NullCustomer()，
 *         绝不返回 null（Java 中表示"没有任何对象"的特殊空引用）。
 * 设计思路：把"判空"的责任从每个调用点收拢到唯一的生产源头（工厂）——
 *         以后无论多少人调用查询，都不用再写判空代码；若业务需要区分访客，
 *         调用方也只需显式调用一次 isNull()，而不用处处小心翼翼。
 * 适用场景：所有"可能查不到数据"的查询入口（用户查询、订单查询、配置读取等）。
 * <p>
 * 【通俗理解】本类就是酒店前台：客人报个名字，前台查完登记簿，
 * 有预约就给一张"真实访客卡"，没预约就给一张"访客卡"，手里永远有卡可发。
 * 所以后面的接待流程（调用方）永远不必问"这人到底有没有登记"，
 * 只管按统一流程接待——判空这件事被前台（工厂）一个人承包了。
 */
public class CustomerFactory {

    /** 模拟数据库中的已注册客户名单 */
    private static final String[] REGISTERED_NAMES = {"张三", "王五", "赵六"};

    /**
     * 按姓名查询客户：找到返回真实客户，找不到返回空客户（而不是 null）
     * @param name 要查询的客户姓名
     * @return 真实客户 RealCustomer 或空客户 NullCustomer，永不返回 null
     */
    public AbstractCustomer getCustomer(String name) {
        // 遍历名单查找：命中就创建一个真实客户返回
        for (String registeredName : REGISTERED_NAMES) {
            if (registeredName.equals(name)) {
                return new RealCustomer(name);
            }
        }
        // 查无此人：返回空客户（访客）——这是空对象模式的关键一步，
        // 把传统写法里返回 null 的位置换成了返回"行为合法"的空对象
        return new NullCustomer();
    }
}
