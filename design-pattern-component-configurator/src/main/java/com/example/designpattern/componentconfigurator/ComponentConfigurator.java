package com.example.designpattern.componentconfigurator;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 【组件配置器模式】(Component Configurator，架构类)——组件配置器：进程内核不重启，组件装卸调参全在线完成
 * 意图：把"运行时加载、卸载、重配置组件"三件事收拢到一个管理者手里——组件的一切
 *      生老病死（加载=start、卸载=stop、调参=reconfigure）都由配置器统一办理，
 *      进程（内核）从头到尾不重启。
 * 角色：配置器（Configurator）——模式的核心角色，组件的注册表与生命周期托管者。
 * 类结构：持有 Map&lt;String, Component&gt; 组件注册表；load(name, component) 登记并 start、
 *         unload(name) stop 并移除、reconfigure(name, params) 探测 Reconfigurable 能力
 *         后应用新参数；被 ComponentConfiguratorDemo 调用，与各组件协作。
 * 设计思路：注册表用 LinkedHashMap 保证遍历输出顺序与加载顺序一致（演示输出稳定）；
 *         load/unload 前后统一打配置器日志——"统一托管"的价值就是所有组件自动获得
 *         装卸留痕能力；reconfigure 用 instanceof 做能力探测（判断对象是否具备某接口
 *         能力），不支持可重配置的组件得到明确提示而不是报错崩溃（兜底容错）。
 * 适用场景（真实框架对照）：OSGi 框架的 bundle 管理（install/start/stop/update 在线完成）、
 *         JDK 的 ClassLoader 动态加载类、应用服务器的热部署——本模式的"配置器"就是
 *         这些框架中"生命周期管理中枢"的教学版。与微内核/插件对比：配置器强调
 *         生命周期管理（装卸+调参），微内核强调统一调度，插件强调动态扩展——三家常配合出现。
 * 通俗理解：机房管理员——服务器（进程内核）一直在转、从不关机，管理员在机架上
 *         热插拔硬盘（load/unload 组件）、现场拧旋钮（reconfigure 调参）；
 *         插拔登记表（注册表）就是管理员手里那本台账。
 */
public class ComponentConfigurator {

    /** 组件注册表：组件名 → 组件实例；LinkedHashMap 保证遍历顺序=加载顺序（演示输出稳定） */
    private final Map<String, Component> components = new LinkedHashMap<String, Component>();

    /**
     * 加载组件：登记进注册表并立即 start（组件随加载立刻上岗）
     *
     * @param name      组件名（之后按这个名字卸载/重配置）
     * @param component 组件实例（只要实现 Component 契约即可，配置器不认识具体类）
     */
    public void load(String name, Component component) {
        components.put(name, component);    // 登记进注册表
        System.out.println("  [配置器] 登记组件 \"" + name + "\"（" + component.getClass().getSimpleName() + "）");
        component.start();                  // 统一托管：加载即启动，启动动作由配置器统一触发
        System.out.println("  [配置器] 组件 \"" + name + "\" 加载完成（进程未重启）");
    }

    /**
     * 卸载组件：先 stop 再移出注册表（热卸载：只摘掉这一个组件，进程与其他组件照常运行）
     *
     * @param name 要卸载的组件名
     */
    public void unload(String name) {
        Component component = components.remove(name);   // 先摘出注册表
        if (component == null) {
            System.out.println("  [配置器] 卸载失败：组件 \"" + name + "\" 未加载（兜底容错，不崩溃）");
            return;
        }
        component.stop();   // 统一托管：卸载前先让组件体面收工（释放资源）
        System.out.println("  [配置器] 组件 \"" + name + "\" 已热卸载（其余组件不受影响，进程未重启）");
    }

    /**
     * 运行时重配置：给指定组件应用新参数（组件不停止、进程不重启）
     *
     * @param name   组件名
     * @param params 新参数表（键值对）
     * @param String 参数表 Map 的键与值类型均为 String（参数名与参数值都是文本）
     */
    public void reconfigure(String name, Map<String, String> params) {
        Component component = components.get(name);
        if (component == null) {
            System.out.println("  [配置器] 重配置失败：组件 \"" + name + "\" 未加载（兜底容错）");
            return;
        }
        // 能力探测：只有声明了 Reconfigurable 能力的组件才接受调参（能力接口的 instanceof 判断）
        if (component instanceof Reconfigurable) {
            System.out.println("  [配置器] 开始重配置组件 \"" + name + "\"（在线调参，不停机）");
            ((Reconfigurable) component).reconfigure(params);
        } else {
            System.out.println("  [配置器] 组件 \"" + name + "\" 不支持重配置（未声明 Reconfigurable 能力）");
        }
    }

    /**
     * 查询指定名字的组件是否已加载
     *
     * @param name 组件名
     * @return true=已加载，false=未加载
     */
    public boolean isLoaded(String name) {
        return components.containsKey(name);
    }
}
