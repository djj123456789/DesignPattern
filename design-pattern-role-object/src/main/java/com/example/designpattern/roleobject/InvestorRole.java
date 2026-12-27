package com.example.designpattern.roleobject;

/**
 * 【角色对象模式】（Role Object，架构类）——具体角色：投资者，持有核心对象，提供投资/赎回行为
 * 意图：把“一个人”与“一个人在各种场合扮演的角色”分开，领域行为装进角色马甲，动态挂到核心对象上。
 * 角色：具体角色（ConcreteRole）——投资者马甲。
 * 类结构：实现 Role，持有 CustomerCore 引用（构造器注入核心）；提供 invest/redeem 两个领域行为；
 *         由 Customer.addRole 挂载，被 RoleObjectDemo 通过 getRole(InvestorRole.class) 取出使用。
 * 设计思路：投资场景的行为全部封装在投资者角色类里，与借阅者角色互相独立——
 *         同一个核心对象可以同时挂上这两个角色（一个人既借书又投资），而核心类始终只有身份数据；
 *         新增场景（如“健身会员”）只需新增一个角色类，核心与既有角色零修改（开闭原则：对扩展开放、对修改关闭）。
 * 适用场景：证券/基金系统里的投资者建模；所有“投资类”行为集合。
 * 通俗理解：同一人（核心）在证券公司时披上“投资者马甲”（投资者角色）——投资、赎回全靠这件马甲；
 *         与“读者马甲”同时穿在身上也互不影响。
 */
public class InvestorRole implements Role {

    /** 角色围绕的核心对象：投资的是“张三”这个人（核心），而不是一个孤立的角色 */
    private final CustomerCore core;

    /**
     * 创建投资者角色并绑定核心对象（角色必须挂在某个人身上）
     * @param core 核心对象（客户身份证）
     */
    public InvestorRole(CustomerCore core) {
        this.core = core;
    }

    /**
     * 获取角色名称
     * @return "投资者"
     */
    @Override
    public String getRoleName() {
        return "投资者";
    }

    /**
     * 投资（投资者角色专属行为）
     * @param amount 投资金额（元）
     */
    public void invest(double amount) {
        System.out.println("  [投资者角色] " + core + " 投资 " + amount + " 元购买基金成功（投资行为由投资者角色提供，核心类没有投资方法）");
    }

    /**
     * 赎回（投资者角色专属行为）
     * @param amount 赎回金额（元）
     */
    public void redeem(double amount) {
        System.out.println("  [投资者角色] " + core + " 赎回 " + amount + " 元基金成功");
    }
}
