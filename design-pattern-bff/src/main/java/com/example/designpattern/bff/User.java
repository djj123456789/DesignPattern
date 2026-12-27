package com.example.designpattern.bff;

/**
 * 【BFF 模式】(Backend for Frontend，云原生架构类)——用户数据模型：通用后端返回的全量用户信息
 * <p>
 * 角色：数据模型（被 BFF 裁剪聚合的"原材料"，本身不是 BFF 模式的主角）。
 * 类结构：User 持有 id/昵称/邮箱/手机号/收货地址/注册时间六个全量字段，
 *         只提供 getter（只读），由通用后端 UserService 创建并返回，
 *         随后被 MobileBff（裁剪成精简响应）与 WebBff（全量聚合）分别消费。
 * 设计思路：通用后端面向所有客户端提供一份"全家桶"数据，不关心哪个前端用哪些字段；
 *         不同前端需要不同字段子集的差异，全部由各自专属的 BFF 拦在外面消化。
 * 适用场景：真实项目中的用户中心、订单中心等通用微服务返回的实体模型（如 Spring Cloud
 *         微服务体系中各基础服务返回的 DTO）。
 * 通俗理解：用户数据就像自助餐后厨端出的"全家桶套餐"——鸡腿、薯条、可乐、汉堡全都有；
 *         手机端顾客只想要鸡腿和可乐，网页端顾客想全部都要，BFF（专属取餐台）负责按口味分装。
 */
public class User {

    /** 用户 id（唯一标识） */
    private final long id;

    /** 昵称 */
    private final String nickname;

    /** 邮箱 */
    private final String email;

    /** 手机号 */
    private final String phone;

    /** 收货地址 */
    private final String address;

    /** 注册时间 */
    private final String registerTime;

    /**
     * 构造一个用户（全部字段一次给齐，创建后不可修改）
     * @param id           用户 id
     * @param nickname     昵称
     * @param email        邮箱
     * @param phone        手机号
     * @param address      收货地址
     * @param registerTime 注册时间
     */
    public User(long id, String nickname, String email, String phone, String address, String registerTime) {
        this.id = id;
        this.nickname = nickname;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.registerTime = registerTime;
    }

    /**
     * 获取用户 id
     * @return 用户 id
     */
    public long getId() {
        return id;
    }

    /**
     * 获取昵称
     * @return 昵称
     */
    public String getNickname() {
        return nickname;
    }

    /**
     * 获取邮箱
     * @return 邮箱
     */
    public String getEmail() {
        return email;
    }

    /**
     * 获取手机号
     * @return 手机号
     */
    public String getPhone() {
        return phone;
    }

    /**
     * 获取收货地址
     * @return 收货地址
     */
    public String getAddress() {
        return address;
    }

    /**
     * 获取注册时间
     * @return 注册时间
     */
    public String getRegisterTime() {
        return registerTime;
    }
}
