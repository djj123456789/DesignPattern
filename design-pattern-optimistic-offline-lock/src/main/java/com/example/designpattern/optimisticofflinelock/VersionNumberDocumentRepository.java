package com.example.designpattern.optimisticofflinelock;

import java.util.HashMap;
import java.util.Map;

/**
 * 【乐观离线锁模式】（Optimistic Offline Lock，PoEAA 架构模式）——仓库实现变体一：版本号比对检测冲突
 * <p>
 * 职责：以"版本号"作为冲突检测指纹的文档仓库——保存时比对传入文档的版本号与库中版本号，
 * 一致才放行并把版本号 +1，不一致抛 OptimisticLockException。
 * <p>
 * 角色：具体仓库（ConcreteRepository）——仓库接口的第一种实现变体。
 * <p>
 * 类结构：内部用 Map&lt;String, Document&gt; 模拟数据库表；findById 返回文档副本（模拟离线带走），
 * update 做"比对版本号 → 冲突抛异常 / 一致则版本 +1 落库"两段逻辑。
 * <p>
 * 设计思路：版本号是最常用、最可靠的乐观锁指纹——每次成功保存 +1，天然单调递增，
 * 不存在"两次保存撞出同一个值"的漏检问题；实现简单，JPA 的 @Version 采用的就是这种方案。
 * <p>
 * 适用场景：绝大多数"先读后写"并发场景的首选方案；对照 JPA @Version / Hibernate 乐观锁。
 * <p>
 * 通俗理解：管理员在每本书上盖"第 N 版"的章——你借走"第 3 版"，还书时还是第 3 版就收下并盖第 4 版；
 * 章已经变成第 4 版了，就说明你借走期间有人换过新版，你的批注只能在新版上重做。
 */
public class VersionNumberDocumentRepository implements DocumentRepository {

    /** 模拟数据库表：文档编号 → 库中当前文档 */
    private final Map<String, Document> store = new HashMap<String, Document>();

    /**
     * 按编号取出文档副本：返回拷贝，客户端"离线带走"的是副本，改坏也不影响库中数据
     * @param id 文档编号
     * @return 文档副本；不存在返回 null
     */
    @Override
    public Document findById(String id) {
        Document stored = store.get(id);
        if (stored == null) {
            return null;
        }
        Document copy = new Document(stored);   // 返回副本：模拟"离线带走一份"
        System.out.println("  [仓库] 取出文档副本 " + copy);
        return copy;
    }

    /**
     * 保存文档：比对版本号——一致则保存成功并版本 +1，不一致抛并发冲突异常
     * @param document 客户端编辑后的文档（版本号仍是"读走时"的版本）
     * @return 保存成功后的最新文档（版本号已 +1）
     * @throws OptimisticLockException 版本号不一致（读走后被他人修改过）
     */
    @Override
    public Document update(Document document) {
        Document current = store.get(document.getId());
        if (current == null) {
            // 库中没有该文档：首次保存，直接落库（版本号保持传入值 v1）
            Document saved = new Document(document);
            store.put(saved.getId(), saved);
            System.out.println("  [仓库] 首次保存成功 " + saved);
            return new Document(saved);
        }
        if (current.getVersion() != document.getVersion()) {
            // 冲突检测：客户端版本 ≠ 库中版本，说明读走之后有人保存过
            throw new OptimisticLockException("并发冲突：文档[" + document.getId() + "] 已被他人修改（"
                    + "你基于的版本 v" + document.getVersion() + "，库中当前版本 v" + current.getVersion() + "），本次保存被拒绝");
        }
        // 版本一致：保存成功，版本号 +1（下次保存必须基于这个新版本）
        Document saved = new Document(document);
        saved.incrementVersion();
        saved.touch();
        store.put(saved.getId(), saved);
        System.out.println("  [仓库] 保存成功，版本 v" + document.getVersion() + " → v" + saved.getVersion() + "：" + saved);
        return new Document(saved);
    }
}
