package com.example.designpattern.mvc;

/**
 * 【模型-视图-控制器模式】（MVC，J2EE 模式）——视图：学生信息展示
 * 意图：负责数据的可视化展示，不修改业务数据。
 * 角色：视图（View）——MVC 三层中的最上层（展示层）。
 * 视图只读模型的数据，把内部状态渲染成对外呈现的形式。
 *
 * 类结构：
 * - 由控制器 StudentController 持有引用并调用（模型变更后经 updateView 触发渲染）；
 * - 只读取模型 Student 的 getter，绝不回写数据，是被动等待控制器通知的"渲染器"。
 *
 * 设计思路：展示逻辑集中在一处，模型换一种展示方式（控制台/页面/图表）只需换一个视图实现，
 * 无需改动模型与控制器，解决"展示代码与业务代码搅在一起"的痛点。
 *
 * 适用场景：同一份数据需要多种呈现形式的场合；
 * 对应 Spring MVC 的 View/JSP/Thymeleaf 模板、前后端分离项目中的前端页面。
 * <p>
 * 通俗理解：餐厅分工里的服务员——只负责把后厨做好的菜端上桌（渲染数据），
 *         自己从不动锅铲（只读 getter，绝不回写数据）；
 *         餐厅改成外卖盒装（换一种展示方式），后厨和经理都不用变。
 */
public class StudentView {

    /**
     * 打印学生详细信息：按视图自己的格式渲染模型数据（只读，不修改）
     * @param student 模型对象（本视图只读取其 getter，不回写）
     */
    public void printStudentDetails(Student student) {
        System.out.println("学生信息：姓名 = " + student.getName()
                + "，学号 = " + student.getRollNo());
    }
}
