package com.example.designpattern.strategy;

/**
 * 【策略模式】（Strategy，行为型）——环境类：支付上下文，持有支付策略并把支付动作委托给它
 * <p>
 * 意图：定义算法族分别封装起来，让它们之间可以互相替换，使算法的变化独立于使用它的客户。
 * 角色：环境类（Context，上下文：持有当前策略并把它用起来的容器），策略模式三大角色之一。
 * 类结构：持有 PaymentStrategy 接口引用，同时提供构造注入与 setter 注入两种策略绑定方式；
 *         被客户端（StrategyDemo）调用 executePay()，内部转发（委托：上下文自己不实现支付逻辑，
 *         只把请求原样交给当前策略处理）给当前策略的 pay()。
 * 设计思路：环境类只面向抽象策略编程（只依赖 PaymentStrategy 接口类型，不依赖任何具体策略类），
 *         不包含任何具体支付逻辑；运行时替换策略对象即可切换支付渠道，客户端无需修改环境类代码。
 * 适用场景：支付金额、优惠规则等"算法可变、调用方式稳定"的场景。
 * Spring 对照：Spring 中同一接口有多个实现 bean 时，可通过 @Qualifier("alipayStrategy")
 *             指定或 @Primary 优先注入其中之一（策略的选择注入）；
 *             Spring 内部也大量使用策略，如 ResourceLoader 组合多个资源策略
 *             （ClassPathResource / FileSystemResource / UrlResource）按前缀解析资源位置。
 * <p>
 * 通俗理解：本类就是那位收银员——手里拿着哪个付款方式（持有哪个策略对象），就按哪个
 *         方式收钱；顾客想从支付宝换成微信，只需递上一张新卡（setStrategy 换个策略对象），
 *         收银员本人和收银动作完全不用变。客户端（发起人）也只需说一句"走"
 *         （调用 executePay 付钱），不必关心具体是哪张卡、哪个渠道在结算。
 */
public class PaymentContext {

    /** 当前支付策略：运行时可按需替换（动态替换：运行时改换当前使用的对象，不用改代码），面向 PaymentStrategy 接口编程 */
    private PaymentStrategy strategy;

    /**
     * 构造注入策略：创建上下文的同时确定初始支付渠道
     * @param strategy 初始使用的支付策略
     */
    public PaymentContext(PaymentStrategy strategy) {
        // 接收策略对象：把传入的支付方式保存为"当前策略"（为什么：上下文自己不写支付逻辑，
        // 手里必须先持有策略对象，后续 executePay() 才能把支付请求转发给它）
        this.strategy = strategy;
    }

    /**
     * setter 注入策略：运行时可随时切换支付渠道（策略模式"算法可替换"的关键）
     * @param strategy 要切换到的支付策略
     */
    public void setStrategy(PaymentStrategy strategy) {
        // 接收策略对象：换掉手里原有的策略（为什么：上下文只负责转发，换了对象就等于
        // 换了支付渠道，本类代码一行都不用改——策略模式"可替换"的关键动作）
        this.strategy = strategy;
    }

    /**
     * 执行支付：把支付动作委托给当前策略对象执行
     * @param amount 支付金额（元）
     */
    public void executePay(double amount) {
        // 委托：环境类不关心具体渠道，由当前策略对象的多态实现完成支付
        strategy.pay(amount);
    }
}
