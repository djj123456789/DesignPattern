package com.example.designpattern.servicetoworker;

/**
 * 【服务到工作者】(Service to Worker,J2EE 模式)——订单视图助手:替订单页视图准备并加工展示数据。
 * <p>
 * 类结构:该助手扮演"视图助手 View Helper"角色,
 *         只被 OrderView 调用,与 UserHelper 并列,是"每页配一个助手"的第二个实例。
 * <p>
 * 设计思路:订单页的查询与金额计算逻辑集中在助手一处,
 *         订单页视图保持"纯展示";若商品页也要合计金额,可直接复用本助手的计算逻辑,
 *         这正是"助手外置"相对"视图自带处理(分派视图)"的复用优势。
 * <p>
 * 适用场景:页面数据加工逻辑可能被复用、需要独立测试时;
 *         对照 JSP+JSTL、Thymeleaf/FreeMarker 中"模板外备数据"的写法。
 * <p>
 * 通俗理解:餐厅后厨配菜员——点单(请求)递进来,配菜员(助手)把菜洗好切好摆盘,
 *         传菜员(视图)端上桌就行,不用自己下厨。
 */
public class OrderHelper {

    /**
     * 准备订单页数据:模拟按用户 id 查询订单表,计算合计金额并加工成展示文本。
     * @param request 本次请求,从中读取用户 id 参数
     * @return 已加工好、可直接展示的订单摘要文本
     */
    public String prepareData(Request request) {
        String id = request.getParam("id");
        // 加工 1:模拟查询订单表(真实项目里这里是 DAO/Service 查询)
        int orderCount = 3;
        // 加工 2:计算合计金额
        double total = 128.0 + 199.5 + 31.0;
        // 加工 3:格式化拼接成展示文本
        return "用户" + (id == null ? "(未知)" : id) + " 共有 " + orderCount + " 笔订单,合计 " + String.format("%.2f", total) + " 元";
    }
}
