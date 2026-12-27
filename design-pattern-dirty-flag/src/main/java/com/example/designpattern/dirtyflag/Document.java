package com.example.designpattern.dirtyflag;

/**
 * 【脏标记模式】(Dirty Flag，并发模式)——文档（Document）：带脏标志的自动保存对象
 * 职责：保存文档内容与脏标志（dirty，白话：一份"这数据改过、该重新保存了"的记号）；
 *       setContent 修改内容时把 dirty 置为 true；save() 只在 dirty 为 true 时真正保存并清除标志，
 *       否则打印"无修改，跳过"——用标志避免无谓的重复计算/IO。
 * 角色：带脏标志的对象（Dirty Object）——模式的核心：它用一个小小布尔值记住"我变没变"。
 * 类结构：两个字段 content（内容）与 dirty（脏标志）；setContent/save 都用 synchronized
 *         修饰（同步锁：同一时刻只允许一个线程进入），保证"检查标志 → 保存 → 清标志"
 *         是一个原子动作（白话：中间不会被别的线程插一杠子），编辑线程与自动保存线程
 *         并发也不丢修改。
 * 设计思路：保存（写磁盘）是昂贵操作，用脏标志把"每次都保存"优化成"改了才保存"——
 *         典型的用空间换时间：一个布尔值换掉成百上千次无谓 IO。
 *         对照真实框架：Hibernate 的脏检查（dirty checking）就是给实体对象维护一份
 *         数据快照，事务提交时对比找出"变脏"的字段，只对它们生成 UPDATE 语句。
 * 适用场景：自动保存、缓存失效标记、游戏渲染脏矩形、数据库实体变更跟踪等。
 * 通俗理解：Word 文档标题栏上的小圆点——文档改过，小圆点亮起（dirty=true）；
 *         保存时只保存有改动的文档，保存完小圆点熄灭；没改过就直接跳过，不白写一次磁盘。
 */
public class Document {

    /** 模拟写盘耗时（毫秒）：衬出"跳过保存"省下的时间 */
    private static final long SAVE_MILLIS = 500L;

    /** 文档内容 */
    private String content;

    /** 脏标志：true 表示内容自上次保存后又被修改过，需要重新保存 */
    private boolean dirty;

    /**
     * 构造文档：新建文档视为"已保存"状态，脏标志为 false
     *
     * @param content 初始内容
     */
    public Document(String content) {
        this.content = content;
        this.dirty = false; // 刚创建/刚保存过：内容与磁盘一致，不脏
    }

    /**
     * 修改内容并打上脏标志（模拟用户编辑）
     * 说明：synchronized 保证"改内容 + 置脏标志"一步完成，
     *       保存线程不会看到改了一半的状态。
     *
     * @param newContent 新内容
     */
    public synchronized void setContent(String newContent) {
        this.content = newContent;
        this.dirty = true; // 演示特征：任何修改都会点亮脏标志——"我变了，下次要保存我"
        System.out.println("    [文档] 内容已修改：" + newContent);
    }

    /**
     * 保存文档（带脏检查）：脏标志为 true 才真正写盘，保存后清除标志；
     * 否则打印"无修改，跳过"——不浪费一次写盘。
     * 说明：整个方法 synchronized，让"检查 → 保存 → 清标志"成为原子动作，
     *       避免"保存期间用户又修改、标志却被清掉"的丢更新（lost update）问题。
     */
    public synchronized void save() {
        if (!dirty) { // 脏检查（dirty check）：不脏 → 跳过，这是模式的核心判断
            System.out.println("    [文档] 无修改，跳过保存（脏标志为 false，不浪费一次写盘）");
            return;
        }
        System.out.println("    [文档] 有修改，开始保存到磁盘：" + content);
        try {
            Thread.sleep(SAVE_MILLIS); // 模拟写盘耗时：保存是昂贵操作，能省一次是一次
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
        }
        dirty = false; // 保存完成：内容与磁盘一致，熄灭脏标志
        System.out.println("    [文档] 保存完成，脏标志已清除");
    }
}
