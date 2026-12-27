package com.example.designpattern.unitofwork;

import java.util.HashMap;
import java.util.Map;

/**
 * 【工作单元模式】（Unit of Work，架构/持久层常用模式）——模拟数据库：提交动作真正落地的"持久层"
 * <p>
 * 职责：用静态 Map 模拟数据库表，提供查找、保存、删除三个底层操作，是工作单元提交时写回的最终目的地。
 * <p>
 * 角色：数据库（Database）——本模式中"数据最终落盘的地方"，不是模式核心角色，
 * 但能直观展示"提交前数据库不变、提交后才变"。
 * <p>
 * 类结构：静态 Map&lt;Long, Entity&gt; 模拟一张表（主键 → 行数据）；
 * find 返回"副本"而非原对象，模拟真实数据库"读出来的是数据的拷贝"；
 * save / delete 是工作单元提交时调用的底层写操作。
 * <p>
 * 设计思路：把"持久层"单列成一个类，让工作单元只负责"登记与协调"、数据库只负责"读和写"，
 * 职责清晰；演示时对比"提交前后数据库内容"，
 * 直观证明工作单元"先登记、后统一提交"的语义。
 * <p>
 * 适用场景：教学中模拟数据库；真实项目中对应 JDBC、MyBatis、JPA 等持久层技术。
 * <p>
 * 通俗理解：仓库的"总台账"——包裹单改来改去都只是草稿（工作单元里的副本），
 * 只有下班统一对账时（提交），才会把最终结果抄进总台账（数据库）；
 * 对账之前，台账上一个字都不会变。
 */
public class InMemoryDatabase {

    /** 模拟的数据表：主键 → 行数据（静态成员，整个程序共享一份） */
    private static Map<Long, Entity> table = new HashMap<Long, Entity>();

    /**
     * 初始化数据库：清空并预置两条用户记录，保证演示程序一启动即可查询
     */
    public static void init() {
        table.clear();
        table.put(1L, new User(1L, "张三", 30));
        table.put(2L, new User(2L, "李四", 17));
    }

    /**
     * 按主键查找并返回"副本"：模拟真实数据库"读出来的是数据拷贝"，
     * 保证对返回对象的修改不会直接穿透到数据库（必须经工作单元提交才生效）
     * @param id 主键编号
     * @return 行数据的副本；不存在返回 null
     */
    public static Entity find(long id) {
        Entity stored = table.get(id);
        if (stored == null) {
            return null;
        }
        if (stored instanceof User) {
            return new User((User) stored);   // 返回副本，切断与"台账原件"的引用关系
        }
        return stored;
    }

    /**
     * 保存（插入或更新）：把实体写入模拟表，由工作单元在提交时调用
     * @param entity 待保存的实体
     */
    public static void save(Entity entity) {
        table.put(entity.getId(), entity);
    }

    /**
     * 删除：按主键移除记录，由工作单元在提交时调用
     * @param id 待删除记录的主键
     */
    public static void delete(long id) {
        table.remove(id);
    }

    /**
     * 打印数据库全部内容：演示用，直观展示"提交前/提交后"台账的变化
     */
    public static void printAll() {
        for (Entity entity : table.values()) {
            System.out.println("    " + entity);
        }
    }

    /**
     * 私有构造：纯静态模拟数据库，禁止外部实例化
     */
    private InMemoryDatabase() {
    }
}
