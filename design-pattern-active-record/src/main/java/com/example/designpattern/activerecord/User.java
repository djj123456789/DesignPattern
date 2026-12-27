package com.example.designpattern.activerecord;

/**
 * 【活动记录】（Active Record，架构类）——活动记录实体：数据与增删改查行为合二为一
 * 角色：活动记录（ActiveRecord），活动记录模式的核心角色——实体自己会存取自己。
 * 类结构：字段 id/name/age 加上 save（插入）/update（更新）/delete（删除）三个实例方法
 *         与 static findById（查询）一个类方法，内部委托静态表 MockTable 完成存取；
 *         被 ActiveRecordDemo 演示完整 CRUD，被 UserWithValidation 继承作为校验变体。
 * 设计思路：把"数据"与"操作这些数据的代码"放进同一个类——User 对象自己知道怎么存自己；
 *         对比 DAO 模式（本项目 design-pattern-dao 模块）：DAO 是实体与存取分离
 *         （Student 只装数据，StudentDao 专管存取），活动记录是数据+行为合一；
 *         前者职责更纯粹、便于换存储，后者写起来更直观、少一层类。
 * 适用场景：Rails 的 ActiveRecord（如 User.create、User.find）、MyBatis-Plus 的 AR 模式
 *         （实体继承 Model 基类后自带 CRUD）、Yii/Laravel 的 ORM 实体。
 * 通俗理解：就像"会自己办理存档的员工档案"——普通档案只是一张纸（纯数据），
 *         要存取得找档案管理员（DAO）；而活动记录档案自带办事能力（save/update/delete），
 *         档案自己走到档案柜前把自己放进去，查档案时问档案类（findById）就行。
 */
public class User {

    /** 用户 id（主键）：0 表示"尚未持久化"，保存后由表分配自增主键 */
    private int id;

    /** 用户名称 */
    private String name;

    /** 用户年龄 */
    private int age;

    /**
     * 构造一个新用户（id 暂为 0，调用 save() 时才分配主键）
     * @param name 用户名称
     * @param age  用户年龄
     */
    public User(String name, int age) {
        this(0, name, age);
    }

    /**
     * 包私有构造：仅供同包的 MockTable 从表中"装载"记录时使用（带主键）
     * @param id   用户 id（表中已有的主键）
     * @param name 用户名称
     * @param age  用户年龄
     */
    User(int id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
    }

    /**
     * 插入：把自己保存进静态表，并自动获得自增主键
     * @throws IllegalStateException 已持久化（id 非 0）时再次 save 抛出，提示改用 update()
     */
    public void save() {
        if (id != 0) {
            throw new IllegalStateException("该对象已持久化（id=" + id + "），请改用 update()");
        }
        id = MockTable.nextId();
        MockTable.insert(this);
        System.out.println("    [活动记录] " + name + " 调用自己的 save()：分配自增 id=" + id + " 并插入数据库");
    }

    /**
     * 更新：按自己的主键更新表中对应记录
     * @throws IllegalStateException 尚未持久化（id 为 0）时调用抛出，提示先 save()
     */
    public void update() {
        if (id == 0) {
            throw new IllegalStateException("该对象尚未持久化，请先调用 save()");
        }
        MockTable.update(this);
        System.out.println("    [活动记录] " + name + " 调用自己的 update()：按主键 id=" + id + " 更新数据库");
    }

    /**
     * 删除：按自己的主键从表中删除记录
     * @throws IllegalStateException 尚未持久化（id 为 0）时调用抛出，提示先 save()
     */
    public void delete() {
        if (id == 0) {
            throw new IllegalStateException("该对象尚未持久化，请先调用 save()");
        }
        MockTable.delete(id);
        System.out.println("    [活动记录] " + name + " 调用自己的 delete()：按主键 id=" + id + " 从数据库删除");
    }

    /**
     * 类方法查询：按主键从表中装载一个用户（查询是"类"的能力，因为还没对象时只能问类）
     * @param id 主键
     * @return 装载出的用户实体，未找到返回 null
     */
    public static User findById(int id) {
        return MockTable.findById(id);
    }

    /**
     * 读取用户 id（0 表示尚未持久化）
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
     * 修改用户名称（改完记得调用 update() 才会写回数据库）
     * @param name 新的用户名称
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 读取用户年龄
     * @return 用户年龄
     */
    public int getAge() {
        return age;
    }

    /**
     * 修改用户年龄（改完记得调用 update() 才会写回数据库）
     * @param age 新的用户年龄
     */
    public void setAge(int age) {
        this.age = age;
    }

    /**
     * 输出实体内容
     * @return 形如 User{id=1, name=张三, age=25} 的字符串
     */
    @Override
    public String toString() {
        return "User{id=" + id + ", name=" + name + ", age=" + age + "}";
    }
}
