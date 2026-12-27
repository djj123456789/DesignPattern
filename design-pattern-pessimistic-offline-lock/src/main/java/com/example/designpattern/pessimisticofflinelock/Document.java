package com.example.designpattern.pessimisticofflinelock;

/**
 * 【悲观离线锁模式】（Pessimistic Offline Lock，PoEAA 架构模式）——文档：被离线编辑的记录
 * <p>
 * 职责：表达一份文档记录（编号 + 内容），供编辑者"检出"后离线编辑、再"提交"回库；
 * 文档本身不携带任何锁信息——锁在锁管理器（LockManager）那张"借书登记本"上。
 * <p>
 * 角色：记录/实体（Record/Entity）——模式中被锁定的业务数据。
 * <p>
 * 类结构：字段 id（不可变）/content + 拷贝构造 + modifyContent/getter；
 * 本模块中由 DocumentRepository 入库、复制、保存，由 PessimisticOfflineLockDemo 模拟两个编辑者。
 * <p>
 * 设计思路：与乐观离线锁的 Document 不同，本类不需要 version/时间戳等"冲突检测指纹"——
 * 悲观锁把冲突挡在读取之前，谁拿到锁谁就独占编辑权，提交时不需要再校验。
 * <p>
 * 适用场景：与悲观离线锁配套，表达任何值得独占编辑的记录（合同、图纸、主数据）。
 * <p>
 * 通俗理解：图书馆里那本"书"——书本身不带借阅状态，谁借走了写在外面的登记本上；
 * 书还是那本书，锁在登记本。
 */
public class Document {

    /** 记录编号（主键，锁表按它登记） */
    private final int id;

    /** 文档内容 */
    private String content;

    /**
     * 构造文档
     * @param id 记录编号
     * @param content 初始内容
     */
    public Document(int id, String content) {
        this.id = id;
        this.content = content;
    }

    /**
     * 拷贝构造：复制一份副本，模拟"检出后带走一份离线编辑"（编辑副本不影响库中原件）
     * @param other 被复制的文档
     */
    public Document(Document other) {
        this.id = other.id;
        this.content = other.content;
    }

    /**
     * 离线修改内容（只改自己手里的副本）
     * @param newContent 新内容
     */
    public void modifyContent(String newContent) {
        this.content = newContent;
    }

    /**
     * 获取记录编号
     * @return 记录编号
     */
    public int getId() {
        return id;
    }

    /**
     * 获取当前内容
     * @return 内容
     */
    public String getContent() {
        return content;
    }

    @Override
    public String toString() {
        return "Document{编号=" + id + ", 内容=" + content + "}";
    }
}
