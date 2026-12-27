package com.example.designpattern.plugin;

/**
 * 【插件模式】（Plugin，架构模式）——插件契约：声明所有插件必须提供的两个方法
 * <p>
 * 职责：定义插件与核心程序之间的"合同"——插件必须能报名字（getName）和执行任务（execute），
 * 核心程序面向本接口编程，完全不需要知道插件内部怎么实现。
 * <p>
 * 角色：插件契约（Plugin Contract）——插件模式的核心抽象，类似 JDK SPI 中的 Service Provider Interface（服务提供者接口）。
 * <p>
 * 类结构：被内置插件 GreetingPlugin / UpperCasePlugin 实现，也可被未来任何外部插件实现；
 * 由 PluginManager 统一登记、按名查找并调用。
 * <p>
 * 设计思路：核心只依赖接口不依赖实现（依赖倒置：高层模块不依赖低层细节，双方都依赖抽象），
 * 新增功能 = 写一个新类实现本接口，核心代码零修改——这就是"核心稳定 + 扩展隔离"的落地点。
 * <p>
 * 适用场景：浏览器扩展（Chrome 扩展都遵守同一套 manifest 契约）、
 * IDEA 插件（实现 Plugin 接口交给 PluginManager 加载）、
 * Spring Boot Starter（自动配置类注册到 Spring 容器，本质也是"可插拔的扩展契约"）、
 * JDK SPI（ServiceLoader 按 META-INF/services 配置的类名加载实现类）。
 * <p>
 * 通俗理解：就像电脑主机的 USB 口——所有外设（鼠标、U 盘、摄像头）都遵守"插上就能用"的同一个接口约定，
 * 主机（核心）不认识外设的内部构造，只要外设守约（实现 Plugin），插上（注册/加载）即可工作。
 */
public interface Plugin {

    /**
     * 获取插件名称：核心按这个名字找到并调用插件
     * @return 插件唯一名称
     */
    String getName();

    /**
     * 执行插件功能：接收输入参数并返回处理结果
     * @param arg 输入参数（含义由各插件自行解释）
     * @return 处理结果
     */
    String execute(String arg);
}
