package com.example.designpattern.builder;

/**
 * 【建造者模式】（Builder，创建型）——指挥者：电脑装配流程
 * 意图：封装固定的装配顺序，只依赖抽象的 ComputerBuilder，不关心具体部件细节。
 * 角色：指挥者（Director）
 * 类结构：由客户端（BuilderDemo）创建并注入一个具体建造者（如 GameComputerBuilder）；
 *         本类只持有 ComputerBuilder 抽象引用，在 construct() 中按固定顺序驱动建造者，
 *         最终把建造者经 build() 产出的 Computer 交还给客户端。
 * 设计思路：把"构建步骤的编排顺序"从"构建细节"中剥离出来——顺序相对稳定
 *         （无论什么电脑，都是先 CPU、再显卡/内存/硬盘），而每个部件装什么则千差万别；
 *         若让客户端自己一步步调用建造者，顺序编排代码会在每个调用点重复；
 *         集中到 Director 后只需一处维护，换一个建造者即可复用同一套流程。
 * 适用场景：多个产品变体共享同一套构建顺序、仅部件实现不同时；
 *         若未来顺序本身也要变化，可新增其他指挥者（或新方法），完全不需改动任何建造者。
 */
public class Director {

    private ComputerBuilder builder;    // 持有抽象建造者：面向接口而非具体类，天然支持任意建造者变体

    /**
     * 构造指挥者，注入具体建造者实现
     * 入参声明为 ComputerBuilder 接口：指挥者因此不认识任何具体建造者，
     * 客户端换一个实现即可产出另一套配置，指挥者代码零改动。
     *
     * @param builder 具体建造者（游戏机/办公机等）
     */
    public Director(ComputerBuilder builder) {
        this.builder = builder;
    }

    /**
     * 固定装配顺序：CPU → 显卡 → 内存 → 硬盘，换建造者即产出不同配置
     * 为什么把顺序固定在这里：装配步骤对所有电脑都成立，客户端无需关心编排细节，
     * 换一个建造者即可复用同一流程产出另一套配置，顺序代码只在指挥者里维护一份。
     *
     * @return 按固定顺序装配完成的电脑产品
     */
    public Computer construct() {
        // 为什么写成链式调用：各 buildXxx 步骤都返回 this，装配流程可以一行连贯写就，步骤一目了然不易漏
        return builder.buildCpu()
                .buildGpu()
                .buildMemory()
                .buildDisk()
                .build();   // 收尾步骤：所有部件就绪，返回最终产品
    }
}
