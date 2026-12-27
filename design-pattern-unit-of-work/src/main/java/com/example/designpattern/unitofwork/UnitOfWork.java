package com.example.designpattern.unitofwork;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 【工作单元模式】（Unit of Work，架构/持久层常用模式）——工作单元：把一批修改先登记、后统一提交
 * <p>
 * 职责：作为"变更登记处"，接收客户端登记的新增/修改/删除，
 * 在提交（commit）时统一校验并一次性写回数据库；
 * 任一失败则整体回滚（丢弃全部登记，数据库分毫不动）。
 * <p>
 * 角色：工作单元（UnitOfWork）——本模式的核心角色，一批变更的唯一协调者。
 * <p>
 * 类结构：内部持有一张"登记表" Map&lt;Long, Entity&gt;（主键 → 实体），
 * 同时充当身份映射（Identity Map：同一主键只保留一个实例，避免重复加载）；
 * 提供 registerNew / registerDirty / registerRemoved 三个登记方法、
 * get（先查登记表，查不到才从数据库加载并登记）、
 * commit（统一提交）、rollback（显式回滚）、pendingEntities（查看待提交清单）。
 * <p>
 * 设计思路：把"改一个对象就立刻写一次数据库"变成"先登记一批改动、最后一次性写库"：
 * 好处一是减少数据库往返（性能），二是把一批操作当作整体——
 * 提交前先整体校验，任何一个实体不合法就全部放弃（回滚），
 * 模拟"事务"（一组要么全成功、要么全失败的操作）的原子性；
 * 内存演示版用"登记表丢弃即回滚"模拟真实数据库的 ROLLBACK。
 * <p>
 * 适用场景：一次业务操作涉及多个对象变更、需要整体成败的场景（下单 + 扣库存 + 记账必须同生共死）；
 * 对应 JPA 的 EntityManager、Hibernate 的 Session、MyBatis 的 SqlSession 等。
 * <p>
 * 通俗理解：餐厅点餐的"记菜员"——顾客一道道点菜（登记），记菜员只往本子上记，后厨先不动；
 * 等顾客确认"就这些了"（提交），记菜员才把整张单子一次性交给后厨；
 * 若发现某道菜做不了（校验失败），整张单子作废（回滚），后厨一道菜都不做。
 */
public class UnitOfWork {

    /** 登记表：主键 → 实体。同一主键只登记一个实例（身份映射），避免同一对象重复加载两份 */
    private Map<Long, Entity> registered = new HashMap<Long, Entity>();

    /**
     * 登记"新增"：数据库里还没有的新实体，提交时执行插入
     * @param entity 新建的实体（本方法会自动为其标记"新增"状态）
     */
    public void registerNew(Entity entity) {
        entity.markNew();
        registered.put(entity.getId(), entity);
        System.out.println("  [登记] 新增 " + entity);
    }

    /**
     * 登记"修改"：内容已改的实体，提交时执行更新
     * @param entity 已修改的实体（本方法会自动为其标记"修改"状态）
     */
    public void registerDirty(Entity entity) {
        entity.markDirty();
        registered.put(entity.getId(), entity);
        System.out.println("  [登记] 修改 " + entity);
    }

    /**
     * 登记"删除"：要移除的实体，提交时执行删除
     * @param entity 待删除的实体（本方法会自动为其标记"删除"状态）
     */
    public void registerRemoved(Entity entity) {
        entity.markRemoved();
        registered.put(entity.getId(), entity);
        System.out.println("  [登记] 删除 " + entity);
    }

    /**
     * 按主键获取实体：先查登记表（身份映射，命中说明本单元已改过它），
     * 未命中才从数据库加载副本并登记为"未修改"（模拟"先读后改"的典型流程）
     * @param id 主键编号
     * @return 对应实体；登记表和数据库都没有时返回 null
     */
    public Entity get(long id) {
        Entity entity = registered.get(id);
        if (entity != null) {
            return entity;                     // 身份映射命中：返回本单元内已登记的那个实例
        }
        entity = InMemoryDatabase.find(id);    // 未命中：从数据库读副本，切断与台账原件的引用
        if (entity != null) {
            registered.put(id, entity);        // 顺手登记，后续改动都发生在这个副本上
        }
        return entity;
    }

    /**
     * 统一提交：先整体校验全部登记，全部合法才一次性写回数据库；任一不合法则整体回滚
     * @return 提交成功返回 true；校验失败整体回滚返回 false
     */
    public boolean commit() {
        System.out.println("  [提交] 开始统一校验并写库...");
        // 第一步：整体校验——只要有一个实体不合法，整批放弃（模拟事务的原子性）
        for (Entity entity : registered.values()) {
            if (entity instanceof User && !((User) entity).isValid()) {
                System.out.println("  [提交失败] " + entity + " 数据不合法，整体回滚！");
                rollback();
                return false;
            }
        }
        // 第二步：全部合法，按状态逐条写回数据库（模拟事务中的 COMMIT）
        for (Entity entity : registered.values()) {
            if (entity.getStatus() == Entity.EntityStatus.REMOVED) {
                InMemoryDatabase.delete(entity.getId());
                System.out.println("  [写库] 删除 id=" + entity.getId());
            } else {
                // NEW（插入）与 DIRTY（更新）在模拟表中都是"按主键覆盖写入"
                InMemoryDatabase.save(entity);
                System.out.println("  [写库] 保存 " + entity);
            }
        }
        clear();
        System.out.println("  [提交成功] 全部改动已写入数据库");
        return true;
    }

    /**
     * 回滚：丢弃全部登记，数据库分毫不动（模拟事务中的 ROLLBACK）
     */
    public void rollback() {
        System.out.println("  [回滚] 丢弃全部已登记的改动，数据库保持不变");
        clear();
    }

    /**
     * 查看待提交清单：返回当前已登记实体的列表，便于演示"先登记后提交"的中间状态
     * @return 已登记实体的列表（副本，防止外部篡改登记表）
     */
    public List<Entity> pendingEntities() {
        return new ArrayList<Entity>(registered.values());
    }

    /**
     * 清空登记表并重置状态：提交或回滚后调用，让本工作单元可继续复用
     */
    private void clear() {
        for (Entity entity : registered.values()) {
            entity.markUnchanged();
        }
        registered.clear();
    }
}
