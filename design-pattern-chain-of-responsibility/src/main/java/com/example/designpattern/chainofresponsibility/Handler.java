package com.example.designpattern.chainofresponsibility;

/**
 * 【责任链模式】（Chain of Responsibility，行为型）——抽象处理者 Handler
 * 意图：使多个对象都有机会处理请求，从而避免请求的发送者和接收者之间的耦合关系。
 * 角色：抽象处理者（Handler），责任链中的节点模板。
 * 类结构：持有指向"下一个处理者"的引用 next，从而把多个处理者串成一条链；
 *         子类（具体处理者）继承本类并实现 handleRequest，在自身无法处理时调用
 *         next.handleRequest(...) 把请求沿链继续向下传递；调用方（如
 *         ChainOfResponsibilityDemo）只持有链头引用，不关心后续由谁处理。
 * 设计思路：请求发送者无需知道哪个对象最终处理请求，处理者之间也互不感知对方
 *         的具体类型（仅依赖抽象 Handler），解决"请求发送者与接收者强耦合、
 *         处理逻辑写死在 if-else 里难以扩展"的痛点；新增/调整处理者只需在链上
 *         增删节点，不影响其他代码。
 * 适用场景：一个请求有多个候选处理者且无法预先确定由谁处理、处理者需要动态
 *         指定或调整顺序（如请假审批流、Web 过滤器链、日志分级输出）时使用。
 * 通俗理解：本类就是"层层审批请假条"里的那份统一规则模板——不管经理还是
 *         总监，都照同一套流程办事：能批就批，批不了就沿 next 往上递。它是
 *         抽象类（不能直接 new、留给子类实现具体细节的模板类），只规定两条
 *         纪律："必须攥着下一个审批人的引用"和"必须会处理请求"，具体的审批
 *         标准由经理/总监/总经理这些子类各自填写。
 */
public abstract class Handler {

    /** 下一个处理者：构成责任链的关键引用 */
    protected Handler next;

    /**
     * 设置下一个处理者，并返回 next 自身，以支持链式调用（setNext().setNext()...）。
     *
     * @param next 链上的下一个处理者
     * @return 返回 next（新接入的节点）而非 this——只有返回 next，链式调用
     *         a.setNext(b).setNext(c) 才会把 c 接在 b 后面、组装成 a→b→c；
     *         若返回 this，第二次 setNext 会覆盖第一次的 next，b 就被跳过了
     *         （这是责任链实现里最常见的坑）
     */
    public Handler setNext(Handler next) {
        this.next = next;
        return next;
    }

    /**
     * 处理请假请求的抽象方法，由具体处理者实现审批逻辑。
     * 约定：能处理则就地处理并终止传递；不能处理则转交 next。
     * 白话：客户端只对着抽象类型 Handler 调用这个方法，真正运行时由链上各节点
     *       按各自权限执行——同一个方法名，不同对象表现不同，这就是多态，
     *       也是"请求发送者不认识具体处理者"的机制来源。
     *
     * @param days 请假天数（请求内容）
     */
    public abstract void handleRequest(int days);
}
