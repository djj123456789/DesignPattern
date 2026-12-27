package com.example.designpattern.layers;

/**
 * 【分层架构模式】（Layers，架构类）——表现层：系统对外的"门面"，只负责接收请求、转发业务层、输出结果
 * <p>
 * 意图：把系统按职责纵向切成若干层，每层只依赖紧邻的下一层（不允许跨层调用），
 *      让职责清晰、各层可独立替换，是绝大多数企业应用的基础骨架。
 * 角色：表现层（Presentation Layer）——三层架构的最上层，离用户最近，不碰业务规则、不碰数据。
 * 类结构：持有业务层 BusinessLayer 的引用（只依赖下一层）；
 *         被演示客户端 LayersDemo 调用；本层不认识也不持有数据访问层（这就是"不允许跨层乱串"）。
 * 设计思路：表现层对外的动作只有"收请求 → 交业务层 → 报结果"，
 *         业务成败由业务层决定，本层只负责如实转述——将来换成 Web 界面或命令行界面，只改本层。
 * 适用场景：任何面向用户/外部系统的入口层（命令行、Web 页面、REST 接口等）。
 * Spring 对照：Spring MVC 中的 Controller 就是本层角色的工业实现——只做参数接收、
 *         结果返回，业务逻辑委托给 Service，绝不直接操作 DAO/数据库。
 * 通俗理解：写字楼里的"前台"——客户（调用方）只跟前台打交道，前台把申请转给业务部门，
 *         结果出来再转述给客户；前台不认识档案室，业务员也不让客户直接闯进业务部门。
 */
public class PresentationLayer {

    /** 下一层：业务层（本层只依赖这一层，不越层访问数据层） */
    private final BusinessLayer businessLayer;

    /**
     * 创建表现层：注入下一层的业务层
     * @param businessLayer 业务层（表现层处理请求的唯一通道）
     */
    public PresentationLayer(BusinessLayer businessLayer) {
        this.businessLayer = businessLayer;
    }

    /**
     * 处理存款请求：接收 → 转发业务层 → 输出结果
     * 职责说明：表现层只做"收发与转述"，存款成不成由业务层的规则说了算
     * @param user   用户名
     * @param amount 存款金额（元）
     */
    public void handleDeposit(String user, double amount) {
        System.out.println("  [表现层] 收到存款请求：用户「" + user + "」金额 " + amount + " 元");
        boolean success = businessLayer.deposit(user, amount);
        System.out.println("  [表现层] 向客户端返回结果：" + (success ? "存款成功" : "存款失败"));
    }

    /**
     * 处理查询请求：接收 → 转发业务层 → 输出结果
     * @param user 用户名
     */
    public void handleQuery(String user) {
        System.out.println("  [表现层] 收到查询请求：用户「" + user + "」");
        double balance = businessLayer.queryBalance(user);
        System.out.println("  [表现层] 向客户端返回结果：余额 " + balance + " 元");
    }
}
