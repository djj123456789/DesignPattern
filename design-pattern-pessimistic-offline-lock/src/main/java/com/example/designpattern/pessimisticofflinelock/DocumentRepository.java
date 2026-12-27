package com.example.designpattern.pessimisticofflinelock;

import java.util.HashMap;
import java.util.Map;

/**
 * 【悲观离线锁模式】（Pessimistic Offline Lock，PoEAA 架构模式）——仓库：
 * 提供"检出（加锁+加载）"与"提交（保存+释放锁）"两个操作
 * <p>
 * 职责：把"锁"与"数据"打包成业务操作——checkout 先向 LockManager 加锁、成功后才加载数据；
 * commit 先保存数据、再释放锁。客户端只面对这两个动作，不用分别操作锁表和数据表。
 * <p>
 * 角色：仓库（Repository）——模式的门面（统一入口），锁管理器与存储表的"调度员"。
 * <p>
 * 类结构：字段 lockManager（锁管理器）+ storage（模拟数据库表：id → Document）；
 * 提供 createDocument/checkout/commit/getStoredContent；
 * 本模块中由 PessimisticOfflineLockDemo 通过它完成"检出-冲突-提交"全流程。
 * <p>
 * 设计思路：先加锁后加载（锁不到就绝不把数据交给第二个人），先保存后释放（数据落库前锁一直有效），
 * 两个顺序是悲观离线锁正确性的关键；检出返回副本，模拟"离线编辑"——编辑期间锁一直挂在锁表上。
 * <p>
 * 适用场景：文档管理系统、后台编辑表单等"长事务"（用户修改耗时很长）编辑场景；
 * 对照 SVN 的 lock-modify-unlock 工作流、数据库 SELECT ... FOR UPDATE 后的 UPDATE。
 * <p>
 * 通俗理解：图书馆柜台的服务员——借书（检出）时先查登记本、登记、再拿书给你；
 * 还书（提交）时先把书收进库、再划掉登记。读者从头到尾只需说"借"或"还"。
 */
public class DocumentRepository {

    /** 锁管理器：记录"哪条记录被谁锁定" */
    private final LockManager lockManager;

    /** 模拟数据库表：记录 id → 文档 */
    private final Map<Integer, Document> storage = new HashMap<Integer, Document>();

    /**
     * 构造仓库
     * @param lockManager 锁管理器（可由多个仓库共享同一张锁表）
     */
    public DocumentRepository(LockManager lockManager) {
        this.lockManager = lockManager;
    }

    /**
     * 新建文档入库（模拟初始数据准备；新记录还不存在并发问题，无需加锁）
     * @param document 新文档
     */
    public void createDocument(Document document) {
        storage.put(document.getId(), document);
    }

    /**
     * 检出：先加锁、再加载——加锁失败（被他人持有）时抛出锁冲突，数据不会交给第二个人
     * 为什么先加锁后加载：若先加载再加锁，锁失败时数据已经流出，别人就可以无锁编辑。
     * 为什么返回副本：模拟"带走一份离线编辑"——库中原件保持不动，等提交时才覆盖。
     *
     * @param recordId 记录编号
     * @param owner 检出者（持有者）姓名
     * @return 文档副本（离线编辑用）
     * @throws LockConflictException 记录已被他人锁定时抛出
     * @throws IllegalArgumentException 记录不存在时抛出
     */
    public Document checkout(int recordId, String owner) {
        // 第 1 步：加锁——被他人持有时这里直接抛 LockConflictException，连数据都碰不到
        lockManager.acquire(recordId, owner);
        // 第 2 步：加载——锁已到手，独占访问记录
        Document stored = storage.get(recordId);
        if (stored == null) {
            // 记录不存在：回滚本次加锁，避免留下"锁着不存在的记录"的脏锁
            lockManager.release(recordId, owner);
            throw new IllegalArgumentException("记录不存在：" + recordId);
        }
        return new Document(stored);
    }

    /**
     * 提交：先保存、再释放锁——数据落库前锁始终有效
     * 为什么先保存后释放：若先释放再保存，释放与保存之间的空档别人就能检出旧数据。
     * 谁能提交：release 会校验"只有持有者才能释放"，因此别人无法替持有者提交。
     *
     * @param document 编辑后的文档副本
     * @param owner 提交者（必须是持有者）
     * @throws LockConflictException 提交者不是持有者时抛出
     */
    public void commit(Document document, String owner) {
        // 第 1 步：保存——覆盖库中原件
        storage.put(document.getId(), document);
        // 第 2 步：释放锁——记录重新对所有人开放
        lockManager.release(document.getId(), owner);
    }

    /**
     * 查看库中当前内容（只读，供演示打印）
     * @param recordId 记录编号
     * @return 库中当前文档；不存在时返回 null
     */
    public Document getStoredContent(int recordId) {
        return storage.get(recordId);
    }
}
