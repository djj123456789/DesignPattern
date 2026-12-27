package com.example.designpattern.dao;

/**
 * 【数据访问对象】(Data Access Object,J2EE 模式)——学生实体,数据访问层与业务层之间传递的数据载体。
 * <p>
 * 类结构:该实体在本模式中扮演"传输对象/数据模型"角色,
 * 被 StudentDaoImpl 内部持有(作为内存数据源元素)、被 DaoDemo 客户端读写,
 * 是 CRUD 操作与业务逻辑共同操作的唯一数据单元。
 * <p>
 * 设计思路:把"学生"这一业务概念建模成独立的 POJO,
 * DAO 接口的入参、返回值都以实体而非散字段出现,
 * 使数据访问层与业务层围绕统一的数据模型通信,避免字段级耦合。
 * <p>
 * 适用场景:任何需要以对象形式在持久层与业务层间传递数据的场景;
 * 对应实际框架中的 JPA @Entity、MyBatis 实体类/POJO、DTO 等。
 * <p>
 * 通俗理解:学生档案卡片——上面只写着学号和姓名。
 * 不管是教务处存档案、老师查档案还是改档案,
 * 大家手上传的都是这张卡片本身,而不是零散地说"学号是 1、名字是张三"。
 * 一张卡片打包好所有信息,谁用都方便。
 */
public class Student {

    /** 学生编号:充当内存数据源中的主键 */
    private int id;

    /** 学生姓名 */
    private String name;

    /**
     * 全参构造函数:一次创建即得到完整可用的学生对象。
     * @param id 学生编号
     * @param name 学生姓名
     */
    public Student(int id, String name) {
        this.id = id;
        this.name = name;
    }

    /**
     * 获取学生编号。
     * @return 学生编号
     */
    public int getId() {
        return id;
    }

    /**
     * 设置学生编号。
     * @param id 新的学生编号
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * 获取学生姓名。
     * @return 学生姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 设置学生姓名。
     * @param name 新的学生姓名
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 重写 toString:便于演示程序直接打印学生对象时输出可读内容,
     * 体现了实体类提供统一字符串表示形式的惯例。
     * @return 形如 Student[id=1, name=张三] 的字符串
     */
    @Override
    public String toString() {
        return "Student[id=" + id + ", name=" + name + "]";
    }
}
