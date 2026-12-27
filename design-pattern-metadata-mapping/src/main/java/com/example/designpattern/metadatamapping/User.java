package com.example.designpattern.metadatamapping;

/**
 * 【元数据映射模式】(Metadata Mapping,PoEAA 架构类)——用户实体:字段名与数据库列名故意不一致的数据对象
 * 角色:实体(Entity)——映射的源/目标对象,由 MetadataMapper 与数据库行互相转换。
 * 类结构:id→user_id、name→user_name、age→user_age 三处"字段名 ≠ 列名"的对照(注解值=列名);
 *         remark 字段故意不标注解,用来演示"无注解时默认用字段名当列名"的兜底规则。
 * 设计思路:真实开发中 Java 字段习惯驼峰命名(name)、数据库列习惯下划线命名(user_name),
 *         两者不一致是常态;把这些差异声明成字段上的注解,而不是散落在 SQL 字符串里,
 *         映射规则就近贴在字段旁,一目了然且能被通用映射器统一读取。
 * 适用场景:JPA 实体上 @Column(name = "user_name") 的写法即本类演示内容的原版;
 *         MyBatis 的 XML resultMap 也承担同样的"字段-列"对照职责。
 * 通俗理解:自动挡汽车的挡位标签——每个挡杆位置(字段)旁边贴一张小标签(注解)
 *         写着"对应变速箱哪个挡(数据库列)",司机(映射器)看标签就能正确换挡。
 */
public class User {

    /** 用户编号:对应数据库列 user_id(字段名 id 与列名不一致,靠注解对照) */
    @ColumnMapping("user_id")
    private int id;

    /** 用户姓名:对应数据库列 user_name */
    @ColumnMapping("user_name")
    private String name;

    /** 用户年龄:对应数据库列 user_age */
    @ColumnMapping("user_age")
    private int age;

    /** 备注:故意不标注解——映射器兜底用字段名 remark 当列名 */
    private String remark;

    /**
     * 无参构造:反射创建实例(fromRow)需要它
     */
    public User() {
    }

    /**
     * 全参构造:一次填好全部字段
     * @param id 用户编号
     * @param name 用户姓名
     * @param age 用户年龄
     * @param remark 备注
     */
    public User(int id, String name, int age, String remark) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.remark = remark;
    }

    /**
     * 获取用户编号
     * @return 用户编号
     */
    public int getId() {
        return id;
    }

    /**
     * 设置用户编号
     * @param id 新的用户编号
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * 获取用户姓名
     * @return 用户姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 设置用户姓名
     * @param name 新的用户姓名
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 获取用户年龄
     * @return 用户年龄
     */
    public int getAge() {
        return age;
    }

    /**
     * 设置用户年龄
     * @param age 新的用户年龄
     */
    public void setAge(int age) {
        this.age = age;
    }

    /**
     * 获取备注
     * @return 备注
     */
    public String getRemark() {
        return remark;
    }

    /**
     * 设置备注
     * @param remark 新的备注
     */
    public void setRemark(String remark) {
        this.remark = remark;
    }

    /**
     * 重写 toString:便于演示时打印实体内容、比对"往返映射"结果
     * @return 形如 User[id=1, name=张三, age=30, remark=爱吃辣] 的字符串
     */
    @Override
    public String toString() {
        return "User[id=" + id + ", name=" + name + ", age=" + age + ", remark=" + remark + "]";
    }
}
