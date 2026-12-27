package com.example.designpattern.pac;

/**
 * 【表示-抽象-控制模式】（Presentation-Abstraction-Control，架构类）——底层抽象：只负责保存底层数据与业务逻辑，不碰显示、不碰协调
 * <p>
 * 意图：把交互式系统按"层级"组织，每个层级内部再拆成 表示（显示）、抽象（数据与逻辑）、控制（协调）三元组，
 *      层内自治、层间通过"控制"角色协作，从而让复杂界面/系统分层可控。
 * 角色：抽象（Abstraction）——PAC 三元组中"保存数据 + 干活"的部件，本类是底层（传感器）抽象。
 * 类结构：被底层控制 BottomControl 持有并驱动数据更新；
 *         被底层表示 BottomPresentation 读取并展示数据；自身不引用本层任何其他角色（只存数据）。
 * 设计思路：抽象把"温度采集值"这一状态封装起来，只暴露取值、改值两个口子；
 *         它既不打印（那是表示的活）、也不决定何时更新（那是控制的活），
 *         职责单一后，换显示方式或换协调策略都不用改它。
 * 适用场景：任何 PAC 层级中负责"领域状态与领域逻辑"的部件。
 * Swing 对照：Swing 组件的 Model（如 JTable 的 TableModel）就是抽象的工业实现——只存数据，
 *         渲染交给 View（表示），事件分发交给组件（控制），三者各司其职。
 * 通俗理解：公司里"干活的员工"——只负责把手头的数据（温度读数）记好、算好，
 *         怎么向领导汇报（表示）由汇报员管，什么时候干活由组长（控制）安排。
 */
public class BottomAbstraction {

    /** 传感器编号：标识这个底层抽象属于哪个采集点 */
    private final String sensorId;

    /** 当前温度采集值（℃），本层抽象保存的核心状态 */
    private double temperature;

    /**
     * 创建底层抽象：指定传感器编号，初始温度 0
     * @param sensorId 传感器编号，如 "s1"
     */
    public BottomAbstraction(String sensorId) {
        this.sensorId = sensorId;
        this.temperature = 0.0;
    }

    /**
     * 获取传感器编号
     * @return 传感器编号
     */
    public String getSensorId() {
        return sensorId;
    }

    /**
     * 获取当前温度采集值
     * @return 当前温度（℃）
     */
    public double getTemperature() {
        return temperature;
    }

    /**
     * 更新温度采集值：抽象对外提供的唯一"改数据"入口，由本层控制调用
     * @param newTemperature 新的温度采集值（℃）
     */
    public void updateTemperature(double newTemperature) {
        this.temperature = newTemperature;
    }

    /**
     * 文本化当前状态：便于表示层/演示程序打印
     * @return 形如 "传感器 s1 = 23.5℃" 的描述
     */
    @Override
    public String toString() {
        return "传感器 " + sensorId + " = " + temperature + "℃";
    }
}
