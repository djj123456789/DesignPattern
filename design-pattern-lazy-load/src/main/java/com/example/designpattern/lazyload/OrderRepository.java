package com.example.designpattern.lazyload;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 【懒加载模式】(Lazy Load,PoEAA 架构类)——订单仓库:模拟数据库,每次真实查询都打印"查询数据库"让查询发生与否肉眼可见
 * 角色:仓库(Repository)——模拟的数据库访问层;懒加载模式下它是订单数据的"真正来源"。
 * 类结构:内部用 Map&lt;Integer, List&lt;Order&gt;&gt; 模拟 t_order 表(键=客户 id,值=该客户的订单行),
 *         预置 3 个客户的订单;提供 findByCustomerId(按客户查订单,每次真实查询打印"查询数据库")、
 *         findAllOrdersByCustomerIds(模拟 fetch join 的一次性批量查询)、getQueryCount(查询次数统计)。
 * 设计思路:把查询动作集中到仓库里,并且每次真正"查库"都打印日志——
 *         这样演示程序就能用查询次数证明:没访问订单时 0 次、首次访问 1 次、再次访问仍 1 次(缓存命中),
 *         把"懒加载到底懒在哪"变成可以数出来的数字。
 * 适用场景:Spring Data JPA 的 Repository 接口、MyBatis 的 Mapper 接口——业务代码调用它们时,
 *         正是"首次访问才发 SQL"的懒加载发生的地方(前提是关联配置了 lazy 加载策略)。
 * 通俗理解:餐厅后厨——顾客(业务代码)点了哪道菜(调用 findByCustomerId),
 *         后厨才按单现做(执行 SQL);打印"查询数据库"就是后厨喊的那一声"第 N 单下锅了"。
 */
public class OrderRepository {

    /** 模拟数据库表 t_order:键=客户 id,值=该客户的订单列表(内存中的"库") */
    private final Map<Integer, List<Order>> orderTable = new HashMap<Integer, List<Order>>();

    /** 真实查询计数:演示懒加载时用来证明"查没查、查了几次" */
    private int queryCount;

    /**
     * 构造仓库:预置 3 个客户的订单,就像数据库里已经存好的历史数据
     */
    public OrderRepository() {
        // 预置数据:客户 1 三单、客户 2 两单、客户 3 一单(不同数量便于演示效果)
        List<Order> orders1 = new ArrayList<Order>();
        orders1.add(new Order(101, "宫保鸡丁", 32.0));
        orders1.add(new Order(102, "冰可乐", 5.0));
        orders1.add(new Order(103, "米饭", 3.0));
        orderTable.put(1, orders1);

        List<Order> orders2 = new ArrayList<Order>();
        orders2.add(new Order(201, "酸菜鱼", 58.0));
        orders2.add(new Order(202, "奶茶", 12.0));
        orderTable.put(2, orders2);

        List<Order> orders3 = new ArrayList<Order>();
        orders3.add(new Order(301, "小笼包", 18.0));
        orderTable.put(3, orders3);
    }

    /**
     * 按客户 id 查询订单:每次调用都是一次真实数据库查询(会打印 SQL 并累计查询次数)
     * @param customerId 客户编号
     * @return 该客户的订单列表(库中没有该客户时返回空列表)
     */
    public List<Order> findByCustomerId(int customerId) {
        queryCount++;
        System.out.println("    【查询数据库】SELECT * FROM t_order WHERE customer_id = " + customerId
                + "（第 " + queryCount + " 次真实查询）");
        List<Order> rows = orderTable.get(customerId);
        if (rows == null) {
            return new ArrayList<Order>();
        }
        return new ArrayList<Order>(rows); // 返回副本:防止调用方修改"库"里的数据
    }

    /**
     * 批量查询多个客户的订单:一次查询全部带出(模拟 fetch join,白话:查客户时用 JOIN 把订单一并捞出)
     * 用途:演示 N+1 查询问题(白话:查 1 个父记录附带 N 次子查询)的对策——把 N 次逐客查询合并成 1 次。
     * @param customerIds 客户编号列表
     * @return 客户 id → 订单列表 的映射
     */
    public Map<Integer, List<Order>> findAllOrdersByCustomerIds(List<Integer> customerIds) {
        queryCount++;
        StringBuilder idText = new StringBuilder();
        for (int i = 0; i < customerIds.size(); i++) {
            if (i > 0) {
                idText.append(", ");
            }
            idText.append(customerIds.get(i));
        }
        System.out.println("    【查询数据库】SELECT * FROM t_order WHERE customer_id IN (" + idText
                + ")（第 " + queryCount + " 次真实查询,模拟 fetch join:一次带出全部订单）");
        Map<Integer, List<Order>> result = new HashMap<Integer, List<Order>>();
        for (Integer customerId : customerIds) {
            List<Order> rows = orderTable.get(customerId);
            result.put(customerId, rows == null ? new ArrayList<Order>() : new ArrayList<Order>(rows));
        }
        return result;
    }

    /**
     * 获取累计真实查询次数:演示程序的"证据仪表盘"
     * @return 到目前为止真实查询数据库的次数
     */
    public int getQueryCount() {
        return queryCount;
    }
}
