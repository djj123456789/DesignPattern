package com.example.designpattern.mvp;

/**
 * 【模型-视图-表现器模式】（MVP，架构类）——表现器：视图与模型之间唯一的桥梁
 * 意图：接收视图上报的事件，协调模型取数与业务计算，再把格式化好的数据推给视图。
 * 角色：表现器（Presenter，主持流程与视图逻辑的中间人），MVP 三大角色之一。
 * 类结构：聚合持有模型 UserModel 与视图 UserView；被 MvpDemo 组装并触发
 *         handleUserRequest() 处理查询事件。
 * 设计思路：MVP 与 MVC 的关键差异——MVC 的控制器管"流程"（请求→改模型→选视图），
 *         表现器在此基础上还管"视图逻辑"（从视图取什么输入、把数据格式化成什么样再推给视图）；
 *         表现器不碰界面控件细节（只面向视图接口）、不做业务计算（业务在模型层），
 *         因此可以用假视图直接单元测试。
 * 适用场景：界面逻辑复杂、需要可测试性的应用；Android MVP 架构的 Presenter 即此角色。
 * 通俗理解：表现器就是餐厅领班——服务员（视图）把客人点的单（事件）报上来，
 *         领班去后厨（模型）取菜、按摆盘要求装点（格式化），再让服务员端上桌（推送视图）；
 *         客人、服务员、后厨互相不直接打交道，全靠领班一人张罗。
 */
public class UserPresenter {

    /** 模型：数据与业务逻辑的来源 */
    private final UserModel model;

    /** 视图：渲染结果的去处（面向接口，不关心具体界面） */
    private final UserView view;

    /**
     * 构造表现器：绑定模型与视图，并把自身注入视图（视图用引用把事件报回来）
     * @param model 模型对象
     * @param view  视图对象（面向 UserView 接口，任何实现均可）
     */
    public UserPresenter(UserModel model, UserView view) {
        this.model = model;
        this.view = view;
        // 反向注入：视图需要表现器的引用才能上报事件，二者互相绑定
        view.setPresenter(this);
    }

    /**
     * 处理一次用户查询请求：视图取输入 → 模型取数算业务 → 视图渲染（MVP 的完整流程）
     * 流程要点：三个动作里表现器自己只做"协调"，取数算业务是模型的事、显示是视图的事。
     */
    public void handleUserRequest() {
        // 第一步：从视图取用户输入（视图逻辑归表现器管）
        int id = view.getUserIdInput();
        if (id < 0) {
            // 没有输入时让视图提示——异常分支也由表现器决定、视图执行
            view.showNotFound(id);
            return;
        }
        // 第二步：调模型取数（表现器不直接存数据，数据都在模型层）
        User user = model.findUserById(id);
        if (user == null) {
            // 查无此人：表现器决定"该怎么提示"，视图只负责把提示显示出来
            view.showNotFound(id);
            return;
        }
        // 第三步：调模型做业务计算（等级是业务规则，归模型层，表现器不重复实现）
        String level = model.levelOf(user.getAge());
        // 第四步：把格式化好的数据推给视图渲染（表现器决定"显示什么"，视图决定"怎么显示"）
        view.showUser(user.getName(), user.getAge(), level);
    }
}
