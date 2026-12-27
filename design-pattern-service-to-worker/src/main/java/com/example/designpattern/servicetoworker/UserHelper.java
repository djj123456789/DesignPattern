package com.example.designpattern.servicetoworker;

/**
 * 【服务到工作者】(Service to Worker,J2EE 模式)——用户视图助手:替用户页视图准备并加工展示数据。
 * <p>
 * 类结构:该助手扮演"视图助手 View Helper"角色,
 *         只被 UserView 调用,把原始请求加工成可直接展示的成品文本。
 * <p>
 * 设计思路:把"为展示准备数据"的逻辑(查询、规则判断、格式化)从视图剥离,
 *         助手可独立复用与测试;等级规则等业务规则变更时只改助手一处,视图零改动。
 * <p>
 * 适用场景:页面需要查询与加工数据时;
 *         对照 JSP+JSTL 的正确做法(计算挪进 JavaBean/标签,JSP 只留展示标签),
 *         以及 Thymeleaf/FreeMarker 中"模板外备数据"的思想。
 * <p>
 * 通俗理解:婚纱照修图师——修图、调色、排版这些"看不见的活"全由修图师(助手)在幕后做好,
 *         相框(视图)里拿到的是成品照片。
 */
public class UserHelper {

    /**
     * 准备用户页数据:模拟按请求参数查询用户资料,并加工成可直接展示的文本。
     * 职责:承担本页面全部业务加工(查询、规则判断、格式化),视图拿到即用。
     * @param request 本次请求,从中读取用户 id 与 vip 参数
     * @return 已加工好、可直接展示的用户信息文本
     */
    public String prepareData(Request request) {
        String id = request.getParam("id");
        // 加工 1:模拟查询数据库(真实项目里这里是 DAO/Service 查询)
        String name = (id == null) ? "未知用户" : "用户" + id;
        // 加工 2:按参数套用业务规则(vip=1 才是 VIP)
        String level = "普通会员";
        if ("1".equals(request.getParam("vip"))) {
            level = "VIP 会员";
        }
        // 加工 3:格式化拼接成展示文本
        return "用户名:" + name + " | 等级:" + level + " | 最近登录:2026-08-23 10:30";
    }
}
