package com.example.designpattern.specification;

/**
 * 【规格模式】（Specification，行为型）——取反规格：子规格的结果反过来，满足变不满足、不满足变满足
 * <p>
 * 意图：把业务筛选规则封装成可组合的对象，用 and/or/not 拼出复杂规则。
 * 角色：复合规格（Composite Specification），规格模式三大角色之一——组合体。
 * 类结构：泛型组合类，持有单个子规格；isSatisfiedBy() 里对子规格的结果
 *         做逻辑非运算（!）；本身仍是 Specification，可无限嵌套组合。
 * 设计思路：取反让"排除法"筛选变得自然——想找"非手机"商品，不必新写规则类，
 *         把现成的"手机"规则翻个面（not）即可，规则复用由此而来。
 * 适用场景：排除类筛选（如"非下架商品""不包含敏感词"）。
 * <p>
 * 【通俗理解】本类就是安检处的"反向通道"：别处检查"什么不许进"，
 * 这里反过来——只有"不符合某条规则"的才放行。把一张规则说明书翻个面贴上去，
 * 检查动作一模一样，结论正好相反。
 */
public class NotSpecification<T> implements Specification<T> {

    /** 被取反的子规格 */
    private final Specification<T> target;

    /**
     * 构造"取反"复合规格
     * @param target 被取反的子规格
     */
    public NotSpecification(Specification<T> target) {
        this.target = target;
    }

    /**
     * 子规格满足算不满足，子规格不满足算满足（逻辑非）
     * @param candidate 候选对象
     * @return 子规格不满足返回 true，子规格满足返回 false
     */
    @Override
    public boolean isSatisfiedBy(T candidate) {
        return !target.isSatisfiedBy(candidate);
    }
}
