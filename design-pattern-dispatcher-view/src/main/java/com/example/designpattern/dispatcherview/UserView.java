package com.example.designpattern.dispatcherview;

/**
 * 【分派视图】(Dispatcher View,J2EE 模式)——用户页视图:渲染用户详情页,数据准备逻辑自带在本视图内部。
 * <p>
 * 类结构:该用户页视图扮演"视图 View"角色,实现 View 接口;
 *         由分发器(DispatcherView / MapDispatcherView)路由后调用 render()。
 * <p>
 * 设计思路:与"视图助手"(View Helper)模式相反,本视图把"准备数据"和"渲染页面"写在同一个类里,
 *         好处是页面逻辑集中、无需额外助手类;代价是数据加工逻辑与展示逻辑耦合(耦合:纠缠在一起),
 *         页面一旦复杂就难以复用与测试——这正是本模式与视图助手模式的对比点。
 * <p>
 * 适用场景:页面数据准备逻辑简单、且该逻辑不会被其他页面复用时;
 *         对照 Spring MVC 中一个 Controller 方法内部查询数据后直接跳转视图的简化写法。
 * <p>
 * 通俗理解:街边小店——老板(视图)既备货(准备数据)又接待顾客(渲染页面),
 *         事少时省人力,店大了就忙不过来(页面逻辑复杂时应改用视图助手模式外包加工)。
 */
public class UserView implements View {

    /**
     * 渲染用户详情页:先自带准备数据(模拟查询用户资料),再输出页面文本。
     * 数据准备与渲染同在本类,体现"分派视图=每个视图自带处理"的特征。
     * @param request 本次请求,从中读取用户 id 与 vip 参数
     */
    @Override
    public void render(Request request) {
        // 本视图自带的数据准备:模拟按 id 查询用户资料(真实项目里这一步查数据库)
        String id = request.getParam("id");
        String userName = (id == null) ? "未知用户" : "用户" + id;
        String level = "普通会员";
        if ("1".equals(request.getParam("vip"))) {
            level = "VIP 会员";
        }
        // 渲染页面:输出拼接好的页面文本
        System.out.println("  [用户页视图] 渲染用户详情页(数据准备+展示都在视图内完成)");
        System.out.println("  ========================================");
        System.out.println("  | 用户主页");
        System.out.println("  | 用户名:" + userName + "  等级:" + level);
        System.out.println("  | 最近登录:2026-08-23 10:30");
        System.out.println("  ========================================");
    }
}
