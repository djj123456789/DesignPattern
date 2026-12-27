package com.example.designpattern.dispatcherview;

/**
 * 【分派视图】(Dispatcher View,J2EE 模式)——订单页视图:渲染订单列表页,数据准备逻辑自带在本视图内部。
 * <p>
 * 类结构:该订单页视图扮演"视图 View"角色,实现 View 接口;
 *         与 UserView 并列,是分发器路由的第二个目标。
 * <p>
 * 设计思路:与 UserView 同思路——每个视图自带自己的数据准备与渲染,
 *         新增一个页面就等于新增一个自给自足(自给自足:数据和展示自己全包)的视图类,
 *         分发器只要认识它、路由过去即可,不参与任何数据加工。
 * <p>
 * 适用场景:各页面数据逻辑彼此独立、互不复用时;
 *         对照 Spring MVC 中不同 Controller 各自查询数据再跳转各自页面的写法。
 * <p>
 * 通俗理解:隔壁另一家小店——同样老板自己备货自己接待,
 *         卖的东西(页面数据)不一样,但"自己全包"的干法一样。
 */
public class OrderView implements View {

    /**
     * 渲染订单列表页:先自带准备数据(模拟查询订单列表),再输出页面文本。
     * @param request 本次请求,从中读取用户 id 参数
     */
    @Override
    public void render(Request request) {
        // 本视图自带的数据准备:模拟按用户 id 查询订单表并计算合计
        String id = request.getParam("id");
        int orderCount = 3;
        double totalAmount = 128.0 + 199.5 + 31.0;
        // 渲染页面:输出拼接好的页面文本
        System.out.println("  [订单页视图] 渲染订单列表页(数据准备+展示都在视图内完成)");
        System.out.println("  ========================================");
        System.out.println("  | 我的订单");
        System.out.println("  | 用户:" + (id == null ? "未知" : id) + "  共 " + orderCount + " 笔订单");
        System.out.println("  | 合计金额:" + String.format("%.2f", totalAmount) + " 元");
        System.out.println("  ========================================");
    }
}
