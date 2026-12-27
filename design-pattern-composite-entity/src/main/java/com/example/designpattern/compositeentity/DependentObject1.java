package com.example.designpattern.compositeentity;

/**
 * 【复合实体】(Composite Entity,J2EE 模式)——依赖对象一(依赖对象:被别的对象持有、不能独立存活的小对象),复合实体中需整体同步更新的子数据单元。
 * <p>
 * 类结构:该依赖对象在本模式中扮演"依赖对象 DependentObject"角色,
 * 与 DependentObject2 一起被 CoarseGrainedObject 持有并管理,
 * 客户端不直接接触本类,只能经 CoarseGrainedObject → CompositeEntity 间接读写其数据。
 * <p>
 * 设计思路:把一个业务实体拆成多个可独立存在的子单元(如订单的客户资料、账单信息),
 * 各自封装自己的数据,却又被上层"整存整取"统一同步,
 * 解决细粒度对象各自为政、数据可能不一致的问题。
 * <p>
 * 适用场景:业务实体包含多组彼此独立但必须一致持久化的数据时;
 * 对应实际框架中 JPA 的 @Embeddable 嵌入对象(被嵌进宿主对象里、随宿主一起存取、不能独立存在的小对象)、MyBatis 嵌套 ResultMap 的子对象等。
 * <p>
 * 通俗理解:钱包里装硬币的那一格——作为"零钱"只能待在钱包里,自己管好自己这一格的数据(get/set),
 * 存取时由内胆(粗粒度对象)带着整个钱包一次性"整存整取",外人不会单独伸手来抓这一格零钱。
 */
public class DependentObject1 {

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
