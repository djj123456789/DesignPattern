package com.example.designpattern.queryobject;

/**
 * 【查询对象模式】（Query Object，架构类）——实体：被查询的用户，持有业务字段
 * 意图：承载被查询数据的字段，查询条件围绕这些字段展开。
 * 角色：实体（Entity），查询对象模式中的"被查询目标"。
 * 类结构：被 UserRepository 装入内存集合、被 Query.matches(User) 逐个判断是否命中；
 *         实体本身不包含任何查询逻辑。
 * 设计思路：实体只存数据，查询逻辑全部外移到查询对象 Query 中，
 *         两者解耦后实体可以自由增删字段，查询条件的组织方式不受实体影响。
 * 适用场景：任何"围绕一批实体做条件筛选"的场景；
 *          真实框架对照 JPA 实体、MyBatis 的 POJO 入参。
 * 通俗理解：用户实体就是档案袋里的一张张人员卡片——卡片上只写基本信息（id/姓名/年龄/城市），
 *         至于"哪些卡片符合条件"，那是查询对象拿着筛选标准逐张核对的事，卡片本身不管。
 */
public class User {

    /** 用户编号 */
    private final int id;
    /** 姓名 */
    private final String name;
    /** 年龄 */
    private final int age;
    /** 所在城市 */
    private final String city;

    /**
     * 构造用户实体
     * @param id   用户编号
     * @param name 姓名
     * @param age  年龄
     * @param city 所在城市
     */
    public User(int id, String name, int age, String city) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.city = city;
    }

    /**
     * 读取用户编号
     * @return 用户编号
     */
    public int getId() {
        return id;
    }

    /**
     * 读取姓名
     * @return 姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 读取年龄
     * @return 年龄
     */
    public int getAge() {
        return age;
    }

    /**
     * 读取所在城市
     * @return 所在城市
     */
    public String getCity() {
        return city;
    }
}
