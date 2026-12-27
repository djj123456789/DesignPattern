package com.example.designpattern.ambassador;

/**
 * 【大使模式】(Ambassador，云原生架构类)——客户端：只认识大使，与远程服务零接触
 * <p>
 * 角色：客户端（Client）——大使模式三大角色之一。
 * 类结构：Client 只持有 AmbassadorProxy 一个依赖（构造注入），doBusiness 发起业务请求时
 *         直接委托给大使，代码里不出现 RemoteService 的任何痕迹。
 * 设计思路：客户端面向大使编程——它不知道自己调的服务在哪、有多慢、会不会失败，
 *         也不需要写 try-catch 重试或打日志；这正是"关注点分离"（把业务逻辑与
 *         网络杂务拆开）的体现：客户端只关心业务，网络杂务全部外包给大使。
 * 适用场景：任何需要调用远程服务的业务代码（下单调用库存服务、注册调用风控服务等）。
 * 通俗理解：本类就是出国办事的本国公民——有事只去大使馆（大使）办，
 *         不需要会外语（不用懂远程协议细节）、不需要自己找门路（不用写重试），
 *         使馆全权代劳。
 */
public class Client {

    /** 大使（客户端唯一的"对外窗口"） */
    private final AmbassadorProxy ambassador;

    /**
     * 构造客户端（只注入大使，不认识远程服务）
     * @param ambassador 客户端依赖的大使代理
     */
    public Client(AmbassadorProxy ambassador) {
        this.ambassador = ambassador;
    }

    /**
     * 发起业务请求：客户端只与大使打交道，日志/重试/统计等杂务全部由大使包办
     * @param request 业务请求内容
     * @return 远程服务的应答字符串
     */
    public String doBusiness(String request) {
        System.out.println("【客户端】发起业务请求：" + request + "（客户端只认识大使，不认识远程服务）");
        return ambassador.call(request);
    }
}
