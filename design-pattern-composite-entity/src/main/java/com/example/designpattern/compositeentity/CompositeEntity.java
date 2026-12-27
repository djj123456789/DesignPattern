package com.example.designpattern.compositeentity;

/**
 * 【复合实体】(Composite Entity,J2EE 模式)——复合实体,对外门面(门面:对外的统一接待窗口,内部细节一律不对外暴露),隐藏内部多个依赖对象的存在。
 * <p>
 * 类结构:该复合实体在本模式中扮演核心角色"组合实体 CompositeEntity",
 * 持有并唯一对外暴露 CoarseGrainedObject(粗粒度对象),
 * 被客户端(Client)直接持有并调用,
 * 处于"客户端 → 复合实体 → 粗粒度对象 → 依赖对象"调用链的最上层门面位置。
 * <p>
 * 设计思路:客户端只需认识"复合实体"这一个对象,
 * 内部无论拆成多少个依赖对象、如何组织粗粒度访问,都与客户端无关;
 * 复合实体自身不保存业务数据,只做转发,便于后续替换内部实现或增加缓存/事务逻辑。
 * <p>
 * 适用场景:业务实体结构复杂、子对象众多,而客户端只需要整体读写时;
 * 对应实际框架中的聚合根(Aggregate Root)门面、Spring Data JPA 的实体类
 * 封装多个嵌入对象等做法。
 * <p>
 * 通俗理解:钱包本身——对外只露出"把整个钱包存进来"和"把整个钱包拿走"两个动作,
 * 外人只跟钱包打交道,看不见里面有几个内胆、几格零钱;
 * 整存整取:零钱(依赖对象)装进钱包(本类),一次存取整个钱包,而不是一把一把抓零钱。
 */
public class CompositeEntity {

    /** 内部粗粒度对象:实际承载所有子数据,对外不可见 */
    private CoarseGrainedObject coarseGrainedObject = new CoarseGrainedObject();

    /**
     * 对外提供数据设置:一次写入全部子数据,客户端不感知内部有几个依赖对象。
     * @param d1 写入依赖对象一的数据
     * @param d2 写入依赖对象二的数据
     */
    public void setData(String d1, String d2) {
        // 把数据交给内部粗粒度对象一次性写回所有依赖对象:对外一次调用、内部批量完成,一次批量操作替代多次细碎调用,减少调用开销
        coarseGrainedObject.setData(d1, d2);
    }

    /**
     * 对外提供数据读取:返回全部子数据,屏蔽内部读取细节。
     * @return 全部子数据组成的字符串数组
     */
    public String[] getData() {
        // 经内部粗粒度对象一次性读出全部子数据:客户端一次取回整体,不必逐个依赖对象分别去取
        return coarseGrainedObject.getData();
    }
}
