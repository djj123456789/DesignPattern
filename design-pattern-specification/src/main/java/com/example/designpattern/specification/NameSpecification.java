package com.example.designpattern.specification;

/**
 * 【规格模式】（Specification，行为型）——名称规格：商品名包含指定关键词即满足
 * <p>
 * 意图：把业务筛选规则封装成可组合的对象，对候选对象统一问"你符不符合"。
 * 角色：具体规格（Concrete Specification），规格模式三大角色之一——一条原子规则。
 * 类结构：实现 Specification&lt;Product&gt; 接口，持有关键词 keyword（构造时传入）；
 *         isSatisfiedBy() 判断商品名是否包含关键词。它是"叶子"规格——
 *         不再依赖其他规格，可单独使用，也可被 and/or/not 组合成复合规格。
 * 设计思路：一条规则一个类，规则作为数据（关键词）与判断逻辑（包含关系）的封装；
 *         规则细节变化时只改这一个类，不影响其他规格与筛选流程。
 * 适用场景：按名称模糊匹配的场景（如搜索框输入"手机"匹配商品）。
 * <p>
 * 【通俗理解】本类就是一张"安检说明书：包装上印有XX字样的商品要检查"。
 * 上面填的关键词（手机）就是规则数据，检查动作（看名字里有没有这个词）
 * 就是规则逻辑——一张纸只干一件事，清清楚楚。
 */
public class NameSpecification implements Specification<Product> {

    /** 关键词：商品名包含它即满足本规格 */
    private final String keyword;

    /**
     * 构造名称规格
     * @param keyword 商品名需包含的关键词
     */
    public NameSpecification(String keyword) {
        this.keyword = keyword;
    }

    /**
     * 判断商品名是否包含关键词
     * @param candidate 候选商品
     * @return 商品名包含关键词返回 true，否则 false
     */
    @Override
    public boolean isSatisfiedBy(Product candidate) {
        return candidate.getName() != null && candidate.getName().contains(keyword);
    }
}
