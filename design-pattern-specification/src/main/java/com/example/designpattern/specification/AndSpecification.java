package com.example.designpattern.specification;

/**
 * 【规格模式】（Specification，行为型）——并且规格：左右两个子规格同时满足才算满足
 * <p>
 * 意图：把业务筛选规则封装成可组合的对象，用 and/or/not 拼出复杂规则。
 * 角色：复合规格（Composite Specification），规格模式三大角色之一——组合体。
 * 类结构：泛型组合类，持有左右两个子规格；isSatisfiedBy() 里对两个子规格
 *         的结果做逻辑与运算（&amp;&amp;）；本身仍是 Specification，可无限嵌套组合。
 * 设计思路：组合模式（把对象组合成树形结构、整体与部分统一对待）与规格模式的结合——
 *         复合规格把判断委托给子规格，自己只负责"如何综合两个结果"，
 *         规则树可以任意深：A.and(B).or(C).not()... 结果依旧是一个规格对象。
 * 适用场景：多条件同时满足的筛选（如"华为 且 价格区间 且 有货"）。
 * <p>
 * 【通俗理解】本类就是安检处的"双人联合检查站"：左检票员查左条件，
 * 右检票员查右条件，两个人都放行才算过。它自己不发明规则，
 * 只负责把两位检查员的结果用"并且"缝合起来。
 */
public class AndSpecification<T> implements Specification<T> {

    /** 左子规格 */
    private final Specification<T> left;

    /** 右子规格 */
    private final Specification<T> right;

    /**
     * 构造"并且"复合规格
     * @param left  左子规格
     * @param right 右子规格
     */
    public AndSpecification(Specification<T> left, Specification<T> right) {
        this.left = left;
        this.right = right;
    }

    /**
     * 两个子规格都满足才算满足
     * @param candidate 候选对象
     * @return 左、右子规格同时满足返回 true，否则 false
     */
    @Override
    public boolean isSatisfiedBy(T candidate) {
        return left.isSatisfiedBy(candidate) && right.isSatisfiedBy(candidate);
    }
}
