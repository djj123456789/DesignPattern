package com.example.designpattern.plugin;

/**
 * 【插件模式】（Plugin，架构模式）——问候插件：内置插件示例之一，对输入做问候处理
 * <p>
 * 职责：把输入包装成一句问候语返回——一个具体插件的全部业务逻辑。
 * <p>
 * 角色：具体插件（Concrete Plugin）——Plugin 契约的实现之一。
 * <p>
 * 类结构：实现 Plugin 接口的 getName/execute；被 PluginManager 注册或反射加载后按名调用；
 * 与其他插件互不感知、可独立增删。
 * <p>
 * 设计思路：业务细节封闭在插件类内部，核心（PluginManager）只知道它"有名字、能执行"；
 * 新增问候语言、问候样式只需改本类或加新插件，核心代码不动。
 * <p>
 * 适用场景：对照浏览器扩展里一个"翻译/换肤"小功能、IDEA 里的一个格式化插件。
 * <p>
 * 通俗理解：USB 集线器上插着的一个"喇叭外设"——集线器只负责把"报名字、放声音"的活儿交给它，
 * 它内部用什么电路发声，主机一概不管。
 */
public class GreetingPlugin implements Plugin {

    /**
     * 获取插件名称
     * @return 插件名 "greeting"
     */
    @Override
    public String getName() {
        return "greeting";
    }

    /**
     * 执行问候：把输入包装成问候语
     * @param arg 要问候的对象名
     * @return 问候语
     */
    @Override
    public String execute(String arg) {
        return "你好，" + arg + "！来自 GreetingPlugin 的问候（内置插件）";
    }
}
