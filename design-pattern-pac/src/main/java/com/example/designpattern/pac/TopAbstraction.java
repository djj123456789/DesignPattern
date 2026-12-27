package com.example.designpattern.pac;

/**
 * 【表示-抽象-控制模式】（Presentation-Abstraction-Control，架构类）——顶层抽象：保存对下级上报数据的汇总结果，只存数据与汇总逻辑
 * <p>
 * 意图：把交互式系统按"层级"组织，每个层级内部再拆成 表示（显示）、抽象（数据与逻辑）、控制（协调）三元组，
 *      层内自治、层间通过"控制"角色协作，从而让复杂界面/系统分层可控。
 * 角色：抽象（Abstraction）——PAC 三元组中"保存数据 + 干活"的部件，本类是顶层（汇总）抽象。
 * 类结构：被顶层控制 TopControl 持有并调用 addReading() 累计数据；
 *         被顶层表示 TopPresentation 读取并展示汇总结果；自身不引用本层其他角色。
 * 设计思路：顶层抽象不关心每一条温度是谁报的、怎么报上来的（那是控制的职责），
 *         只维护"累计了多少次、总和多少"，并提供平均值计算——这就是分层的好处：
 *         顶层只管汇总规则，底层只管采集细节，各层抽象互不干扰。
 * 适用场景：任何 PAC 层级中负责"领域状态与领域逻辑"的部件，尤其是需要跨下级数据做汇总的顶层。
 * Swing 对照：Swing 的模型层（如 AbstractTableModel 的子类）同样是"只存数据 + 提供计算"，
 *         渲染与事件分发交给组件其他部分，职责边界一致。
 * 通俗理解：公司里"总账会计"——基层报上来的每一笔数他都记一笔、累加求和，
 *         领导要平均值他张口就算，但基层怎么采集的、汇报员怎么念的，他一概不管。
 */
public class TopAbstraction {

    /** 累计上报次数：顶层汇总的第一个维度 */
    private int reportCount;

    /** 累计温度总和（℃）：顶层汇总的第二个维度，与次数相除即得平均值 */
    private double temperatureSum;

    /**
     * 创建顶层抽象：初始无任何汇总数据
     */
    public TopAbstraction() {
        this.reportCount = 0;
        this.temperatureSum = 0.0;
    }

    /**
     * 累计一次下级上报：次数 +1，总和累加（顶层抽象的核心汇总逻辑）
     * @param temperature 下级上报的温度值（℃）
     */
    public void addReading(double temperature) {
        reportCount++;
        temperatureSum += temperature;
    }

    /**
     * 获取累计上报次数
     * @return 已汇总的下级上报次数
     */
    public int getReportCount() {
        return reportCount;
    }

    /**
     * 获取累计温度总和
     * @return 已汇总的温度总和（℃）
     */
    public double getTemperatureSum() {
        return temperatureSum;
    }

    /**
     * 计算平均温度：汇总逻辑的对外出口，供表示层展示
     * @return 平均温度（℃）；尚无上报时返回 0
     */
    public double getAverageTemperature() {
        if (reportCount == 0) {
            return 0.0;
        }
        return temperatureSum / reportCount;
    }
}
