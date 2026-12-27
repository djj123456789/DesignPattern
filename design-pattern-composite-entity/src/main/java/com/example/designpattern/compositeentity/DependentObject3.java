package com.example.designpattern.compositeentity;

/**
 * 【复合实体】(Composite Entity,J2EE 模式)——依赖对象三(依赖对象:被别的对象持有、不能独立存活的小对象),复合实体扩展出来的第三个子数据单元。
 * <p>
 * 类结构:该依赖对象在本模式中扮演"依赖对象 DependentObject"角色,
 * 与 DependentObject1、DependentObject2 并列,
 * 被扩展粗粒度对象 ExtendedCoarseGrainedObject 持有并管理,
 * 客户端不直接接触本类,只能经上层粗粒度对象间接读写其数据。
 * <p>
 * 设计思路:演示"子数据扩展"的扩展方式——实体需要增加第三份子数据时,
 * 只需新增本依赖对象类,并让新的粗粒度对象在内部多管理它一份,
 * 原 DependentObject1/2、CoarseGrainedObject、CompositeEntity、Client 全部零改动,
 * 体现"子数据扩展只改粗粒度对象内部"的可扩展性。
 * <p>
 * 适用场景:业务实体需要扩展子数据维度、而既有数据与调用方必须保持稳定时;
 * 对应实际框架中 JPA 实体新增一个 @Embeddable 嵌入属性、MyBatis 嵌套 ResultMap 新增一个子映射的做法。
 * <p>
 * 通俗理解:钱包里新加的一格"卡槽"——与硬币格、纸币格并列的第三格,
 * 同样只管好自己这一格的数据,从不单独对外露脸;
 * 钱包换了个新内胆把三格一起收好,存取时仍是整个钱包一次性"整存整取"。
 */
public class DependentObject3 {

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
