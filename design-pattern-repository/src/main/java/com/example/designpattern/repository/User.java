package com.example.designpattern.repository;

/**
 * 【仓储模式】（Repository，架构/持久层常用模式）——用户实体：仓储中保存与查询的数据单元
 * <p>
 * 职责：承载"用户"这一业务概念的全部字段，是仓储与客户端之间传递的数据载体。
 * <p>
 * 角色：实体（Entity）——本模式中的数据模型角色。
 * <p>
 * 类结构：包含 id（主键）、name（姓名）、age（年龄）三个字段及其读写方法；
 * 被 InMemoryUserRepository 内部持有（作为内存数据源元素），
 * 被客户端（RepositoryDemo）读写，是存取操作与查询结果共同使用的数据单元。
 * <p>
 * 设计思路：把"用户"建模成独立的 POJO（只有字段和读写方法的简单 Java 对象），
 * 仓储接口的入参、返回值都以实体而非散字段出现，
 * 使客户端与仓储围绕统一的数据模型通信，避免字段级耦合。
 * <p>
 * 适用场景：任何需要以对象形式在持久层与业务层之间传递数据的场景；
 * 对应实际框架中的 JPA @Entity、MyBatis 实体类等。
 * <p>
 * 通俗理解：用户档案卡片——上面写着编号、姓名、年龄。
 * 不管是入库、查档还是改档，大家手上传的都是这张卡片本身，
 * 而不是零散地报"编号 1、名字张三、30 岁"三个数。
 * 一张卡片打包好所有信息，谁用都方便。
 */
public class User {

    /** 用户编号：充当内存数据源中的主键 */
    private int id;

    /** 用户姓名 */
    private String name;

    /** 用户年龄 */
    private int age;

    /**
     * 全参构造函数：一次创建即得到完整可用的用户对象。
     * @param id 用户编号
     * @param name 用户姓名
     * @param age 用户年龄
     */
    public User(int id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
    }

    /**
     * 获取用户编号。
     * @return 用户编号
     */
    public int getId() {
        return id;
    }

    /**
     * 设置用户编号。
     * @param id 新的用户编号
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * 获取用户姓名。
     * @return 用户姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 设置用户姓名。
     * @param name 新的用户姓名
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 获取用户年龄。
     * @return 用户年龄
     */
    public int getAge() {
        return age;
    }

    /**
     * 设置用户年龄。
     * @param age 新的用户年龄
     */
    public void setAge(int age) {
        this.age = age;
    }

    /**
     * 重写 toString：便于演示程序直接打印用户对象时输出可读内容。
     * @return 形如 User[id=1, name=张三, age=30] 的字符串
     */
    @Override
    public String toString() {
        return "User[id=" + id + ", name=" + name + ", age=" + age + "]";
    }
}
