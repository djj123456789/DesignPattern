package com.example.designpattern.specification;

/**
 * 【规格模式】（Specification，行为型）——价格规格：商品价格落在 [最低价, 最高价] 区间即满足
 * <p>
 * 意图：把业务筛选规则封装成可组合的对象，对候选对象统一问"你符不符合"。
 * 角色：具体规格（Concrete Specification），规格模式三大角色之一——一条原子规则。
 * 类结构：实现 Specification&lt;Product&gt; 接口，持有价格区间上下限（构造时传入）；
 *         isSatisfiedBy() 判断商品价格是否落在闭区间内（闭区间：两端都包含）。
 *         它是"叶子"规格——不依赖其他规格，可单独使用，也可被 and/or/not 组合。
 * 设计思路：一条规则一个类，规则作为数据（区间端点）与判断逻辑（大小比较）的封装；
 *         促销活动改价格区间时只改这一个类的构造参数，筛选流程零改动。
 * 适用场景：按价格区间筛选（如"1000~5000 元的手机"）、库存区间、评分区间等范围条件。
 * <p>
 * 【通俗理解】本类就是一张"安检说明书：价格在X到Y之间的商品要检查"。
 * 区间端点（1000、5000）是规则数据，大小比较是规则逻辑——
 * 换一张填了新区间的说明书，检查动作还是一样的。
 */
public class PriceSpecification implements Specification<Product> {

    /** 价格区间下限（含） */
    private final double minPrice;

    /** 价格区间上限（含） */
    private final double maxPrice;

    /**
     * 构造价格区间规格
     * @param minPrice 价格下限（含）
     * @param maxPrice 价格上限（含）
     */
    public PriceSpecification(double minPrice, double maxPrice) {
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
    }

    /**
     * 判断商品价格是否落在区间内（闭区间，两端都包含）
     * @param candidate 候选商品
     * @return 价格在 [minPrice, maxPrice] 内返回 true，否则 false
     */
    @Override
    public boolean isSatisfiedBy(Product candidate) {
        return candidate.getPrice() >= minPrice && candidate.getPrice() <= maxPrice;
    }
}
