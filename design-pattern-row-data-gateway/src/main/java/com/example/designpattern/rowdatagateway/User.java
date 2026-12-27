package com.example.designpattern.rowdatagateway;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 【行数据网关模式】(Row Data Gateway,数据访问类)——用户行对象:每个实例对应 user 表一行,自带存取但无业务逻辑
 * 角色:行网关(Row Gateway)——一行的对象化身
 * 类结构:字段 id/name/age 对应行里的列;save() 把字段值写回表、delete() 删除对应行、
 *         static findById(int) 按主键从表里读出一行构造成实例、static create(...) 新增行;
 *         模拟数据库(静态 List<Map<String,Object>>)私有于本类,只有本类碰得到。
 * 设计思路:与表数据网关的区别——表数据网关"每表一个网关,返回行数据(Map)";
 *         行数据网关"每行一个对象",对象就是一行:对象字段 = 列,对象方法 = 该行的存取;
 *         与 Active Record 的区别——行数据网关只有存取(save/delete/find)没有业务逻辑
 *         (如"是否成年"),业务规则写在外部服务层,存取对象保持纯净。
 * 适用场景:MyBatis 生成的基础 mapper 实体(只有字段+getter/setter,业务在 Service 层)就是
 *         行数据网关的分层实践;Hibernate 轻量用法亦然。
 * 通俗理解:每行数据一张"记录卡片",卡片自带柜员服务(存取),但卡片上不印任何业务条款——
 *         业务规则由拿着卡片办事的部门(服务层)说了算。
 */
public class User {

    /** 主键 id */
    private int id;

    /** 姓名 */
    private String name;

    /** 年龄 */
    private int age;

    /** 模拟 user 表:静态列表 = 数据库表,私有于 User 类(只有行网关能访问,封装存取细节) */
    private static final List<Map<String, Object>> USER_TABLE = new ArrayList<Map<String, Object>>();

    /** 自增主键计数器 */
    private static int nextId = 1;

    /**
     * 私有构造:对象只能通过 findById/create 产生(每行一对象,不能凭空 new)
     * @param id 主键
     * @param name 姓名
     * @param age 年龄
     */
    private User(int id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
    }

    /**
     * 新增一行:插入表并返回对应的行对象
     * @param name 姓名
     * @param age 年龄
     * @return 新行的行网关对象
     */
    public static User create(String name, int age) {
        User user = new User(nextId, name, age);
        Map<String, Object> row = new HashMap<String, Object>();
        row.put("id", user.id);
        row.put("name", user.name);
        row.put("age", user.age);
        USER_TABLE.add(row);
        nextId++;
        return user;
    }

    /**
     * 按主键读一行,构造成行网关对象
     * @param id 主键
     * @return 行对象;不存在返回 null
     */
    public static User findById(int id) {
        for (Map<String, Object> row : USER_TABLE) {
            if (row.get("id").equals(id)) {
                return new User(id, (String) row.get("name"), (Integer) row.get("age"));
            }
        }
        return null;
    }

    /**
     * 把当前字段值写回表中对应行(对象自带存取)
     * @return 更新成功返回 true;对应行已不存在(如被删除)返回 false
     */
    public boolean save() {
        for (Map<String, Object> row : USER_TABLE) {
            if (row.get("id").equals(id)) {
                row.put("name", name);
                row.put("age", age);
                return true;
            }
        }
        return false;
    }

    /**
     * 从表中删除本对象对应的行(对象自带存取)
     * @return 删除成功返回 true;行不存在返回 false
     */
    public boolean delete() {
        for (Map<String, Object> row : USER_TABLE) {
            if (row.get("id").equals(id)) {
                USER_TABLE.remove(row);
                return true;
            }
        }
        return false;
    }

    /**
     * 获取主键
     * @return id
     */
    public int getId() {
        return id;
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
     * 修改姓名(改字段后要调 save() 才会写回表)
     * @param name 新姓名
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 修改年龄(改字段后要调 save() 才会写回表)
     * @param age 新年龄
     */
    public void setAge(int age) {
        this.age = age;
    }

    /**
     * 行对象文字描述(展示用)
     * @return 形如 "User{id=1, name='张三', age=20}"
     */
    @Override
    public String toString() {
        return "User{id=" + id + ", name='" + name + "', age=" + age + "}";
    }
}
