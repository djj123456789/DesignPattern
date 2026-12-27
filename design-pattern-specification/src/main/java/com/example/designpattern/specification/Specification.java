package com.example.designpattern.specification;

/**
 * 【规格模式】（Specification，行为型）——规格接口：把"筛选规则"封装成对象，并支持 and/or/not 组合
 * <p>
 * 意图：把业务筛选规则（如"名字含手机""价格在区间内"）各自封装成独立对象，
 *      再像搭积木一样用 and/or/not 组合出复杂规则，规则可复用、可组合、可测试。
 * 角色：抽象规格（Specification），规格模式三大角色之一——所有规则的统一契约。
 * 类结构：泛型接口，核心方法 isSatisfiedBy(candidate) 回答"候选对象是否满足本规格"；
 *         组合方法 and/or/not 用 JDK 8 的接口默认方法（default method：写在接口里、
 *         自带方法体的方法，实现类不必重写）实现，内部构造组合规格对象返回。
 * 设计思路：把"规则"从"筛选逻辑"里抽出来变成一等公民（和普通对象一样可以传参、
 *         赋值、组合的东西）：规则单独定义、单独复用、单独测试；组合后形成的新规则
 *         仍然是一个规格对象，可以继续参与组合，规则能力无限堆叠。
 * 适用场景：商品筛选、订单校验、用户权限判定、报表过滤等"条件多且经常变化"的业务。
 * <p>
 * 【通俗理解】本接口就是"安检规则说明书"的统一样式：每张说明书只写一条规则
 * （"液体超过100毫升禁带"），但多张说明书可以用"并且/或者/取反"装订成一本
 * 新的说明书，新装订本本身又是一张合法说明书。安检员（筛选器）只认这个样式，
 * 所以给他哪本都能用，规则多复杂都能装订出来。
 */
public interface Specification<T> {

    /**
     * 判断候选对象是否满足本规格（模式核心方法：每个规格各自回答"符不符合我"）
     * @param candidate 待判断的候选对象
     * @return true 表示满足本规格，false 表示不满足
     */
    boolean isSatisfiedBy(T candidate);

    /**
     * 与另一个规格组合成"并且"关系：两个规格都满足才算满足
     * @param other 另一个规格
     * @return 新组合规格（本身也是 Specification，可继续参与组合）
     */
    default Specification<T> and(Specification<T> other) {
        return new AndSpecification<T>(this, other);
    }

    /**
     * 与另一个规格组合成"或者"关系：两个规格满足其一就算满足
     * @param other 另一个规格
     * @return 新组合规格（本身也是 Specification，可继续参与组合）
     */
    default Specification<T> or(Specification<T> other) {
        return new OrSpecification<T>(this, other);
    }

    /**
     * 对本规格取反：原来满足的变成不满足，反之亦然
     * @return 取反后的新规格（本身也是 Specification，可继续参与组合）
     */
    default Specification<T> not() {
        return new NotSpecification<T>(this);
    }
}
