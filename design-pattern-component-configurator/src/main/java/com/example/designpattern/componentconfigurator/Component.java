package com.example.designpattern.componentconfigurator;

/**
 * 【组件配置器模式】(Component Configurator，架构类)——组件接口：一切可插拔单元的"启停"生命周期契约
 * 意图：让所有可动态装卸的功能单元遵守同一份生命周期契约——开始干活先 start、
 *      收工离场先 stop；配置器只认这份契约，就能统一管理任何组件。
 * 角色：组件（Component）——配置器托管的对象；每个具体组件是可热插拔（运行时装卸）的功能单元。
 * 类结构：只有 start()/stop() 两个生命周期方法；被 LogComponent（日志组件）与
 *         MetricComponent（监控组件）实现，被 ComponentConfigurator 统一托管。
 * 设计思路：把"每个组件都有自己的一套启动套路"收敛成两个标准动作，配置器就能
 *         面向接口编程、不认识任何具体组件（开闭原则：对扩展开放、对修改关闭）——
 *         未来新增"缓存组件"只需实现 Component，配置器一行不改。
 * 适用场景（真实框架对照）：OSGi 规范里 bundle 的 start/stop 生命周期、
 *         JDK 动态加载的模块（ClassLoader 加载的类同样先有"加载/初始化"契约）、
 *         Spring 的 Lifecycle/SmartLifecycle 接口——bean 的 start/stop 回调与
 *         本接口是同一个思想（Spring 把生命周期细化成了更多阶段）。
 * 通俗理解：机房里所有可插拔设备的"电源开关标准"——不管硬盘还是内存条，
 *         都只有"开（start）"和"关（stop）"两个动作；管理员（配置器）只会按这两个键，
 *         就能管天下设备。
 */
public interface Component {

    /**
     * 启动组件：组件开始对外提供能力（如开始写日志、开始采集监控数据）
     */
    void start();

    /**
     * 停止组件：组件收工离场、释放占用资源（如关闭文件句柄、停掉采集线程）
     */
    void stop();
}
