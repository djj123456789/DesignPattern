package com.example.designpattern.compositeentity;

/**
 * 【复合实体】(Composite Entity,J2EE 模式)——扩展粗粒度对象,在内部多聚合一个依赖对象并提供一次性整体同步。
 * <p>
 * 类结构:该扩展粗粒度对象在本模式中扮演"粗粒度对象 CoarseGrainedObject"的扩展角色,
 * 继承 CoarseGrainedObject 并额外持有 DependentObject3,
 * 原两个依赖对象的存取仍全部委托父类处理,与父类并列供上层复合实体使用。
 * <p>
 * 设计思路:演示"子数据扩展只改粗粒度对象内部"——新增第三份子数据时,
 * 只在本类内部多管理一个依赖对象,并以重载的 setData 一次写入三份数据、
 * 新增的 getAllData 一次取回三份数据,对外仍是"一次粗粒度调用整存整取"的接口形态;
 * 原 CoarseGrainedObject、CompositeEntity、Client 全部零改动。
 * <p>
 * 适用场景:复合实体需要扩展子数据维度、同时保持对外接口形态与既有调用方稳定时;
 * 对应实际框架中 DTO 增加字段后保持一次批量传输、JPA 实体级联保存新增嵌入对象的做法。
 * <p>
 * 通俗理解:钱包的新内胆——把硬币格、纸币格(父类管理)和新增的卡槽(本类管理)统统收进一个夹层,
 * 仍负责"整存"(一次 setData 把所有格子的零钱同时放好)和"整取"(一次 getAllData 把全部零钱一起取走),
 * 老钱包的钱照旧装,只是内胆多隔了一格。
 */
public class ExtendedCoarseGrainedObject extends CoarseGrainedObject {

    /** 新增的第三个依赖对象:扩展子数据的载体,原有两个依赖对象仍由父类管理 */
    private DependentObject3 object3 = new DependentObject3();

    /**
     * 一次调用同步更新三个依赖对象的数据:对外仍表现为一个"粗粒度"操作,
     * 前两份数据委托父类原逻辑写入,本类只负责新增的第三份。
     * @param d1 写入依赖对象一的数据
     * @param d2 写入依赖对象二的数据
     * @param d3 写入依赖对象三(新增)的数据
     */
    public void setData(String d1, String d2, String d3) {
        // 前两份数据沿用父类的整存逻辑:原行为一字不改
        super.setData(d1, d2);
        // 新增的第三份数据在本类内部同步写入:一次批量操作替代多次细碎调用,往返开销不因子数据变多而增加
        object3.setData(d3);
    }

    /**
     * 返回三个依赖对象的当前数据:一次取回全部子数据,避免多次往返。
     * @return 长度为 3 的字符串数组,依次为依赖对象一、二、三(新增)的数据
     */
    public String[] getAllData() {
        // 先经父类一次取回原有两份数据,再补上新增的第三份,整体打包一次返回
        String[] base = super.getData();
        return new String[] { base[0], base[1], object3.getData() };
    }
}
