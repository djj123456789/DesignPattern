package com.example.designpattern.specification;

/**
 * 【规格模式】（Specification，行为型）——或者规格：左右两个子规格满足其一就算满足
 * <p>
 * 意图：把业务筛选规则封装成可组合的对象，用 and/or/not 拼出复杂规则。
 * 角色：复合规格（Composite Specification），规格模式三大角色之一——组合体。
 * 类结构：泛型组合类，持有左右两个子规格；isSatisfiedBy() 里对两个子规格
 *         的结果做逻辑或运算（||）；本身仍是 Specification，可无限嵌套组合。
 * 设计思路：复合规格把判断委托给子规格，自己只负责"如何综合两个结果"；
 *         "手机 或 高价"与"手机 且 高价"只差一个组合类，同一批原子规则
 *         换个组合方式就是新规则——规则复用由此而来。
 * 适用场景：任一条件满足即可的筛选（如"自营 或 旗舰店""降价 或 有赠品"）。
 * <p>
 * 【通俗理解】本类就是安检处的"任意窗口"：左、右两个窗口任一个放行就算过。
 * 它自己不发明规则，只负责把两位检查员的结果用"或者"缝合起来。
 */
public class OrSpecification<T> implements Specification<T> {

    /** 左子规格 */
    private final Specification<T> left;

    /** 右子规格 */
    private final Specification<T> right;

    /**
     * 构造"或者"复合规格
     * @param left  左子规格
     * @param right 右子规格
     */
    public OrSpecification(Specification<T> left, Specification<T> right) {
        this.left = left;
        this.right = right;
    }

    /**
     * 两个子规格满足其一就算满足
     * @param candidate 候选对象
     * @return 左、右子规格任一满足返回 true，否则 false
     */
    @Override
    public boolean isSatisfiedBy(T candidate) {
        return left.isSatisfiedBy(candidate) || right.isSatisfiedBy(candidate);
    }
}
