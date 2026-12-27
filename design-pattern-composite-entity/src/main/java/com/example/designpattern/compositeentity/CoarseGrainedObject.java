package com.example.designpattern.compositeentity;

/**
 * 【复合实体】(Composite Entity,J2EE 模式)——粗粒度对象(Coarse-Grained Object:把多个细粒度对象打包成一个、对外提供一次性整体操作),聚合多个依赖对象并提供一次性整体同步。
 * <p>
 * 类结构:该粗粒度对象在本模式中扮演"粗粒度对象 CoarseGrainedObject"角色,
 * 持有 DependentObject1 与 DependentObject2 两个依赖对象,
 * 被 CompositeEntity 持有并调用,客户端完全看不到它的存在。
 * <p>
 * 设计思路:把对多个细粒度依赖对象(粒度:操作/对象的粗细程度,细=一次一小步,粗=一次一大步)的多轮 set/get 调用
 * 合并成一次粗粒度方法调用,一次往返即可完成全部子数据的读写,
 * 既减少远程调用次数(性能),又天然保证多个子对象的同步一致性(正确性)。
 * <p>
 * 适用场景:分布式/持久层场景下需要批量同步多个子数据时;
 * 对应实际框架中的数据传输对象 DTO 一次传输整组字段、
 * JPA 实体级联保存多个嵌入对象等做法。
 * <p>
 * 通俗理解:钱包的内胆——把硬币格、纸币格(两个依赖对象)统统收进一个夹层统一管理,
 * 负责"整存"(一次 setData 把所有格子的零钱同时放好)和"整取"(一次 getData 把全部零钱一起取走),
 * 而不是一格一格地分别存取,省去来回折腾的麻烦。
 */
public class CoarseGrainedObject {

    /** 组合进来的两个依赖对象:字段在构造时初始化,确保本对象随时可用 */
    private DependentObject1 object1 = new DependentObject1();
    private DependentObject2 object2 = new DependentObject2();

    /**
     * 一次调用同步更新两个依赖对象的数据:对外表现为一个"粗粒度"操作。
     * @param d1 写入依赖对象一的数据
     * @param d2 写入依赖对象二的数据
     */
    public void setData(String d1, String d2) {
        // 在同一个方法里连续写入两个依赖对象:一次批量操作替代多次细碎调用,减少调用开销(如分布式下的远程往返次数)
        object1.setData(d1);
        object2.setData(d2);
    }

    /**
     * 返回两个依赖对象的当前数据:一次取回全部子数据,避免多次往返。
     * @return 长度为 2 的字符串数组,依次为依赖对象一、二的数据
     */
    public String[] getData() {
        // 一次性读出两个依赖对象的数据并打包返回:一次批量读取替代多次细碎调用,减少调用开销,也保证拿到的是同一时刻的整体数据
        return new String[] { object1.getData(), object2.getData() };
    }
}
