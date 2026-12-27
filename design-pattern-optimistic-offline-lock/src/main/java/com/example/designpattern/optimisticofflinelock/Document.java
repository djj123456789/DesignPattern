package com.example.designpattern.optimisticofflinelock;

/**
 * 【乐观离线锁模式】（Optimistic Offline Lock，PoEAA 架构模式）——文档实体：被并发编辑的业务数据，携带冲突检测指纹
 * <p>
 * 职责：表示一份可"离线编辑"的文档（离线：读出来之后脱离数据库自由修改），
 * 除业务内容外还携带两个"冲突检测指纹"——版本号 version 与最后修改时间 lastModified，
 * 供仓库在保存那一刻比对，判断自己修改期间是否被别人动过。
 * <p>
 * 角色：实体（Entity）——模式中被编辑的业务对象；本模式没有"锁"这个对象，
 * 加锁的职责由仓库在提交时通过比对指纹完成（这就是"乐观"二字的含义：假设冲突很少发生）。
 * <p>
 * 类结构：四个字段 id/content/version/lastModified；提供拷贝构造（仓库返回副本，模拟"带走一份离线编辑"）、
 * modifyContent（修改内容，指纹不变——指纹记录的是"基于哪一版改的"）、
 * 包级私有的 incrementVersion/touch（仅供同包的仓库在保存成功后更新指纹）。
 * <p>
 * 设计思路：实体不加任何锁，冲突检测推迟到保存那一刻：仓库比对"实体持有的指纹"与"库中当前指纹"，
 * 一致说明没人动过，放行并把版本 +1；不一致说明有并发修改，拒绝本次保存。
 * version（每次成功保存 +1）与 lastModified（每次保存刷新时间戳）就是两种不同的指纹实现。
 * <p>
 * 适用场景：文档协同编辑、后台表单提交等"先读后改、读写之间隔很久"的场景；
 * 对照 JPA 的 @Version 字段（表里加一列 version，更新 SQL 自动带 where version = ? 校验）、
 * CAS（Compare And Swap，比较并交换：先比较旧值，一致才写入新值）的无锁并发思想。
 * <p>
 * 通俗理解：就像借一本图书馆的书——借走时书上盖着"第 3 版"，归还时管理员翻开比对：
 * 还是第 3 版就收下并盖上第 4 版；已经变成第 4 版，说明你借走期间有人换了新版，
 * 你的批注只能在新版上重做。这份 Document 就是那本"书"。
 */
public class Document {

    /** 文档编号（主键：唯一标识一条记录的字段） */
    private final String id;

    /** 文档内容（业务数据本体） */
    private String content;

    /** 版本号：每次成功保存 +1，用于检测"我读走之后是否被改过"（版本号指纹） */
    private int version;

    /** 最后修改时间戳：每次成功保存刷新，用于检测并发修改的第二种指纹（时间戳指纹） */
    private long lastModified;

    /**
     * 构造一份新文档：初始版本号为 1，修改时间记为当前时刻
     * @param id 文档编号
     * @param content 初始内容
     */
    public Document(String id, String content) {
        this.id = id;
        this.content = content;
        this.version = 1;
        this.lastModified = System.currentTimeMillis();
    }

    /**
     * 拷贝构造：完整复制一份文档（副本与原对象字段值相同但互不影响）
     * 用途：仓库返回副本，模拟"离线带走一份"，两个客户端各自持有独立副本互不干扰。
     * @param other 被复制的文档
     */
    public Document(Document other) {
        this.id = other.id;
        this.content = other.content;
        this.version = other.version;
        this.lastModified = other.lastModified;
    }

    /**
     * 修改文档内容：只改内容，指纹（版本号/修改时间）保持不变
     * 为什么指纹不动：指纹记录的是"我基于哪一版改的"，保存时仓库靠它判断库中是否还是那一版——
     * 自己先改了版本号反而会破坏这个判断依据。
     * @param newContent 新内容
     */
    public void modifyContent(String newContent) {
        this.content = newContent;
    }

    /**
     * 包级私有：保存成功后版本号 +1（模拟 JPA 提供者在提交时更新 @Version 字段）
     * 为什么包级私有：版本号是并发控制的依据，只允许同包的仓库在保存成功后更新，
     * 客户端无法擅自改版本号"骗过"冲突检测。
     */
    void incrementVersion() {
        this.version++;
    }

    /**
     * 包级私有：保存成功后刷新最后修改时间（作为时间戳指纹的最新值）
     * 为什么包级私有：同理，修改时间只能由仓库在保存成功时刷新。
     */
    void touch() {
        this.lastModified = System.currentTimeMillis();
    }

    /**
     * 包级私有：强制设置最后修改时间——时钟精度不足（同一毫秒内连续两次保存）时，
     * 仓库用它保证库中时间戳严格递增，避免"两次保存时间戳相同"导致冲突漏检。
     * 为什么包级私有：时间戳是并发控制的依据，只能由同包的仓库维护。
     * @param lastModified 要设置的时间戳（必须大于库中旧值）
     */
    void forceLastModified(long lastModified) {
        this.lastModified = lastModified;
    }

    /**
     * 获取文档编号
     * @return 文档编号
     */
    public String getId() {
        return id;
    }

    /**
     * 获取文档内容
     * @return 当前内容
     */
    public String getContent() {
        return content;
    }

    /**
     * 获取版本号（读走时的指纹，保存时靠它与库中比对）
     * @return 版本号
     */
    public int getVersion() {
        return version;
    }

    /**
     * 获取最后修改时间（时间戳指纹）
     * @return 修改时间戳（毫秒）
     */
    public long getLastModified() {
        return lastModified;
    }

    @Override
    public String toString() {
        return "Document{编号=" + id + ", 内容=" + content + ", 版本=v" + version + ", 修改时间=" + lastModified + "}";
    }
}
