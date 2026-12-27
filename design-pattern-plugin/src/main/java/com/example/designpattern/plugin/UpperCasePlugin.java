package com.example.designpattern.plugin;

/**
 * 【插件模式】（Plugin，架构模式）——大写转换插件：内置插件示例之二，把输入转成大写
 * <p>
 * 职责：把输入字符串转换为大写后返回——与问候插件功能完全不同，但遵守同一个 Plugin 契约。
 * <p>
 * 角色：具体插件（Concrete Plugin）——Plugin 契约的实现之一。
 * <p>
 * 类结构：实现 Plugin 接口的 getName/execute；被 PluginManager 注册或反射加载后按名调用；
 * 与 GreetingPlugin 互不感知、可互相替换。
 * <p>
 * 设计思路：两个内置插件演示"同一契约、不同行为"——核心的调用方式完全一样（按名 execute），
 * 功能差异全部隔离在各自类里，这正是"核心稳定 + 扩展隔离"的直观体现。
 * <p>
 * 适用场景：对照浏览器扩展里的"网页翻译/网页截图"——装一个多一个能力，卸一个少一个能力。
 * <p>
 * 通俗理解：USB 集线器上插着的另一个"键盘外设"——和喇叭用途完全不同，
 * 但都遵守"插上就能用"的同一个 USB 约定，主机对它们的处理方式一模一样。
 */
public class UpperCasePlugin implements Plugin {

    /**
     * 获取插件名称
     * @return 插件名 "uppercase"
     */
    @Override
    public String getName() {
        return "uppercase";
    }

    /**
     * 执行大写转换：把输入全部转为大写字母
     * @param arg 要转换的字符串
     * @return 大写后的字符串
     */
    @Override
    public String execute(String arg) {
        return arg.toUpperCase();
    }
}
