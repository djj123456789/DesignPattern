package com.example.designpattern.compositeentity;

/**
 * 【复合实体】(Composite Entity,J2EE 模式)——依赖对象二,复合实体中需整体同步更新的子数据单元。
 * <p>
 * 类结构:该依赖对象在本模式中扮演"依赖对象 DependentObject"角色,
 * 与 DependentObject1 一起被 CoarseGrainedObject 持有并管理,
 * 客户端不直接接触本类,只能经 CoarseGrainedObject → CompositeEntity 间接读写其数据。
 * <p>
 * 设计思路:与 DependentObject1 并列构成复合实体的两个子数据维度,
 * 通过"同类子对象多个并列"体现复合实体对子对象的聚合与统一管理能力。
 * <p>
 * 适用场景:业务实体包含多组彼此独立但必须一致持久化的数据时;
 * 对应实际框架中 JPA 的 @Embeddable 嵌入对象、MyBatis 嵌套 ResultMap 的子对象等。
 * <p>
 * 通俗理解:钱包里装纸币的那一格——与硬币格(DependentObject1)并列的另一格零钱,
 * 同样只管好自己这一格的数据,从不单独对外露脸;整存整取时跟着整个钱包一起被读写。
 */
public class DependentObject2 {

    /** 子对象数据:由粗粒度对象统一写入与读取 */
    private String data;

    /**
     * 获取当前子对象数据。
     * @return 该依赖对象保存的数据字符串
     */
    public String getData() {
        return data;
    }

    /**
     * 设置子对象数据:仅允许上层粗粒度对象调用,保证统一更新入口。
     * @param data 要保存的数据字符串
     */
    public void setData(String data) {
        this.data = data;
    }
}
