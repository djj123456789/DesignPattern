package com.example.designpattern.mvc;

/**
 * 【模型-视图-控制器模式】（MVC，J2EE 模式）——模型：学生实体，持有业务数据与状态
 * 意图：持有业务数据与状态，不关心界面如何展示。
 * 角色：模型（Model）——MVC 三层中的最底层（数据层）。
 * MVC 三层中模型独立于视图与控制器，数据变化时驱动视图刷新。
 *
 * 类结构：
 * - 被控制器 StudentController 持有引用并读写，视图 StudentView 只通过 getter 读取它；
 * - 模型不依赖视图与控制器，数据变化时由控制器负责驱动视图刷新。
 *
 * 设计思路：把"数据"与"展示"解耦——模型只封装字段与状态，视图只负责渲染，
 * 模型无需知道有多少种视图在展示它，解决界面与业务数据强耦合、难以各自演进的痛点。
 *
 * 适用场景：任何需要把业务数据与界面展示分离的场合；
 * 对应 Spring MVC 中的 Model/Domain 对象、前端 MVVM 框架里的数据源 state。
 * <p>
 * 通俗理解：餐厅分工里的后厨——只管备菜做菜（持有业务数据），
 *         菜端给谁、盘子摆成什么样一概不管；
 *         服务员只从后厨取菜（读数据），从不会冲进后厨替厨师改菜（不改数据）。
 */
public class Student {

    /** 学生姓名 */
    private String name;

    /** 学号 */
    private String rollNo;

    /**
     * 构造学生模型：初始化业务数据
     * @param name   学生姓名
     * @param rollNo 学号
     */
    public Student(String name, String rollNo) {
        this.name = name;
        this.rollNo = rollNo;
    }

    /**
     * 读取学生姓名（供视图渲染、控制器转发）
     * @return 学生姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 修改学生姓名（只经控制器调用，保证数据变更走统一入口）
     * @param name 新的学生姓名
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 读取学号
     * @return 学号
     */
    public String getRollNo() {
        return rollNo;
    }

    /**
     * 修改学号
     * @param rollNo 新的学号
     */
    public void setRollNo(String rollNo) {
        this.rollNo = rollNo;
    }
}
