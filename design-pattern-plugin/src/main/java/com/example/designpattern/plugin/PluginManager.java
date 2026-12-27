package com.example.designpattern.plugin;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 【插件模式】（Plugin，架构模式）——插件管理器：登记插件、按名调用、反射动态加载的核心组件
 * <p>
 * 职责：作为核心程序与插件之间的"接线板"——插件在它这里登记（registerPlugin）或
 * 按配置类名被反射加载（loadAll），业务方通过 runPlugin 按名调用，
 * 核心代码里没有任何一个插件的具体逻辑。
 * <p>
 * 角色：插件管理器（Plugin Manager）——插件模式的核心角色。
 * <p>
 * 类结构：内部用 Map&lt;String, Plugin&gt; 存"插件名 → 插件实例"（LinkedHashMap 保持注册顺序）；
 * 提供 registerPlugin（注册/覆盖同名插件）、getPluginNames（查看清单）、
 * runPlugin（按名调用，未注册则忽略不崩）、loadAll（反射按类名批量加载，支持两种装配方式对比）。
 * <p>
 * 设计思路：核心稳定 + 扩展隔离——核心（管理器 + 契约接口）发布后不再改动，
 * 所有新功能都走"写类 → 注册/配置类名"的扩展通道；反射加载（Class.forName 按名字拿到类，
 * 再创建实例）让"配置一行类名"即可装上新插件，连注册代码都不用写。
 * <p>
 * 适用场景：对照 IDEA 插件体系（plugin.xml 配置插件类）、JDK SPI（META-INF/services 里写类名）、
 * Spring Boot Starter（spring.factories 按类名装配自动配置类）。
 * <p>
 * 通俗理解：就是电脑主板上的 USB 集线器——鼠标键盘（插件）插哪个口（注册）由集线器统一管理，
 * 系统（业务方）要用鼠标就说"鼠标"（按名调用），换键盘、加摄像头都不用拆主机（核心）。
 */
public class PluginManager {

    /** 插件登记表：插件名 → 插件实例（LinkedHashMap 保持注册顺序，输出清单时顺序稳定） */
    private final Map<String, Plugin> plugins = new LinkedHashMap<String, Plugin>();

    /**
     * 注册一个插件：同名插件后注册的覆盖先注册的（像"拔旧换新"）
     * @param plugin 要注册的插件
     */
    public void registerPlugin(Plugin plugin) {
        boolean existed = plugins.containsKey(plugin.getName());
        plugins.put(plugin.getName(), plugin);
        System.out.println("  [插件管理器] 注册插件 '" + plugin.getName() + "'（"
                + (existed ? "覆盖同名旧插件" : "首次注册") + "）");
    }

    /**
     * 查看已注册插件清单（返回副本，防止外部篡改登记表）
     * @return 已注册插件名称列表
     */
    public List<String> getPluginNames() {
        return new ArrayList<String>(plugins.keySet());
    }

    /**
     * 按名执行插件：核心只认"名字"，不感知插件内部实现；
     * 名字未注册时打印提示并返回 false——插件缺失不影响核心稳定运行
     * @param name 插件名
     * @param arg 传给插件的输入参数
     * @return 找到并执行成功返回 true；未注册返回 false
     */
    public boolean runPlugin(String name, String arg) {
        Plugin plugin = plugins.get(name);
        if (plugin == null) {
            System.out.println("  [插件管理器] 未找到名为 '" + name + "' 的插件，已忽略本次调用（核心不受影响）");
            return false;
        }
        System.out.println("  [插件管理器] 按名找到插件 '" + name + "'，执行结果：" + plugin.execute(arg));
        return true;
    }

    /**
     * 反射动态加载：按配置的类名批量加载插件（变体二：类名即配置，核心零修改）
     * 原理：Class.forName 按类名拿到类对象，再反射创建实例并注册；
     * 单个类名加载失败只打印提示并跳过，不影响其余插件（隔离故障）。
     * @param classNames 配置文件里读出来的插件类名清单
     * @return 加载成功的插件数量
     */
    public int loadAll(String... classNames) {
        int loaded = 0;
        for (String className : classNames) {
            try {
                Class<?> clazz = Class.forName(className);                          // 反射：按类名拿到 Class 对象
                Plugin plugin = (Plugin) clazz.getDeclaredConstructor().newInstance(); // 反射：创建插件实例
                registerPlugin(plugin);
                loaded++;
            } catch (ClassNotFoundException e) {
                System.out.println("  [插件管理器] 加载失败：找不到类 " + className + "（检查配置的类名是否拼写正确）");
            } catch (ReflectiveOperationException e) {
                System.out.println("  [插件管理器] 加载失败：无法实例化 " + className + "（" + e.getMessage() + "）");
            } catch (ClassCastException e) {
                System.out.println("  [插件管理器] 加载失败：" + className + " 没有实现 Plugin 接口");
            }
        }
        return loaded;
    }
}
