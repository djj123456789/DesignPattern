package com.example.designpattern.mvc;

/**
 * 【模型-视图-控制器模式】（MVC，J2EE 模式）——控制器：学生请求调度
 * 意图：接收用户请求，修改模型并让视图刷新，充当模型与视图的中介。
 * 角色：控制器（Controller）——MVC 三层中的中间层。
 * 控制器持有模型与视图的引用，是三层之间唯一的联动枢纽。
 *
 * 类结构：
 * - 同时持有模型 Student 与视图 StudentView 的引用，由演示客户端组装注入；
 * - 用户请求一律先到控制器，由它决定"改哪个模型、何时刷新哪个视图"，
 *   模型与视图彼此不直接通信，只通过控制器联动。
 *
 * 设计思路：把"用户操作 → 数据变更 → 界面刷新"的调度职责集中到控制器，
 * 模型与视图互不知晓对方存在，任一侧替换都不影响另一侧，
 * 解决三层强耦合、牵一发动全身的痛点。
 *
 * 适用场景：Web 应用中的请求分发与页面跳转；
 * 对应 Spring MVC 的 @Controller、DispatcherServlet 的处理器，以及前端框架中的组件控制器逻辑。
 * <p>
 * 通俗理解：餐厅分工里的大堂经理——客人点单、催菜、改菜全都找他，
 *         他把要求转告后厨（改模型），再让服务员把新菜端上桌（驱动视图刷新）；
 *         后厨和服务员互相不认识，只通过经理一个人联动。
 */
public class StudentController {

    /** 模型：业务数据 */
    private Student model;

    /** 视图：数据展示 */
    private StudentView view;

    /**
     * 构造控制器并注入模型与视图（依赖注入思想的雏形：控制器只负责调度，数据与展示由外部提供）
     * @param model 模型对象
     * @param view  视图对象
     */
    public StudentController(Student model, StudentView view) {
        this.model = model;
        this.view = view;
    }

    /**
     * 修改学生姓名：用户请求一律经控制器改模型，控制器是模型变更的唯一入口
     * @param name 新的学生姓名
     */
    public void setStudentName(String name) {
        // 用户请求统一经控制器改写模型：保证模型变更可被统一管控
        model.setName(name);
    }

    /**
     * 读取当前学生姓名（经控制器转发模型数据给外部）
     * @return 当前学生姓名
     */
    public String getStudentName() {
        return model.getName();
    }

    /**
     * 刷新视图：用当前模型数据重新渲染（模型变更后由控制器驱动刷新）
     */
    public void updateView() {
        // 控制器驱动视图用最新模型数据重新渲染：模型与视图互不知情，只经控制器联动
        view.printStudentDetails(model);
    }
}
