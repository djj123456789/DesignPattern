package com.example.designpattern.layersupertype;

/**
 * 【层超类型模式】（Layer Supertype，PoEAA 架构模式）——用户实体：继承层超类型，只写自己特有的字段
 * <p>
 * 职责：表达"用户"这个实体，除继承自 BaseEntity 的编号与 equals/hashCode/toString 外，
 * 只声明自己特有的姓名与年龄——公共代码一行都不重复写。
 * <p>
 * 角色：具体实体（Concrete Entity）——层超类型的子类之一，与 Order 同层。
 * <p>
 * 类结构：继承 BaseEntity，新增 name/age 两个字段 + getter + 重写 toString（先调 super 前缀再拼自有字段）；
 * 本模块中由 LayerSupertypeDemo 创建并演示编号自动分配与统一行为。
 * <p>
 * 设计思路：子类继承即获得"编号 + 相等性 + 打印格式"全套公共能力，构造时不用自己生成编号
 * （父类构造器自动完成）；重写 toString 时先 super.toString() 复用公共前缀，
 * 只追加"姓名/年龄"这类自有字段。
 * <p>
 * 适用场景：所有继承统一实体基类的业务实体。
 * <p>
 * 通俗理解：拿到公司统一工牌的员工——工牌上的"工号"（编号）和版面格式是公司模板（基类）印好的，
 * 员工只贴自己的照片、写自己的姓名和部门（自有字段）。
 */
public class User extends BaseEntity {

    /** 姓名（User 特有字段） */
    private final String name;

    /** 年龄（User 特有字段） */
    private final int age;

    /**
     * 构造用户：编号由父类 BaseEntity 自动分配，这里只关心自己的字段
     * @param name 姓名
     * @param age 年龄
     */
    public User(String name, int age) {
        this.name = name;
        this.age = age;
    }

    /**
     * 获取姓名
     * @return 姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 获取年龄
     * @return 年龄
     */
    public int getAge() {
        return age;
    }

    /**
     * 复用超类型的公共前缀（"User{编号=..."），续写自己特有的字段
     * @return 完整打印形态，如 "User{编号=1, 姓名=张三, 年龄=25}"
     */
    @Override
    public String toString() {
        return super.toString() + ", 姓名=" + name + ", 年龄=" + age + "}";
    }
}
