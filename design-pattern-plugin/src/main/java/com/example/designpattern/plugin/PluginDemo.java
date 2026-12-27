package com.example.designpattern.plugin;

/**
 * 【插件模式】（Plugin，架构模式）模式演示：
 * 手动注册两个内置插件并按名调用；再用"类名即配置"的反射方式把同样的插件
 * 动态加载进全新管理器——对比两种装配方式，证明核心代码零修改即可扩展新功能。
 * <p>
 * 职责：作为程序入口，演示插件模式"核心稳定 + 扩展隔离"的完整机制。
 * <p>
 * 角色：客户端（Client）——扮演使用插件的业务方（相当于浏览器/IDEA 的使用者）。
 * <p>
 * 类结构：本类先建管理器走"注册式装配"主流程，再建第二个管理器走"反射动态加载"变体，
 * 通过对比两次加载后按名调用的行为完全一致，说明加载方式可替换、运行方式不变。
 * <p>
 * 设计思路：演示分两段——第一段手动注册（直观展示登记与按名调用），
 * 第二段模拟从配置文件读类名反射加载（展示"新增插件不改核心代码"的扩展通道）；
 * 结尾对比两种装配方式的取舍（一个改核心注册代码、一个只改配置）。
 * <p>
 * 适用场景：理解 IDEA 插件、JDK SPI、Spring Boot Starter 机制（类名配置 + 反射/容器装配）的入门演示。
 * <p>
 * 通俗理解：同一台主机先用"手动插 USB"的方式接上喇叭和键盘用一用；
 * 再换一台新主机，按说明书（配置类名）自动把同样的外设装好——两台主机的主板（核心）都没动过一颗螺丝。
 * <p>
 * 运行方式：java com.example.designpattern.plugin.PluginDemo
 */
public class PluginDemo {

    /**
     * 程序入口：演示手动注册、按名调用、反射动态加载两种装配方式
     * @param args 命令行参数（本演示未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 插件（Plugin）演示 ==========");

        // ===== 第一部分：手动注册——注册式装配 =====
        System.out.println("[第一部分：手动注册——注册式装配]");

        // 1. 创建管理器并手动注册两个内置插件：演示"注册式装配"——插件显式挂载到核心，核心通过统一契约接纳它们
        System.out.println("[1. 创建插件管理器，手动注册两个内置插件]");
        PluginManager manager = new PluginManager();
        manager.registerPlugin(new GreetingPlugin());
        manager.registerPlugin(new UpperCasePlugin());

        // 2. 查看插件清单：演示"统一契约"——核心不认识插件内部实现，只知道它们都实现了 Plugin 接口
        System.out.println("[2. 查看已注册插件清单]");
        System.out.println("  已注册插件：" + manager.getPluginNames());

        // 3. 按名执行问候插件：演示"按名调用"——核心代码里没有任何问候逻辑，功能全在插件里
        System.out.println("[3. 按名执行 greeting 插件]");
        manager.runPlugin("greeting", "张三");

        // 4. 按名执行大写插件：演示"同一调用入口、不同插件行为"——换名字即换功能，调用方式完全不变
        System.out.println("[4. 按名执行 uppercase 插件]");
        manager.runPlugin("uppercase", "hello plugin");

        // 5. 执行未注册的插件名：演示"插件缺失不影响核心稳定"——未注册就提示忽略，核心不崩
        System.out.println("[5. 执行一个未注册的插件名]");
        manager.runPlugin("translate", "你好");

        // ===== 第二部分：反射动态加载——类名即配置 =====
        System.out.println("[第二部分：变体对比——反射动态加载（类名即配置）]");

        // 6. 模拟"配置文件"里的类名清单，反射加载进全新管理器：演示"核心零修改扩展"——
        //    新增插件 = 写一个新类 + 往配置里加一行类名，核心代码一行不动
        System.out.println("[6. 从配置读取类名，反射动态加载插件]");
        PluginManager dynamicManager = new PluginManager();
        String[] pluginConfig = {
                "com.example.designpattern.plugin.GreetingPlugin",
                "com.example.designpattern.plugin.UpperCasePlugin"
        };
        int loaded = dynamicManager.loadAll(pluginConfig);
        System.out.println("  反射加载成功 " + loaded + " 个插件，清单：" + dynamicManager.getPluginNames());

        // 7. 动态加载的插件同样按名调用：演示"加载方式不同、运行方式相同"——核心对外行为完全一致
        System.out.println("[7. 动态加载的插件同样按名调用]");
        dynamicManager.runPlugin("greeting", "李四");
        dynamicManager.runPlugin("uppercase", "dynamic loading");

        // 8. 两种装配方式对比小结
        System.out.println("[8. 两种装配方式对比小结]");
        System.out.println("  手动注册：在代码里 new 出插件再注册——直观，但新增插件要改核心的注册代码；");
        System.out.println("  反射加载：类名写进配置，核心按配置反射加载——新增插件核心零修改；");
        System.out.println("  IDEA 插件、JDK SPI、Spring Boot Starter 走的就是“类名配置 + 动态装配”这条路：核心稳定、扩展隔离。");

        System.out.println("==================================================");
    }
}
