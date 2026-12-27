package com.example.designpattern.servicelocator;

import java.util.HashMap;
import java.util.Map;

/**
 * 【服务定位器模式】（Service Locator，J2EE 模式）——服务定位器：集中定位服务实例并缓存
 * 意图：集中定位服务实例并缓存，二次查找直接命中缓存，避免重复创建。
 * 角色：服务定位器 ServiceLocator——服务发现(程序运行时按名字找到所需服务,而不是写死在代码里)与缓存的唯一入口。
 * 提示：类似 JNDI 查找——先查缓存（Context 缓存），未命中才去创建服务。
 *
 * 类结构：
 * - 持有静态缓存 Map(哈希表:按"名字→对象"成对存放的表格,报名字就能立刻取到)&lt;String, Service&gt;（名称 → 实例）；
 * - 客户端只调用本类的 getService 获取服务，具体服务的创建、缓存与返回全部由本类负责；
 *   位于"客户端 → 定位器 → 缓存/具体服务"链路的单点服务发现层。
 *
 * 设计思路：把服务发现与创建逻辑集中到一处并加一层缓存，
 * 避免每次查找都执行昂贵的远程 JNDI 查找/对象创建；
 * 缓存命中直接复用同一实例，还顺带实现了服务的单例化(单例:整个程序里只创建一次、大家共用同一个实例)，解决"重复查找开销大"的痛点。
 *
 * 适用场景：分布式应用中统一获取远程服务；
 * 对应 JNDI InitialContext 的 lookup、Spring 容器的 getBean、微服务注册中心的客户端缓存。
 *
 * 通俗理解:把本模式比作"114 查号台"——本类就是查号台本身:
 * 接线员(定位器)接到查询电话,先翻手边的小本本(代码里的缓存字段 cache),
 * 查过的号码都记在本本上,有就直接报给来电人,不用再查;
 * 本本上没有,才现去联系该单位问来号码(创建服务),并当场抄到本本上(放入缓存),
 * 下一个问同样号码的人就能直接翻本子——getService 里"先查缓存、没有再创建"的流程正是这个套路。
 */
public class ServiceLocator {

    /** 服务缓存：名称 → 实例，命中后不再创建 */
    private static Map<String, Service> cache = new HashMap<String, Service>();

    /**
     * 按名称获取服务：先查缓存，命中直接返回；未命中则创建并加入缓存
     * @param jndiName 服务名称（类似 JNDI 名）
     * @return 对应的服务实例（缓存命中时为同一实例，实现单例复用）
     */
    public static Service getService(String jndiName) {
        // 先查缓存:看这个服务名之前是否已经创建过,有就直接复用,避免重复创建
        Service service = cache.get(jndiName);
        if (service != null) {                       // 缓存命中：跳过昂贵创建过程，直接复用已有实例
            System.out.println("命中缓存，直接返回 " + jndiName + "（同实例）");
            return service;
        }
        System.out.println("缓存未命中，创建 " + jndiName + " 并加入缓存");
        // 按名创建具体服务：定位器是唯一知道"哪个名字对应哪个实现类"的地方
        if ("UserService".equals(jndiName)) {
            service = new UserService();
        } else if ("OrderService".equals(jndiName)) {
            service = new OrderService();
        }
        // 新实例放入缓存：保证下一次同名查找直接命中，不再重复创建
        cache.put(jndiName, service);
        // 把服务实例交给调用方:命中路径在上面已经 return,走到这里的一定是刚创建并缓存好的新实例
        return service;
    }

    /**
     * 注册服务：把服务实例放入缓存，后续同名查找直接命中缓存。
     * 这是新服务接入定位器的扩展点：服务多一个（如 PaymentService），只需注册一个新
     * 实例，getService 的"先查缓存、未命中才创建"查找结构完全不变——定位器结构不变
     * （开闭原则：对扩展开放、对修改关闭）。
     *
     * @param jndiName 服务名称（类似 JNDI 名，作为缓存键）
     * @param service 服务实例（将被缓存复用，实现单例化）
     */
    public static void register(String jndiName, Service service) {
        // 新服务放入缓存：保证下一次同名查找直接命中，无需修改 getService 的查找流程
        cache.put(jndiName, service);
    }
}
