package com.example.designpattern.optimisticofflinelock;

import java.util.HashMap;
import java.util.Map;

/**
 * 【乐观离线锁模式】（Optimistic Offline Lock，PoEAA 架构模式）——仓库实现变体二：修改时间戳比对检测冲突
 * <p>
 * 职责：以"最后修改时间"作为冲突检测指纹的文档仓库——保存时比对传入文档的修改时间与库中修改时间，
 * 一致才放行并刷新时间戳，不一致抛 OptimisticLockException。
 * <p>
 * 角色：具体仓库（ConcreteRepository）——仓库接口的第二种实现变体。
 * <p>
 * 类结构：内部用 Map&lt;String, Document&gt; 模拟数据库表；findById 返回文档副本，
 * update 做"比对修改时间 → 冲突抛异常 / 一致则版本 +1、刷新时间戳落库"两段逻辑。
 * <p>
 * 设计思路：时间戳方案用"最后修改时间"当指纹，实现直观、还能顺带展示"何时被改过"；
 * 但依赖系统时钟精度——若两次保存发生在同一毫秒内，时间戳可能相同而漏检冲突，
 * 所以生产环境更常用版本号方案，时间戳方案一般作为辅助信息（如乐观锁校验 + 展示修改时间）。
 * <p>
 * 适用场景：对"何时被改"有展示诉求、且并发保存频率不高的场景。
 * <p>
 * 通俗理解：管理员不盖版本章，而是记"借出时间"——你还书时他核对：借出时间对得上就收下并重记时间，
 * 对不上说明这本书在你借走期间被动过手脚，归还被拒。
 */
public class TimestampDocumentRepository implements DocumentRepository {

    /** 模拟数据库表：文档编号 → 库中当前文档 */
    private final Map<String, Document> store = new HashMap<String, Document>();

    /**
     * 按编号取出文档副本：返回拷贝，模拟"离线带走一份"
     * @param id 文档编号
     * @return 文档副本；不存在返回 null
     */
    @Override
    public Document findById(String id) {
        Document stored = store.get(id);
        if (stored == null) {
            return null;
        }
        Document copy = new Document(stored);
        System.out.println("  [仓库] 取出文档副本 " + copy);
        return copy;
    }

    /**
     * 保存文档：比对修改时间——一致则保存成功并刷新时间戳，不一致抛并发冲突异常
     * @param document 客户端编辑后的文档（修改时间仍是"读走时"的时间）
     * @return 保存成功后的最新文档（版本号已 +1、时间戳已刷新）
     * @throws OptimisticLockException 修改时间不一致（读走后被他人修改过）
     */
    @Override
    public Document update(Document document) {
        Document current = store.get(document.getId());
        if (current == null) {
            // 库中没有该文档：首次保存，直接落库
            Document saved = new Document(document);
            store.put(saved.getId(), saved);
            System.out.println("  [仓库] 首次保存成功 " + saved);
            return new Document(saved);
        }
        if (current.getLastModified() != document.getLastModified()) {
            // 冲突检测：客户端修改时间 ≠ 库中修改时间，说明读走之后有人保存过
            throw new OptimisticLockException("并发冲突：文档[" + document.getId() + "] 已被他人修改（"
                    + "你基于的修改时间 " + document.getLastModified() + "，库中当前修改时间 " + current.getLastModified() + "），本次保存被拒绝");
        }
        // 时间戳一致：保存成功，刷新库中时间戳指纹（版本号也照常 +1）
        Document saved = new Document(document);
        saved.incrementVersion();
        saved.touch();
        if (saved.getLastModified() <= current.getLastModified()) {
            // 时钟精度不足（同一毫秒内连续保存）时，强制时间戳严格递增——否则下次冲突检测可能漏检
            saved.forceLastModified(current.getLastModified() + 1);
        }
        store.put(saved.getId(), saved);
        System.out.println("  [仓库] 保存成功（时间戳已刷新），版本 v" + document.getVersion() + " → v" + saved.getVersion() + "：" + saved);
        return new Document(saved);
    }
}
