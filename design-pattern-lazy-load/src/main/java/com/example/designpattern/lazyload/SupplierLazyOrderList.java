package com.example.designpattern.lazyload;

import java.util.List;
import java.util.function.Supplier;

/**
 * 【懒加载模式】(Lazy Load,PoEAA 架构类)——懒加载订单列表(JDK8 Supplier 版):与数据来源彻底解耦的通用懒加载列表
 * 角色:懒加载列表代理(Lazy List Proxy)——手写回调版的对比变体,展示"加载回调"的第二种实现方式。
 * 类结构:只持有 Supplier&lt;List&lt;Order&gt;&gt; loader(数据来源)与缓存 loaded;
 *         不持有客户 id、不认识仓库——数据从哪来完全由构造时传入的 Supplier 决定。
 * 设计思路:变体对比的两大看点——(1) 解耦更彻底:LazyOrderList 直连仓库,
 *         本类连"仓库"是什么都不知道,数据来源可以换成内存 lambda、远程调用、预取结果等任何 Supplier;
 *         (2) 线程安全:getData() 用双重检查锁(DCL,白话:先判空再加锁、锁内再判空,
 *         防止多个线程同时触发重复加载,与单例模块的懒汉式同一套路),volatile 保证缓存对所有线程立即可见。
 * 适用场景:JDK 8 函数式接口(Supplier,白话:一个"给我结果"的供货商回调,调用 get() 才给货)
 *         让懒加载实现更通用;Spring 的 ObjectFactory/ObjectProvider(延迟取 bean)、
 *         Guava 的 Suppliers.memoize(惰性计算并缓存)都是同类思想。
 * 通俗理解:外卖取餐柜换成了"智能货架"——你事先告诉货架"缺货时打这个供货电话"(传入 Supplier),
 *         货从哪个仓库来货架根本不管,来货后锁进柜子(缓存),多个人同时要也只补一次货(双重检查锁)。
 */
public class SupplierLazyOrderList {

    /** 数据来源:一个 Supplier 回调,调用 get() 才会真正产出数据(白话:不调用就不干活) */
    private final Supplier<List<Order>> loader;

    /** 已加载数据的缓存:null 表示尚未加载(与手写回调版同一套"判空即加载"思路);volatile 保证多线程立即可见 */
    private volatile List<Order> loaded;

    /**
     * 构造:接收"数据从哪来"的回调,但不执行它——这正是懒加载的关键(构造时零查询)
     * @param loader 数据来源回调,首次 getData() 时才会被调用
     */
    public SupplierLazyOrderList(Supplier<List<Order>> loader) {
        this.loader = loader;
    }

    /**
     * 获取订单数据(双重检查锁 DCL):首次调用触发 loader.get() 加载并缓存,之后直接返回缓存
     * 线程安全设计:多线程同时首次访问时,第一重判空挡掉"已加载"后的无谓抢锁,
     * 锁内第二重判空保证只有一个线程执行加载,其余线程等锁后直接命中缓存;
     * volatile 保证 loaded 的赋值对所有线程立即可见,不会读到半成品。
     * @return 订单列表(首次调用时由 loader 加载,之后返回同一份缓存)
     */
    public List<Order> getData() {
        if (loaded == null) {             // 第一重判空(锁外):已加载的常见情况直接返回,避免每次抢锁
            synchronized (this) {         // 加锁:同一时刻只允许一个线程执行加载(临界区,白话:同一时刻只能进一个人的房间)
                if (loaded == null) {     // 第二重判空(锁内):防止多个线程排队等锁后重复加载
                    loaded = loader.get(); // 真正加载:调用构造时传入的 Supplier,数据从哪来由它说了算
                }
            }
        }
        return loaded;
    }

    /**
     * 查询是否已加载:只问状态、绝不触发加载(多线程下读 volatile,安全且无锁)
     * @return true 表示数据已经加载过并缓存,false 表示尚未加载
     */
    public boolean isLoaded() {
        return loaded != null;
    }

    /**
     * 获取订单数量:属于"真正要看数据"的访问,未加载时会先触发加载
     * @return 订单列表中的订单数
     */
    public int size() {
        return getData().size();
    }

    /**
     * 判断订单是否为空:同样属于"真正要看数据"的访问,未加载时会先触发加载
     * @return true 表示订单列表为空
     */
    public boolean isEmpty() {
        return getData().isEmpty();
    }
}
