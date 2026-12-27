package com.example.designpattern.mvc;

/**
 * 【模型-视图-控制器模式】（MVC，J2EE 模式）模式演示：纯 Java 模拟"请求→控制器→改模型→视图刷新"全流程
 * 意图：演示用户不直接操作模型/视图，一切交互都经由控制器完成。
 *
 * 类结构：
 * - 角色：客户端 Client（演示入口）——负责组装三层：创建模型、创建视图、注入控制器，
 *   然后以"用户请求"的方式调用控制器，验证 MVC 的请求流转链路。
 *
 * 设计思路：通过"改名请求"展示控制器的核心价值——模型与视图互相解耦，
 * 数据变更与界面刷新都由控制器统一调度，客户端只与控制器这一个入口打交道。
 *
 * 适用场景：理解 Spring MVC、Struts 等 Web 框架
 * "DispatcherServlet → Controller → Model → View"完整请求链路的入门示例。
 * <p>
 * 通俗理解：客人进店点单的全过程——先点一道"张三"（模型初始数据），
 *         经理让服务员端上来（首次渲染）；
 *         客人说换菜，经理转告后厨改成"李四"（改模型），
 *         再让服务员把新菜端上桌（视图刷新），客人从头到尾只跟经理说话。
 * 运行方式：java com.example.designpattern.mvc.MvcDemo
 */
public class MvcDemo {

    /**
     * 程序入口：演示"请求 → 控制器 → 改模型 → 视图刷新"的完整 MVC 流转链路
     * @param args 命令行参数（未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 模型-视图-控制器（MVC）演示 ==========");

        // 1. 组装三层：创建模型、创建视图，并把两者注入控制器（依赖注入思想的雏形）
        Student model = new Student("张三", "2024001");
        StudentView view = new StudentView();
        StudentController controller = new StudentController(model, view);

        // 2. 首次渲染：客户端只调控制器，由控制器驱动视图按当前模型数据展示
        System.out.println("[首次渲染]");
        controller.updateView();

        // 3. 用户请求：经控制器修改模型，演示"用户从不直接操作模型，一切走控制器"的解耦约束
        System.out.println("[用户提交改名请求：李四]");
        controller.setStudentName("李四");

        // 4. 视图刷新：模型已变，控制器驱动视图重新渲染出新内容（模型与视图互不知情）
        System.out.println("[视图刷新]");
        controller.updateView();

        // 5. 验证模型数据确实已更新：控制器同时是模型数据的对外读取入口
        System.out.println("控制器当前读到的学生姓名：" + controller.getStudentName());

        // 6.【新增演示】同模型多视图:新增表格视图 StudentTableView(视图变体)后,
        // 只需把它注入控制器,模型 Student 与控制器 StudentController 类零改动——
        // 演示"同模型多视图、换视图不改模型与控制器"(控制器只认视图契约)
        System.out.println("[同一模型换用表格视图渲染]");
        StudentController tableViewController = new StudentController(model, new StudentTableView());
        tableViewController.updateView();

        // 7.【新增演示】新视图下控制器照常调度改名并刷新:证明控制器不依赖具体视图实现,
        // 视图可以任意增删替换,控制器的调度逻辑一行不改
        System.out.println("[表格视图下再次改名：王五]");
        tableViewController.setStudentName("王五");
        tableViewController.updateView();

        System.out.println("==================================================");
    }
}
