package com.example.designpattern.compositeentity;

/**
 * 【复合实体】(Composite Entity,J2EE 模式)模式演示:
 * 客户端只与复合实体交互,内部多个子对象一次调用即整体一致更新。
 * <p>
 * 类结构:本演示类作为程序入口,客户端角色由同包独立类 Client 承担(角色见其类注释),
 * 演示"客户端 → 复合实体 → 粗粒度对象 → 依赖对象"的完整调用链。
 * <p>
 * 设计思路:通过三次打印对比,直观展示复合实体对子数据的"整存整取":
 * 客户端每次只需一次 setData 调用,内部所有依赖对象即被同步更新,
 * 从而体现减少远程调用次数与保证数据一致性的双重价值。
 * <p>
 * 适用场景:对应实际开发中"服务层一次 DTO 入参更新整张业务表/整组关联字段"的场景;
 * 类似 JPA 聚合根一次 save 级联保存所有嵌入对象、MyBatis 一次 update 更新多字段。
 * <p>
 * 通俗理解:银行柜台窗口——客户(客户端)一次把整张单据交给柜员(复合实体),
 * 柜员内部联动多个部门(依赖对象)一起办完,客户不用挨个部门跑。
 * <p>
 * 运行方式:java com.example.designpattern.compositeentity.CompositeEntityDemo
 */
public class CompositeEntityDemo {

    /**
     * 程序入口:按步骤演示复合实体模式的整体同步更新能力。
     * @param args 命令行参数(本演示未使用)
     */
    public static void main(String[] args) {
        System.out.println("========== 复合实体（Composite Entity）演示 ==========");

        // 1. 客户端只拿到复合实体这一个对象:展示门面结构,内部依赖对象对客户端完全透明
        Client client = new Client();
        System.out.println("[初始状态]");
        client.printData();

        // 2. 一次设置两段数据:内部两个依赖对象被同时同步——演示"一次粗粒度调用"省去多次细粒度往返
        System.out.println("[setData(\"北京\", \"上海\") 一次同步全部]");
        client.setData("北京", "上海");
        client.printData();

        // 3. 再次设置:依旧一次调用,两个子对象数据保持一致更新——证明每次操作都是整体一致的
        System.out.println("[setData(\"广州\", \"深圳\") 再次整体更新]");
        client.setData("广州", "深圳");
        client.printData();

        // 4.【新增演示】子数据扩展:新增 DependentObject3 后,仅扩展粗粒度对象内部去管理第三份子数据,
        // 原有 Client/CompositeEntity/CoarseGrainedObject/DependentObject1/2 等类一字未改——
        // 演示"子数据扩展只改粗粒度对象内部",对外仍是一次 setData/一次 getData 的整存整取接口形态
        System.out.println("[扩展粗粒度对象 setData(\"北京\", \"上海\", \"成都\") 一次同步三份子数据]");
        ExtendedCoarseGrainedObject extendedCoarse = new ExtendedCoarseGrainedObject();
        extendedCoarse.setData("北京", "上海", "成都");
        String[] allData = extendedCoarse.getAllData();
        System.out.println("子数据1 = " + allData[0] + "，子数据2 = " + allData[1] + "，子数据3 = " + allData[2]);

        // 5.【新增演示】扩展后的粗粒度对象兼容原双参数调用:父类整存整取逻辑照常可用,
        // 证明子数据扩展对原有行为零影响(扩展而非修改)
        System.out.println("[扩展粗粒度对象 setData(\"天津\", \"重庆\") 原双参数调用不受影响]");
        extendedCoarse.setData("天津", "重庆");
        String[] baseData = extendedCoarse.getData();
        System.out.println("子数据1 = " + baseData[0] + "，子数据2 = " + baseData[1]);

        System.out.println("==================================================");
    }
}
