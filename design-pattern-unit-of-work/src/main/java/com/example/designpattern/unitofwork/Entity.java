package com.example.designpattern.unitofwork;

/**
 * 【工作单元模式】（Unit of Work，架构/持久层常用模式）——实体抽象基类：携带"修改状态"的业务对象
 * <p>
 * 职责：为所有业务实体提供"主键 + 修改状态"两大公共能力，
 * 让工作单元能识别每个对象"是新增的、改过的还是被删的"。
 * <p>
 * 角色：抽象实体（Entity）——本模式中被工作单元登记与追踪的对象抽象。
 * <p>
 * 类结构：包含 long 型主键 id 与内部枚举 EntityStatus（状态标记）；
 * 提供 markNew / markDirty / markRemoved / markUnchanged 四个状态标记方法；
 * User 实体继承本类，UnitOfWork 以本类类型统一登记各种实体。
 * <p>
 * 设计思路：把"对象改了没改"这件事显式记录在对象身上（状态标记），
 * 工作单元提交时只需检查每个实体的状态，就知道该执行 INSERT、UPDATE 还是 DELETE——
 * 解决"哪些对象被改过、该怎么写回数据库"的追踪问题，是工作单元模式的数据基础。
 * <p>
 * 适用场景：任何需要批量追踪对象变更、延迟到统一时机写回存储的场景；
 * 对应 JPA 中受管实体的状态（transient/managed/detached/removed）、Hibernate 的脏检查等。
 * <p>
 * 通俗理解：快递包裹上的"标签贴"——每个包裹（实体）身上贴一张标签：
 * "新到件"（NEW）、"被改单"（DIRTY）、"要退件"（REMOVED）、"没动过"（UNCHANGED）。
 * 仓库管理员（工作单元）下班前统一处理时，只要扫一眼标签就知道每个包裹该怎么处置。
 */
public abstract class Entity {

    /**
     * 实体状态枚举：记录一个实体相对数据库的"变化类型"，工作单元据此决定写回方式
     */
    public enum EntityStatus {
        /** 新增：数据库里还没有，提交时执行"插入" */
        NEW,
        /** 脏（被修改）：数据库里有但内容已改，提交时执行"更新" */
        DIRTY,
        /** 已删除：提交时执行"删除" */
        REMOVED,
        /** 未修改：与数据库一致，提交时无需操作 */
        UNCHANGED
    }

    /** 主键：实体在数据库中的唯一编号 */
    private long id;

    /** 状态标记：记录本实体相对数据库的变化类型，默认"未修改" */
    private EntityStatus status = EntityStatus.UNCHANGED;

    /**
     * 构造实体：只需提供主键，状态默认为"未修改"
     * @param id 主键编号
     */
    public Entity(long id) {
        this.id = id;
    }

    /**
     * 获取主键。
     * @return 主键编号
     */
    public long getId() {
        return id;
    }

    /**
     * 获取状态标记。
     * @return 当前状态（NEW / DIRTY / REMOVED / UNCHANGED 之一）
     */
    public EntityStatus getStatus() {
        return status;
    }

    /**
     * 标记为"新增"：数据库里还没有这条记录，提交时执行插入
     */
    public void markNew() {
        this.status = EntityStatus.NEW;
    }

    /**
     * 标记为"脏"（被修改）：数据库里有但内容已改，提交时执行更新
     */
    public void markDirty() {
        this.status = EntityStatus.DIRTY;
    }

    /**
     * 标记为"已删除"：提交时从数据库删除
     */
    public void markRemoved() {
        this.status = EntityStatus.REMOVED;
    }

    /**
     * 标记为"未修改"：提交或回滚完成后恢复默认状态
     */
    public void markUnchanged() {
        this.status = EntityStatus.UNCHANGED;
    }
}
