package com.example.designpattern.lazyload;

import java.util.List;

/**
 * 【懒加载模式】(Lazy Load,PoEAA 架构类)——懒加载订单列表(手写回调版):先占位的订单列表代理,首次真正访问数据时才查库
 * 角色:懒加载列表代理(Lazy List Proxy)——本模式的核心角色,由聚合(Customer)持有,数据由仓库(OrderRepository)提供。
 * 类结构:持有客户 id 与仓库引用(仓库方法扮演"加载回调",白话:事先交代好"要用数据时找谁要"的联系方式);
 *         getData() 首次调用时查库并缓存,之后直接返回缓存;isLoaded() 只询问状态、绝不触发加载;
 *         size()/isEmpty() 属于"真正要看数据"的访问,会触发加载。
 * 设计思路:模仿 Hibernate 集合懒加载——代理对象与真实列表对调用方"看起来一样",
 *         但数据只在首次访问时填充;与字段懒加载(if (orders == null) 就查)相比,
 *         加载逻辑从 Customer 挪进了专门的列表类,Customer 不用写任何判空代码,
 *         而且"加载"本身也被封装成一个点,便于统一处理缓存、并发等细节。
 *         本教学版面向单线程演示;并发场景下首次访问可能被多个线程重复触发
 *         (与单例模块的懒汉式同理),可参考 SupplierLazyOrderList 的双重检查锁(DCL)写法。
 * 适用场景:Hibernate 的 PersistentBag/List 集合代理——session 打开期间首次访问集合才发 SQL;
 *         MyBatis 配置 lazyLoadingEnabled=true 后,关联查询结果同样是首次访问才真正加载。
 * 通俗理解:外卖到店取的取餐柜——柜子(代理)先占了位置但里面是空的,
 *         你开口要(首次 getData)店员才把菜做好放进去(查库),之后每次打开柜子都是现成的那份(缓存)。
 */
public class LazyOrderList {

    /** 客户 id:真正要查库时才知道查谁的订单 */
    private final int customerId;

    /** 订单仓库引用:加载回调——数据要时从它这里取 */
    private final OrderRepository repository;

    /** 已加载数据的缓存:null 表示尚未加载(判空即判断"是否已加载",不需要额外标志位) */
    private List<Order> loaded;

    /**
     * 构造懒加载列表:只登记"数据找谁要",绝不在构造时查库
     * @param customerId 客户编号(数据加载时作为查询条件)
     * @param repository 订单仓库引用(数据真正来源)
     */
    public LazyOrderList(int customerId, OrderRepository repository) {
        this.customerId = customerId;
        this.repository = repository;
    }

    /**
     * 获取订单数据:首次调用触发真实查询并缓存,再次调用直接返回缓存——懒加载的核心动作
     * @return 订单列表(首次访问时从数据库加载,之后返回同一份缓存)
     */
    public List<Order> getData() {
        if (loaded == null) { // null 表示"还没查过库"——首次访问的时刻到了
            // 首次访问:触发真实查询(会打印"查询数据库")并缓存结果,之后再访问直接复用
            loaded = repository.findByCustomerId(customerId);
        }
        return loaded;
    }

    /**
     * 查询是否已加载:只问状态、绝不触发查库——演示"没访问就零查询"的验证手段
     * @return true 表示订单数据已经查过库并缓存,false 表示仍只是代理占位
     */
    public boolean isLoaded() {
        return loaded != null;
    }

    /**
     * 获取订单数量:size 属于"真正要看数据"的访问,未加载时会先触发加载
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
