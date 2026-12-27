package com.example.designpattern.unitofwork;

/**
 * 【工作单元模式】（Unit of Work，架构/持久层常用模式）——用户实体：参与工作单元登记的具体业务对象
 * <p>
 * 职责：在实体公共能力（主键 + 状态）之上，补充用户特有的姓名、年龄字段，作为演示用的具体实体。
 * <p>
 * 角色：具体实体（Concrete Entity）——继承抽象实体 Entity 的具体业务对象。
 * <p>
 * 类结构：继承 Entity（获得 id 与状态标记能力），新增 name、age 字段及读写方法；
 * 提供拷贝构造用于"从数据库读副本"，避免修改直接穿透到模拟数据库；
 * 被 UnitOfWork 按 Entity 类型统一登记，被客户端（UnitOfWorkDemo）读写。
 * <p>
 * 设计思路：业务字段放子类、追踪能力放父类，职责分离；
 * 拷贝构造让"数据库里的对象"与"工作单元里正在改的对象"是两个独立副本，
 * 模拟真实 ORM 框架（对象关系映射：把数据库行映射成 Java 对象）中
 * "先改副本、提交时才写回"的语义。
 * <p>
 * 适用场景：工作单元模式中的任意具体业务实体；
 * 对应 JPA 中带 @Entity 注解的具体实体类。
 * <p>
 * 通俗理解：包裹单上除了"标签贴"（状态），还写着收件人姓名、年龄等具体信息——
 * 标签贴是每个包裹都有的（父类），姓名年龄是这类包裹特有的（子类）。
 */
public class User extends Entity {

    /** 用户姓名 */
    private String name;

    /** 用户年龄 */
    private int age;

    /**
     * 全参构造：创建一条完整用户记录，状态默认"未修改"（相当于刚从数据库读出来）
     * @param id 用户编号（主键）
     * @param name 用户姓名
     * @param age 用户年龄
     */
    public User(long id, String name, int age) {
        super(id);
        this.name = name;
        this.age = age;
    }

    /**
     * 拷贝构造：以另一个用户为蓝本创建独立副本，状态重置为"未修改"，
     * 模拟数据库把行数据"复制一份"交给工作单元的场景
     * @param other 被拷贝的用户
     */
    public User(User other) {
        super(other.getId());
        this.name = other.name;
        this.age = other.age;
    }

    /**
     * 获取姓名。
     * @return 用户姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 设置姓名（修改后应由工作单元登记为"修改"，见 UnitOfWork.registerDirty）
     * @param name 新的姓名
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 获取年龄。
     * @return 用户年龄
     */
    public int getAge() {
        return age;
    }

    /**
     * 校验本实体数据是否合法：提交前由工作单元调用，姓名不能为空
     * @return 数据合法返回 true；否则返回 false
     */
    public boolean isValid() {
        return name != null && name.length() > 0;
    }

    /**
     * 重写 toString：便于演示程序打印可读内容。
     * @return 形如 User[id=1, name=张三, age=30, status=DIRTY] 的字符串
     */
    @Override
    public String toString() {
        return "User[id=" + getId() + ", name=" + name + ", age=" + age + ", status=" + getStatus() + "]";
    }
}
