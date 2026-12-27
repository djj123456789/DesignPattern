package com.example.designpattern.lazyload;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 【懒加载模式】(Lazy Load,PoEAA 架构类)——演示客户端:用"查询次数"这把尺子量出懒加载的每一步
 * 角色:客户端(Client)——组装仓库、聚合与代理,按步骤触发访问,观察查询次数变化。
 * 类结构:创建 OrderRepository(模拟库)与 Customer(聚合),依次演示:加载客户不查订单、
 *         不访问零查询、首次访问触发查询、再次访问走缓存、两种懒加载列表变体对比、N+1 问题与 fetch join 对策。
 * 设计思路:懒加载的收益与代价都藏在"什么时候查库"里——用仓库的查询计数器把查库时刻变成可见数字,
 *         每一步演示都对照数字说话:0 次(懒)、1 次(首访)、仍 1 次(缓存)、+N 次(N+1 问题)、+1 次(fetch join)。
 * 适用场景:教学演示,直观观察"延迟到真正需要时才加载,避免加载用不上的数据"这一核心思想。
 * 运行方式:java com.example.designpattern.lazyload.LazyLoadDemo
 * 通俗理解:点外卖到店取——进店先拿小票(加载客户),菜不是全做好摆上桌的;
 *         你开口要哪道(首次访问订单)后厨才现做(查库),做完放你桌上(缓存),再吃不用重做。
 */
public class LazyLoadDemo {

