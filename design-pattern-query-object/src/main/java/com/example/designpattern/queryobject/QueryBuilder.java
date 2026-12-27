package com.example.designpattern.queryobject;

/**
 * 【查询对象模式】（Query Object，架构类）——查询构建器：以流式风格一步步组装查询条件
 * 意图：用链式调用（流式接口：每个方法都返回对象自身，让调用可以一个点接一个点地串起来）
 *      直观地拼装查询条件，避免"一长串构造参数分不清哪个是哪个"。
 * 角色：构建器（Builder），为查询对象模式提供更易读的组装方式。
 * 类结构：持有与 Query 一一对应的条件字段；被 QueryObjectDemo 链式调用
 *         whereNameContains(...).minAge(...).maxAge(...).inCity(...).build() 生成 Query；
 *         与直接 new Query(...) 构成两种组装变体的对比。
 * 设计思路：查询条件越多，构造参数越难读——直接 new Query("张", 20, 40, "北京") 里
 *         每个参数是什么意思只能靠数位置；构建器把每个参数变成一个"会说话的方法名"，
 *         读代码时条件一目了然，且构建过程可以按需省略任何条件（可选参数友好）。
 * 适用场景：条件多且多为可选的查询组装；真实框架对照 MyBatis-Plus 的 QueryWrapper、
 *          JPA Criteria API 的 CriteriaBuilder。
 * 通俗理解：构建器就是奶茶店的点单话术——"要一杯奶茶，加珍珠、少糖、去冰"，
 *         一句接一句地说（链式调用），说到哪算哪、没说到的就默认不要，
 *         比"奶茶 1 杯、珍珠 1 份、糖 3 分、冰 0"这种填表式写法好懂得多。
 */
public class QueryBuilder {

    /** 姓名包含子串（未设置时为 null，表示不筛选） */
    private String nameContains;
    /** 最小年龄（未设置时为 -1，表示不限） */
    private int minAge = -1;
    /** 最大年龄（未设置时为 -1，表示不限） */
    private int maxAge = -1;
    /** 城市（未设置时为 null，表示不筛选） */
    private String city;

    /**
     * 设置"姓名包含"条件（流式构建：返回 this 以便继续链式调用）
     * @param nameContains 姓名需要包含的子串
     * @return 本构建器自身，支持链式调用
     */
    public QueryBuilder whereNameContains(String nameContains) {
        this.nameContains = nameContains;
        return this; // 返回自身（return this）是流式接口的关键：让下一个方法能继续在这个对象上调用
    }

    /**
     * 设置"最小年龄"条件
     * @param minAge 最小年龄（包含）
     * @return 本构建器自身，支持链式调用
     */
    public QueryBuilder minAge(int minAge) {
        this.minAge = minAge;
        return this;
    }

    /**
     * 设置"最大年龄"条件
     * @param maxAge 最大年龄（包含）
     * @return 本构建器自身，支持链式调用
     */
    public QueryBuilder maxAge(int maxAge) {
        this.maxAge = maxAge;
        return this;
    }

    /**
     * 设置"城市"条件
     * @param city 城市（完全相等才算命中）
     * @return 本构建器自身，支持链式调用
     */
    public QueryBuilder inCity(String city) {
        this.city = city;
        return this;
    }

    /**
     * 完成组装：把构建器里攒好的条件打包成不可变的查询对象
     * @return 组装完成的 Query（之后查询对象不可再改，可放心复用）
     */
    public Query build() {
        // 把四个条件字段一次性打包进 Query——Query 的字段全是 final（不可变），
        // 一旦建好就不会被偷偷改掉，因此可以安全地在多处复用
        return new Query(nameContains, minAge, maxAge, city);
    }
}
