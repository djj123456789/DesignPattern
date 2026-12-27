package com.example.designpattern.identitymap;

/**
 * 【身份映射】（Identity Map，架构类）——业务实体：用户（故意不重写 equals/hashCode，保留"对象身份"语义）
 * 角色：领域对象（Domain Object），身份映射模式中被缓存/被查找的对象。
 * 类结构：只有 id/name/age 三个字段与读取方法，没有任何缓存或存储代码；
 *         刻意不重写 equals/hashCode——这样 hashCode 就是 JVM 按内存地址算出的"身份指纹"，
 *         不同对象必然不同 hashCode，方便演示"同一实例 vs 不同实例"。
 * 设计思路：身份映射关心的是"对象身份"（identity，对象在内存中的唯一身份）——
 *         同一个 id 的实体在同一会话（session，一次业务交互的完整过程）内应当
 *         始终是同一个对象实例，这样业务代码对它的修改才能被一致地感知；
 *         若每次查库都 new 一个新对象，同一 id 就有多个"分身"，谁改了谁别人不知道。
 * 适用场景：Hibernate/JPA 一级缓存（Session 级缓存）中的实体即按此原则管理；
 *         数据库事务中"同一行数据在一个事务里对应同一个实体对象"也依赖身份映射。
 * 通俗理解：就像"花名册上同一个人只有一个名字"——张三就是张三，
 *         不能因为多问了几次就变成两个不同的张三（两个对象实例）；
 *         hashCode 相当于人的指纹，两次查出来指纹相同，说明是同一个人。
 */
public class User {

    /** 用户 id（主键，身份映射按它缓存） */
    private final int id;

    /** 用户名称 */
    private final String name;

    /** 用户年龄 */
    private final int age;

    /**
     * 构造用户实体
     * @param id   用户 id
     * @param name 用户名称
     * @param age  用户年龄
     */
    public User(int id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
    }

    /**
     * 读取用户 id
     * @return 用户 id
     */
    public int getId() {
        return id;
    }

    /**
     * 读取用户名称
     * @return 用户名称
     */
    public String getName() {
        return name;
    }

    /**
     * 读取用户年龄
     * @return 用户年龄
     */
    public int getAge() {
        return age;
    }

    /**
     * 输出实体内容（演示中结合 hashCode 比对"身份"）
     * @return 形如 User{id=1, name=张三, age=25} 的字符串
     */
    @Override
    public String toString() {
        return "User{id=" + id + ", name=" + name + ", age=" + age + "}";
    }
}