    /**
     * 程序入口:分 10 步演示懒加载的触发时机、缓存、两种实现变体与 N+1 问题对策
     * @param args 命令行参数(本演示不使用)
     */
    public static void main(String[] args) {
        System.out.println("========== 懒加载模式（Lazy Load）演示 ==========");
        System.out.println("场景:点外卖到店取——菜(数据)不提前全做好,开口要哪道才现做(真正查询)\n");

        // 1. 创建订单仓库(模拟数据库,预置 3 个客户的订单)与客户对象
        //    演示特征:加载客户聚合时订单代理只是"占位",并不查库——"加载聚合"与"加载订单"被拆成两件事
        System.out.println("[1. 加载客户信息(不触碰订单)]");
        OrderRepository repository = new OrderRepository();
        Customer customer = new Customer(1, "张三", repository);
        System.out.println("  " + customer);
        System.out.println("  订单是否已加载?" + customer.isOrdersLoaded()
                + ",当前真实查询次数:" + repository.getQueryCount());

        // 2. 完全不访问订单 → 查询次数仍为 0
        //    演示特征:只要没人开口要订单,就一次数据库查询都不发生——这正是"懒"字的含义,
        //    延迟到真正需要时才加载,避免加载用不上的数据(白话:不点的菜不做)
        System.out.println("\n[2. 不访问订单,查询次数保持 0]");
        System.out.println("  客户对象已创建,但从未访问订单,当前真实查询次数:" + repository.getQueryCount());

        // 3. 首次 getOrders() → 触发真实查询并缓存
        //    演示特征:首次访问才查库(注意下面打印的"查询数据库"),查询次数 0 → 1,这就是"延迟加载"发生的时刻
        System.out.println("\n[3. 首次访问 getOrders():触发真实查询]");
        List<Order> orders1 = customer.getOrders();
        for (Order order : orders1) {
            System.out.println("    " + order);
        }
        System.out.println("  首次访问后,真实查询次数:" + repository.getQueryCount());

        // 4. 再次访问 → 走缓存不再查库
        //    演示特征:缓存命中——再次 getOrders 查询次数仍为 1,且返回同一份列表(== 为 true),
        //    证明"加载一次、重复使用",这正是懒加载与"每次现查"的本质区别
        System.out.println("\n[4. 再次访问 getOrders():命中缓存,不再查库]");
        List<Order> orders2 = customer.getOrders();
        System.out.println("  再次访问后,真实查询次数仍为:" + repository.getQueryCount()
                + ",两次拿到同一份缓存?" + (orders1 == orders2));

        // 5. 变体对比 A:手写回调版 LazyOrderList(就藏在 Customer 内部)
        //    演示特征:代理直连仓库(持 customerId + 仓库引用),Customer 零加载代码;
        //    代价是代理与"仓库"这一具体数据源耦合——换数据源就得改代理
        System.out.println("\n[5. 变体对比:手写回调版 LazyOrderList vs JDK8 Supplier 版]");
        System.out.println("  手写回调版:代理内部持 customerId + 仓库引用,直连数据源(类比 Hibernate 集合代理持 session);");
        System.out.println("              写法直白,但代理与'仓库'绑定,数据来源固定。");

        // 6. 变体对比 B:JDK8 Supplier 版(数据来源仍为仓库)——同样懒加载,写法更通用
        //    演示特征:Supplier 版不认识仓库,只认"一个给数据的回调";首次访问触发查库、再次访问缓存
        SupplierLazyOrderList fromDb = new SupplierLazyOrderList(() -> repository.findByCustomerId(2));
        System.out.println("\n[6. Supplier 版:数据来源绑定仓库(与手写版同效果)]");
        System.out.println("  加载前是否已加载?" + fromDb.isLoaded());
        System.out.println("  Supplier 版首次 getData:" + fromDb.getData());
        System.out.println("  Supplier 版再次 getData:" + fromDb.getData() + " ← 缓存命中,未再查库");
        System.out.println("  当前真实查询次数:" + repository.getQueryCount() + "(首次访问只多了一次)");

        // 7. Supplier 版换成内存数据源:查询次数不再增加——演示"懒加载机制与数据来源解耦"
        //    演示特征:同一套懒加载列表,数据来源换成现场构造的 lambda,完全不用碰数据库
        System.out.println("\n[7. Supplier 版:数据来源换成内存数据(彻底解耦)]");
        SupplierLazyOrderList fromMemory = new SupplierLazyOrderList(() -> {
            System.out.println("    【内存数据源】现场生成订单(不是查库)");
            return Arrays.asList(new Order(888, "招牌炒饭", 25.0));
        });
        System.out.println("  Supplier 版首次 getData:" + fromMemory.getData());
        System.out.println("  注意:真实查询次数仍是 " + repository.getQueryCount() + "——数据从哪来,懒加载机制并不关心");

        // 8. N+1 查询问题:3 个客户逐个访问订单 → 每个客户各查一次,共 N 次
        //    演示特征:懒加载的代价——访问每个客户的订单都单独发一次 SQL,
        //    1 次查客户 + N 次查订单 = N+1 查询问题(白话:查 3 个客户要发 1+3 次查询)
        System.out.println("\n[8. N+1 查询问题:3 个客户逐个访问订单]");
        int beforeN1 = repository.getQueryCount();
        List<Customer> customers = Arrays.asList(
                new Customer(1, "张三", repository),
                new Customer(2, "李四", repository),
                new Customer(3, "王五", repository));
        for (Customer c : customers) {
            System.out.println("  " + c.getName() + " 的订单:" + c.getOrders());
        }
        System.out.println("  本轮新增查询次数:" + (repository.getQueryCount() - beforeN1)
                + " 次(1 次查客户 + 3 次查订单,即 N+1 问题)");

        // 9. 对策:fetch join 一次带出全部订单,再交给懒加载列表,访问时零查库
        //    演示特征:用一次 IN 查询(模拟 fetch join,白话:查客户时用 JOIN 把订单一并捞出)替代 N 次逐客查询;
        //    Hibernate 的 JPQL "select c from Customer c join fetch c.orders"、MyBatis 的嵌套结果映射都是这个思路
        System.out.println("\n[9. 对策:fetch join 一次带出全部订单]");
        int beforeFetch = repository.getQueryCount();
        Map<Integer, List<Order>> prefetched = repository.findAllOrdersByCustomerIds(Arrays.asList(1, 2, 3));
        System.out.println("  一次查询带出 3 个客户的订单,本轮新增查询次数:"
                + (repository.getQueryCount() - beforeFetch) + "(比 N+1 少了 2 次)");
        for (final Integer id : Arrays.asList(1, 2, 3)) {
            SupplierLazyOrderList lazyPrefetched = new SupplierLazyOrderList(() -> prefetched.get(id));
            System.out.println("  客户 " + id + " 预取后首次访问订单:" + lazyPrefetched.getData() + "(未查库)");
        }
        System.out.println("  预取方案后总查询次数:" + repository.getQueryCount() + "(fetch join 1 次顶 3 次)");

        // 10. 总结:懒加载的收益、代价与真实框架对照
        //    演示特征:收束全篇——懒加载把昂贵数据的加载推迟到首次访问,省下"加载用不上的数据"的开销;
        //    代价是可能产生 N+1 查询,常用 fetch join 预取对策
        System.out.println("\n[10. 总结]");
        System.out.println("  懒加载把'昂贵数据'的加载推迟到首次访问,避免加载用不上的数据;");
        System.out.println("  代价是逐个访问时可能产生 N+1 查询,常用 fetch join 预取作为对策;");
        System.out.println("  真实框架对照:Hibernate 懒加载(lazy=true 的关联默认懒加载,注意 session 关闭后的 LazyInitializationException)、");
        System.out.println("              MyBatis 延迟加载(lazyLoadingEnabled=true 时关联查询首次访问才发 SQL)。");
        System.out.println("\n==================================================");
    }
}
