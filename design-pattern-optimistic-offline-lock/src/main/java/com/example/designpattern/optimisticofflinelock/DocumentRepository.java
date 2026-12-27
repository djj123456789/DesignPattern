package com.example.designpattern.optimisticofflinelock;

/**
 * 【乐观离线锁模式】（Optimistic Offline Lock，PoEAA 架构模式）——仓库接口：按编号取文档、保存时校验并发冲突
 * <p>
 * 职责：声明文档存取的两个操作——findById 取出文档副本（离线带走编辑），
 * update 保存文档并在保存那一刻校验并发冲突（比对指纹，不一致抛 OptimisticLockException）。
 * <p>
 * 角色：抽象仓库（Repository）——模式中"保存时校验冲突"这一关键职责的抽象契约；
 * 具体校验策略由两个实现变体完成（版本号比对 / 修改时间比对）。
 * <p>
 * 类结构：接口只有两个方法；被 VersionNumberDocumentRepository（版本号指纹）与
 * TimestampDocumentRepository（时间戳指纹）实现，客户端面向本接口编程，可无缝切换校验策略。
 * <p>
 * 设计思路：把"存取契约"与"冲突检测策略"分开——两个实现类都遵守"冲突就抛异常"的同一契约，
 * 但用不同的指纹检测，演示乐观离线锁"校验时机相同、校验依据可变"的灵活性。
 * <p>
 * 适用场景：任何"先读后写"的持久化场景；对照 JPA Repository 接口 + @Version 自动冲突检测。
 * <p>
 * 通俗理解：接口就是图书馆的"借还规则"——不管管理员用"版本号"还是"借出时间"来核对，
 * 对外都是同一个动作：借（findById 带走一本）、还（update 归还并核对有没有被人换过）。
 */
public interface DocumentRepository {

    /**
     * 按编号取出文档副本（不持有任何锁，读走后即可离线编辑）
     * @param id 文档编号
     * @return 文档副本；不存在返回 null
     */
    Document findById(String id);

    /**
     * 保存文档：保存前比对指纹，不一致抛 OptimisticLockException；一致则保存成功并更新指纹
     * @param document 客户端编辑后的文档（携带读走时的指纹）
     * @return 保存成功后的最新文档（版本号已 +1）
     * @throws OptimisticLockException 指纹不一致（读走后被他人修改过）
     */
    Document update(Document document);
}
