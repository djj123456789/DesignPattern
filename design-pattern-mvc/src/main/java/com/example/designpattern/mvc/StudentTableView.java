package com.example.designpattern.mvc;

/**
 * 【模型-视图-控制器模式】（MVC，J2EE 模式）——视图：学生信息表格化展示（视图的另一种实现变体）
 * 意图：把同一份模型数据渲染成表格样式，证明同一模型可对应多个视图。
 * 角色：视图（View）——MVC 三层中的展示层，是 StudentView 的并列视图变体。
 *
 * 类结构：
 * - 继承 StudentView（视图契约），重写 printStudentDetails 提供不同的渲染格式；
 * - 与 StudentView 一样只读取模型 Student 的 getter，绝不回写数据，
 *   由控制器 StudentController 以 StudentView 类型持有并调用（控制器只认视图契约，不认具体视图）。
 *
 * 设计思路：展示逻辑换一种实现，只需新增一个视图变体类，模型与控制器零改动，
 * 同一模型可同时拥有普通控制台视图与表格视图，解决"同一份数据要多种呈现形式"的痛点。
 *
 * 适用场景：同一数据需要列表/详情/图表/移动端等多种展示形式的场合；
 * 对应 Spring MVC 中同一 Model 配不同 View（JSON View / JSP View），前端同一 state 渲染多个组件。
 *
 * 通俗理解：餐厅分工里的"外卖打包台"——与堂食服务员（StudentView）是同一份菜（模型）的另一种端法，
 * 打包员把同一道菜装进盒子里（表格样式渲染），后厨（模型）和经理（控制器）都不用变；
 * 经理喊一声"上菜"，派谁端（注入哪个视图）就把菜按谁的样式端上桌。
 */
public class StudentTableView extends StudentView {

    /**
     * 以表格样式打印学生信息：与父类展示同一模型的另一种渲染格式（只读，不修改）
     * @param student 模型对象（本视图只读取其 getter，不回写）
     */
    @Override
    public void printStudentDetails(Student student) {
        System.out.println("+-----------------学生信息表-----------------+");
        System.out.println("|  姓名 = " + student.getName() + "，学号 = " + student.getRollNo() + "  |");
        System.out.println("+---------------------------------------------+");
    }
}
