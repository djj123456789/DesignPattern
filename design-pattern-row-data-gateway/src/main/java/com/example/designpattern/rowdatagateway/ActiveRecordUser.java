package com.example.designpattern.rowdatagateway;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 【行数据网关模式】(Row Data Gateway,数据访问类)——变体二(Active Record):存取与业务逻辑混在同一个类里
 * 角色:Active Record(活动记录)——用于对比的对照实现
 * 类结构:和 User 一样自带字段与 create/save/delete/findById 存取方法,但额外把业务逻辑
 *         (isAdult()/greet())也写进同一个类——存取与业务不分家;
 *         两个变体各自持有自己的模拟表,互不干扰(真实系统中它们会连同一张数据库表)。
 * 设计思路:对照演示 Active Record(一行数据 + 业务方法都装进一个类)与行数据网关的区别:
 *         行数据网关只有存取、没有业务逻辑,业务规则由外部服务层负责;
 *         Active Record 小项目写起来快(一个类搞定),但业务规则一变就要改"管存取"的类,
 *         业务逻辑与 SQL 纠缠在一起,项目一大就难维护、难测试。
 * 适用场景:Ruby on Rails 的 ActiveRecord、Laravel Eloquent 即此风格;Java 生态较少见。
 * 通俗理解:Active Record 就像"柜台+柜员+业务经理三合一"——存取和业务都在一张卡片上,
 *         小店(小项目)图省事挺好,大银行(大系统)则要各司其职。
 */
public class ActiveRecordUser {

    /** 主键 id */
    private int id;

    /** 姓名 */
    private String name;

    /** 年龄 */
    private int age;

    /** 本变体自己的模拟表(与 User 的模拟表各自独立,演示两个变体互不干扰) */
    private static final List<Map<String, Object>> USER_TABLE = new ArrayList<Map<String, Object>>();

    /** 自增主键计数器 */
    private static int nextId = 1;

    /**
     * 私有构造:对象只能通过 findById/create 产生
     * @param id 主键
     * @param name 姓名
     * @param age 年龄
     */
    private ActiveRecordUser(int id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
    }

    /**
     * 新增一行:插入表并返回对应的行对象
     * @param name 姓名
     * @param age 年龄
     * @return 新行的 Active Record 对象
     */
    public static ActiveRecordUser create(String name, int age) {
        ActiveRecordUser user = new ActiveRecordUser(nextId, name, age);
        Map<String, Object> row = new HashMap<String, Object>();
        row.put("id", user.id);
        row.put("name", user.name);
        row.put("age", user.age);
        USER_TABLE.add(row);
        nextId++;
        return user;
    }

    /**
     * 按主键读一行,构造成 Active Record 对象
     * @param id 主键
     * @return 行对象;不存在返回 null
     */
    public static ActiveRecordUser findById(int id) {
        for (Map<String, Object> row : USER_TABLE) {
            if (row.get("id").equals(id)) {
                return new ActiveRecordUser(id, (String) row.get("name"), (Integer) row.get("age"));
            }
        }
        return null;
    }

    /**
     * 把当前字段值写回表中对应行(存取方法)
     * @return 更新成功返回 true;行不存在返回 false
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
     * 从表中删除本对象对应的行(存取方法)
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
     * 业务逻辑:是否成年(业务规则写进了实体类——这就是 Active Record 与行数据网关的区别)
     * @return true=已成年(年龄 ≥ 18)
     */
    public boolean isAdult() {
        return age >= 18;
    }

    /**
     * 业务逻辑:按年龄打称呼
     * @return 成年称"先生/女士",未成年称"小朋友"
     */
    public String greet() {
        return isAdult() ? name + "先生/女士" : name + "小朋友";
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
     * 修改年龄(改字段后要调 save() 才会写回表)
     * @param age 新年龄
     */
    public void setAge(int age) {
        this.age = age;
    }

    /**
     * 行对象文字描述(展示用)
     * @return 形如 "ActiveRecordUser{id=1, name='赵六', age=25}"
     */
    @Override
    public String toString() {
        return "ActiveRecordUser{id=" + id + ", name='" + name + "', age=" + age + "}";
    }
}
