package com.example.designpattern.compositeentity;

/**
 * 【复合实体】(Composite Entity,复合实体模式,J2EE 模式)——客户端,只与复合实体交互。
 * <p>
 * 角色:客户端 Client——调用链最上游的请求发起方。
 * <p>
 * 类结构:本类持有 CompositeEntity 引用,处于调用链最上游,
 * 对 CoarseGrainedObject 与 DependentObject 的存在完全无感知。
 * <p>
 * 设计思路:客户端被设计成"只认识一个门面对象",
 * 演示依赖对象数量、结构变化时客户端代码无需任何改动的解耦效果,
 * 也演示了一次粗粒度调用替代多次细粒度调用的优化方式。
 * <p>
 * 适用场景:表示层/服务层通过聚合根或门面对象整体操作业务数据时;
 * 对应实际框架中 Controller 只调用 Service 的一个方法完成整单业务处理的写法。
 * <p>
 * 通俗理解:到银行柜台办事的客户——只把整份单据交给柜员(复合实体)一次办完,
 * 不关心银行内部有多少个部门、几个系统在配合处理。
 */
public class Client {

    /** 客户端持有的复合实体:客户端唯一的交互对象 */
    private CompositeEntity entity = new CompositeEntity();

    /**
     * 一次调用更新全部子数据:客户端对内部依赖对象无感知。
     * @param d1 写入依赖对象一的数据
     * @param d2 写入依赖对象二的数据
     */
    public void setData(String d1, String d2) {
        // 一次调用就把全部子数据交给复合实体整体更新:演示"整存"特性——客户端不用挨个设置每个子对象
        entity.setData(d1, d2);
    }

    /**
     * 打印当前全部子数据:经复合实体一次取回全部数据并输出,验证整体同步效果。
     */
    public void printData() {
        // 一次 getData 就取回两个依赖对象的全部数据:演示"整取"特性——客户端不用分别问每个子对象要数据
        String[] data = entity.getData();
        System.out.println("子数据1 = " + data[0] + "，子数据2 = " + data[1]);
    }
}
