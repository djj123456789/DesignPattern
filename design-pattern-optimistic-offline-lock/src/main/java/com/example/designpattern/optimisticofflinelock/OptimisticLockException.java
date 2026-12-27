package com.example.designpattern.optimisticofflinelock;

/**
 * 【乐观离线锁模式】（Optimistic Offline Lock，PoEAA 架构模式）——并发冲突异常：保存时发现版本/时间戳不一致
 * <p>
 * 职责：当仓库在保存时发现"客户端持有的指纹"与"库中当前指纹"不一致时抛出，
 * 通知调用方"你读走之后数据被别人改过了"，由调用方决定重试或放弃。
 * <p>
 * 角色：冲突信号（Signal）——模式中检测到并发修改时抛出的自定义异常（白话：程序报错的一种方式，
 * 表示"发生冲突了"，可以被 catch 住做后续处理）。
 * <p>
 * 类结构：继承 RuntimeException（非受检异常：编译器不强制 catch，由业务代码按需捕获），
 * 仅携带冲突描述消息；本模块中由 VersionNumberDocumentRepository / TimestampDocumentRepository 抛出，
 * 由 OptimisticOfflineLockDemo 捕获演示。
 * <p>
 * 设计思路：用异常表达"并发冲突"比返回特殊值更清晰——调用方不用检查返回值，
 * 冲突路径与正常路径在代码上完全分开（try/catch 两段），且异常消息可携带双方版本号等诊断信息。
 * <p>
 * 适用场景：对照 JPA 的 javax.persistence.OptimisticLockException
 * （Spring Data JPA 提交时检测到 @Version 冲突就会抛这个异常，业务层捕获后提示用户"数据已被他人修改"）。
 * <p>
 * 通俗理解：就是图书馆管理员对还书人说的一句"抱歉，这本书在你借走期间已经换新版了"——
 * 一个明确的"冲突通知"，告诉你这次保存作废，需要重新基于新版来过。
 */
public class OptimisticLockException extends RuntimeException {

    /**
     * 构造冲突异常
     * @param message 冲突描述（含文档编号、双方版本号/时间戳等诊断信息）
     */
    public OptimisticLockException(String message) {
        super(message);
    }
}
