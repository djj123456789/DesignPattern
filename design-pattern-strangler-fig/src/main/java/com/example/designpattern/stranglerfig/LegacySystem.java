package com.example.designpattern.stranglerfig;

/**
 * 【绞杀者模式】（Strangler Fig，架构模式）——遗留系统：运行多年的老系统，功能齐全但技术老旧
 * <p>
 * 职责：扮演"还在服役、最终要退役"的老系统，提供用户查询与订单查询两个老功能；
 * 被绞杀者门面按路由表调用——未迁移的功能继续走这里，保证业务不断档。
 * <p>
 * 角色：遗留系统（Legacy System）——被替换的对象。
 * <p>
 * 类结构：两个方法 queryUser / queryOrder，打印"调用遗留系统"模拟真实调用（老数据库、老代码）。
 * <p>
 * 设计思路：老系统不感知门面与路由的存在（对调用方来说它只是一个普通服务），
 * 迁移期间与老系统并行运行（并行运行：新旧同时在线，流量按路由表分配），
 * 这是绞杀者模式"渐进替换、风险可控"的前提。
 * <p>
 * 适用场景：对照现实中的老 OA、老 ERP、单体老系统——微服务化改造时先不动老系统，
 * 新功能/新服务在旁边长出来，再逐步切流量。
 * <p>
 * 通俗理解：就是那棵"旧树"——暂时还得靠它撑场面，但迟早要被绞杀榕（新系统）一点点缠上、
 * 吸走养分（流量），最后枯死退役。
 */
public class LegacySystem {

    /**
     * 遗留系统的用户查询功能（老接口）
     * @param userId 用户编号
     */
    public void queryUser(int userId) {
        System.out.println("    [遗留系统] 调用遗留系统查询用户 " + userId + " 的信息（老数据库、老代码）");
    }

    /**
     * 遗留系统的订单查询功能（老接口）
     * @param orderId 订单编号
     */
    public void queryOrder(int orderId) {
        System.out.println("    [遗留系统] 调用遗留系统查询订单 " + orderId + " 的信息（老数据库、老代码）");
    }
}
