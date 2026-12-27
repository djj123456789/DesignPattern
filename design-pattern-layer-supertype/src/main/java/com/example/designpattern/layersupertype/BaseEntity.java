package com.example.designpattern.layersupertype;

import java.util.concurrent.atomic.AtomicLong;

/**
 * 【层超类型模式】（Layer Supertype，PoEAA 架构模式；白话：同一层的所有对象共享一个统一"基类模板"，
 * 公共的字段与行为只写一遍）——层超类型：所有实体的公共基类
 * <p>
 * 职责：把"这一层每个对象都要有的东西"（公共字段 id + 公共行为 equals/hashCode/toString/自增编号生成）
 * 上提到一个抽象基类，供同层所有实体继承复用——就像公司工牌模板上统一印着"工号"一栏。
 * <p>
 * 角色：层超类型（Layer Supertype）——模式唯一核心角色。
 * <p>
 * 类结构：静态 AtomicLong NEXT_ID（全局编号发生器）+ 实例字段 id + 受保护构造（自动分配编号）+
 * equals/hashCode/toString/getId；本模块中由 User/Order 继承，LayerSupertypeDemo 演示复用效果。
 * <p>
 * 设计思路：同一层对象（这里是"实体"层）的公共代码只写一次，消除每个类里复制粘贴的 id/equals/hashCode/toString；
 * 编号由超类型统一分配（原子自增，线程安全），子类只写自己特有的字段与业务；
 * toString 用 getClass()（运行时返回实际子类类型）拼出子类名，子类调 super.toString() 即可无缝续写。
 * <p>
 * 适用场景：项目里所有实体共用的基类、DAO/Service/Controller 各层公共基类；
 * 对照 Spring 各层基类（如 Controller 基类统一异常处理）、MyBatis-Plus 的 BaseMapper/BaseEntity。
 * <p>
 * 通俗理解：公司工牌模板——同一层（所有员工）共用一张统一的工牌模板（基类），
 * 上面统一印着"工号"（公共字段 id）和统一格式；每个人（子类）拿到工牌后只贴自己的照片和姓名，
 * 不用自己重新设计一张工牌。
 */
public abstract class BaseEntity {

    /** 全局自增编号发生器：层超类型统一管理，同层所有实体共用同一个编号序列
     *  （AtomicLong.incrementAndGet 是原子操作（不可再分割的一步），并发创建实体时编号也不重号） */
    private static final AtomicLong NEXT_ID = new AtomicLong(0L);

    /** 公共字段：编号（主键，唯一标识一条记录）——同一层每个对象都有，故上提到超类型 */
    protected final Long id;

    /**
     * 受保护构造：创建实体时由超类型统一分配自增编号
     * 为什么 protected：只允许子类构造时调用，外部不能直接 new 一个"没有具体类型"的实体。
     */
    protected BaseEntity() {
        this.id = NEXT_ID.incrementAndGet();
    }

    /**
     * 获取编号
     * @return 自增编号
     */
    public Long getId() {
        return id;
    }

    /**
     * 统一相等判断：编号相同即同一实体（身份相等）
     * 为什么用 getClass() 严格比较：不同类型（如 User 与 Order）即使编号碰巧相同也不是同一实体。
     *
     * @param obj 待比较对象
     * @return true=同一实体（同引用，或同类型且编号相同）
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        BaseEntity other = (BaseEntity) obj;
        return id.equals(other.id);
    }

    /**
     * 与 equals 配套：按编号生成散列码（Java 通用契约：相等对象必须返回相同散列码）
     * @return 散列码
     */
    @Override
    public int hashCode() {
        return id.hashCode();
    }

    /**
     * 统一的 toString 前半部分：运行时类名 + 编号
     * 设计点：getClass().getSimpleName() 返回的是"实际子类"的名字（如 User），
     * 因此子类调用 super.toString() 再拼接自己的字段，即可得到"User{编号=1, 姓名=...}"的完整形态——
     * 公共格式只写一遍，子类各补各的。
     *
     * @return 形如 "User{编号=1" 的前缀（子类续写后补上右括号）
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() + "{编号=" + id;
    }
}
