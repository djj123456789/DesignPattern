package com.example.designpattern.mvp;

/**
 * 【模型-视图-表现器模式】（MVP，架构类）——用户实体：模型持有的一条业务数据
 * 意图：承载用户的基本信息，是模型层管理的数据单元。
 * 角色：实体（Entity），MVP 模式中模型层的数据载体。
 * 类结构：被模型 UserModel 装入内存集合管理；被表现器 UserPresenter 读取后
 *         交给视图 ConsoleUserView 渲染——实体本身不参与任何流程。
 * 设计思路：实体只存数据，业务计算（年龄段、等级）放在模型层的方法里，
 *         展示格式放在视图层，取数协调放在表现器——各层职责清清爽爽。
 * 适用场景：任何需要"数据-业务-展示"三层协作的界面功能。
 * 通俗理解：用户实体就是档案卡片——卡片只记基本信息，怎么算等级（模型）、
 *         怎么排版展示（视图）、谁来张罗（表现器）都跟卡片无关。
 */
public class User {

    /** 用户编号 */
    private final int id;
    /** 姓名 */
    private final String name;
    /** 年龄 */
    private final int age;

    /**
     * 构造用户实体
     * @param id   用户编号
     * @param name 姓名
     * @param age  年龄
     */
    public User(int id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
    }

    /**
     * 读取用户编号
     * @return 用户编号
     */
    public int getId() {
        return id;
    }

    /**
     * 读取姓名
     * @return 姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 读取年龄
     * @return 年龄
     */
    public int getAge() {
        return age;
    }
}
