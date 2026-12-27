package com.example.designpattern.activerecord;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * 【活动记录】（Active Record，架构类）——模拟静态表：实体们共同使用的"数据库表"
 * 角色：存储层（Storage），活动记录模式中"表"的替身（真实项目里是数据库表）。
 * 类结构：静态 List 保存所有已持久化的用户记录、静态自增主键计数，
 *         提供 insert/update/delete/findById/findAll 五个静态方法；
 *         被 User 的 save/update/delete/findById 方法内部调用。
 * 设计思路：活动记录模式下，实体自带存取行为——但"行为"与"存储"之间总得有执行者，
 *         本类扮演的就是"表"：实体把 SQL 操作委托给表完成；
 *         真实项目中这一层就是数据库连接与 SQL 语句（如 Rails 的 ActiveRecord 库、
 *         MyBatis-Plus 的 Model 基类内部）。
 * 适用场景：对应真实数据库中的一张 user 表。
 * 通俗理解：就像"公司公用档案柜"——每个员工档案（实体）自己会"存入/更新/撤下"，
 *         但真正动手开柜子放档案（存取）的总是档案柜本身（表）。
 */
public final class MockTable {

    /** 模拟数据表：静态 List 保存已持久化的用户记录（整个 JVM 只有这一张表） */
    private static final List<User> ROWS = new ArrayList<User>();

    /** 自增主键（模拟数据库自增列，每插入一条 +1） */
    private static int nextId = 1;

    /**
     * 私有构造：表是静态的"基础设施"，不允许实例化
     */
    private MockTable() {
    }

    /**
     * 取下一个自增主键（模拟数据库 INSERT 时自增列赋值）
     * @return 新分配的主键值
     */
    public static int nextId() {
        return nextId++;
    }

    /**
     * 插入记录（模拟 INSERT 语句）
     * @param user 待插入的实体（其 id 已由调用方分配好）
     */
    public static void insert(User user) {
        ROWS.add(user);
        System.out.println("    [表] INSERT INTO user VALUES (id=" + user.getId() + ", " + user.getName() + ", " + user.getAge() + ")");
    }

    /**
     * 更新记录（模拟 UPDATE 语句）：按主键定位后用新状态替换旧记录
     * @param user 更新后的实体（按它的 id 定位旧记录）
     */
    public static void update(User user) {
        for (int i = 0; i < ROWS.size(); i++) {
            if (ROWS.get(i).getId() == user.getId()) {
                ROWS.set(i, user);
                System.out.println("    [表] UPDATE user SET name='" + user.getName() + "', age=" + user.getAge() + " WHERE id=" + user.getId());
                return;
            }
        }
        System.out.println("    [表] UPDATE 失败：表中不存在 id=" + user.getId() + " 的记录");
    }

    /**
     * 删除记录（模拟 DELETE 语句）
     * @param id 要删除记录的主键
     */
    public static void delete(int id) {
        // 用迭代器（专门遍历集合的工具，边遍历边删除必须用它）安全地边遍历边删除
        Iterator<User> iterator = ROWS.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getId() == id) {
                iterator.remove();
                System.out.println("    [表] DELETE FROM user WHERE id=" + id);
                return;
            }
        }
        System.out.println("    [表] DELETE 失败：表中不存在 id=" + id + " 的记录");
    }

    /**
     * 按主键查询（模拟 SELECT 语句）：从表中"装载"出一条记录
     * @param id 主键
     * @return 装载出的实体（字段与表中记录一致），未找到返回 null
     */
    public static User findById(int id) {
        for (User user : ROWS) {
            if (user.getId() == id) {
                // 模拟"从表中装载"：重新构造一个字段相同的实体返回（而非直接返回表内引用）
                return new User(id, user.getName(), user.getAge());
            }
        }
        return null;
    }

    /**
     * 读取全表记录（演示中用于展示当前表内容）
     * @return 当前表中的全部记录（副本，防止外部直接篡改表）
     */
    public static List<User> findAll() {
        return new ArrayList<User>(ROWS);
    }
}
