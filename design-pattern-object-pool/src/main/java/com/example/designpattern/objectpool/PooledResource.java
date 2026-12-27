package com.example.designpattern.objectpool;

/**
 * 【对象池模式】（Object Pool，创建型）——被池化对象：模拟一条昂贵的数据库连接
 * <p>
 * 意图：预先创建并保管一组可复用的对象，借出时取用、用完归还，避免昂贵对象的反复创建销毁。
 * 角色：被池化对象（Pooled Object），对象池模式三大角色之一——池中保存和复用的资源本身。
 * 类结构：每个实例持有唯一编号 id（模拟建立真实连接时分配的连接号）与关闭标记 closed；
 *         构造时打印"创建连接"以肉眼观察创建次数；提供 query() 模拟执行 SQL，
 *         close() 模拟释放物理连接。真实连接池中被池化对象通常还有 reset()（重置状态）
 *         方法——归还前清空状态，保证下一个借用者拿到"干净"对象，本演示对象无状态故省略。
 * 设计思路：把"创建一次、反复使用"的资源包装成对象，让池能统一借出、归还、统计；
 *         演示中每次创建/关闭都打印日志，方便肉眼观察池是"复用了旧连接"还是"新建了连接"。
 * 适用场景：数据库连接（JDBC Connection）、网络套接字、大对象缓存等昂贵资源的载体。
 * <p>
 * 【通俗理解】本类就是游泳池的"泳圈"：每个泳圈出厂时都有编号（连接号），
 * 游客（调用方）借走用完再还回来，下一位游客继续用同一个泳圈，而不是每个人
 * 都买一个新泳圈——泳圈（连接）的"出厂"（建立连接）既慢又贵，能省则省。
 */
public class PooledResource {

    /** 资源编号：模拟数据库连接建立时分配的唯一连接号 */
    private final int id;

    /** 是否已真正关闭（释放）：关闭后不可再使用 */
    private boolean closed = false;

    /**
     * 构造一个被池化的资源（模拟建立一条真实的数据库连接）
     * @param id 资源编号（模拟连接号）
     */
    public PooledResource(int id) {
        this.id = id;
        // 打印"创建"日志：模拟建立连接的昂贵动作，便于肉眼统计"真正新建了几次"
        System.out.println("      [池] 新建资源 Connection-" + id + "（模拟建立数据库连接，很昂贵）");
    }

    /**
     * 模拟在连接上执行一条 SQL 查询
     * @param sql 要执行的 SQL 语句（演示中仅打印，不真正执行）
     */
    public void query(String sql) {
        // 真实场景这里会向数据库发送 SQL；演示中仅打印，说明是哪个连接在干活
        System.out.println("      [池] Connection-" + id + " 执行：" + sql);
    }

    /**
     * 模拟释放物理连接：池销毁时或资源失效时调用，调用后对象不可再用
     */
    public void close() {
        if (!closed) {
            closed = true;
            System.out.println("      [池] Connection-" + id + " 已真正关闭（释放物理连接）");
        }
    }

    /**
     * 获取资源编号
     * @return 资源编号（连接号）
     */
    public int getId() {
        return id;
    }
}
