package com.example.designpattern.pessimisticofflinelock;

/**
 * 【悲观离线锁模式】（Pessimistic Offline Lock，PoEAA 架构模式）模式演示：
 * A 检出文档进入离线编辑 → B 检出同一文档被锁冲突拒绝 → A 提交保存并释放锁 → B 检出成功；
 * 全程对照"图书馆借书"的 lock-modify-unlock 流程。
 * <p>
 * 职责：作为程序入口，演示悲观离线锁"检出即独占、冲突挡在源头、提交才释放"的核心机制。
 * <p>
 * 角色：客户端（Client）——扮演两个编辑者（张三/李四）与仓库交互。
 * <p>
 * 类结构：本类创建 LockManager + DocumentRepository，按"检出-冲突-提交-再检出"顺序演示，
 * 并随时打印锁表状态（谁锁着哪条记录）。
 * <p>
 * 设计思路：演示完整走完 lock-modify-unlock 闭环——离线编辑期间锁一直挂在锁表上，
 * 第二个人在同一时间点检出必然冲突；与乐观离线锁"读时不锁、提交时校验"形成对比。
 * <p>
 * 适用场景：理解 SVN lock-modify-unlock、数据库 SELECT ... FOR UPDATE 的入门演示。
 * <p>
 * 通俗理解：图书馆借书全过程——张三借走《需求说明书》（检出锁定），李四来借同一本被拒（锁冲突），
 * 张三改完还书（提交释放），李四这才借到手。
 * <p>
 * 运行方式：java com.example.designpattern.pessimisticofflinelock.PessimisticOfflineLockDemo
 */
public class PessimisticOfflineLockDemo {

    /**
     * 程序入口：演示检出加锁、离线编辑、锁冲突、提交释放、再检出、与乐观锁对比六个环节
     * @param args 命令行参数（本演示未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 悲观离线锁（Pessimistic Offline Lock）演示 ==========");

        // 1. 准备：建锁管理器与仓库，文档入库
        //    演示特征：锁与数据分离——锁在 LockManager 的锁表里，数据在仓库的存储表里，各自独立维护
        System.out.println("[1. 准备：文档《需求说明书》入库]");
        LockManager lockManager = new LockManager();
        DocumentRepository repository = new DocumentRepository(lockManager);
        repository.createDocument(new Document(1, "需求说明书 v1：初稿"));
        System.out.println("  已入库：" + repository.getStoredContent(1));
        System.out.println("  当前锁表：" + (lockManager.getLockCount() == 0 ? "空（无任何记录被锁定）" : "共 " + lockManager.getLockCount() + " 条"));

        // 2. 张三检出：加锁 + 加载
        //    演示特征：检出 = 先加锁再取数据，锁到手即获得"独占编辑权"——
        //    这就是悲观锁：读之前就把记录锁死，冲突被挡在源头
        System.out.println("\n[2. 张三检出文档（加锁 + 加载）]");
        Document zhangDoc = repository.checkout(1, "张三");
        System.out.println("  张三检出的副本：" + zhangDoc);
        System.out.println("  锁表状态：记录 1 的持有者 = " + lockManager.getHolder(1) + "，锁定中 = " + lockManager.isLocked(1));

        // 3. 张三离线编辑（锁仍挂在他名下）
        //    演示特征：离线编辑期间锁一直有效——库中数据对其他人"冻结"，
        //    这正是"离线锁"与普通同步锁的区别：锁的生命周期跨整个编辑过程（长事务）
        System.out.println("\n[3. 张三离线编辑中（锁仍被张三持有）]");
        zhangDoc.modifyContent("需求说明书 v2：张三补充了第 2 章");
        System.out.println("  张三编辑副本为：" + zhangDoc);
        System.out.println("  此时库中原件仍是：" + repository.getStoredContent(1)
                + "（编辑副本不影响库中数据，等提交才覆盖）");

        // 4. 李四检出同一文档：锁冲突被拒
        //    演示特征：悲观锁的"独占"——记录被他人锁定时，后来者直接收到锁冲突异常，
        //    连数据都取不到（对比乐观锁：后来者能取到数据，只是提交时才被拦）
        System.out.println("\n[4. 李四检出同一文档（锁冲突！）]");
        try {
            repository.checkout(1, "李四");
        } catch (LockConflictException e) {
            System.out.println("  李四被拒绝：" + e.getMessage());
        }

        // 5. 张三提交：保存 + 释放锁
        //    演示特征：提交 = 先保存后释放——数据落库后锁才放开，
        //    中间不存在"无锁窗口"被别人趁虚而入；且只有持有者本人能提交
        System.out.println("\n[5. 张三提交（保存 + 释放锁）]");
        repository.commit(zhangDoc, "张三");
        System.out.println("  库中内容已更新：" + repository.getStoredContent(1));
        System.out.println("  锁表状态：记录 1 锁定中 = " + lockManager.isLocked(1) + "（锁已释放，记录重新开放）");

        // 6. 李四再检出：成功
        //    演示特征：锁释放后记录重新开放，后来者可以正常检出——
        //    完整走完 lock（锁）-modify（改）-unlock（解锁）闭环
        System.out.println("\n[6. 李四再次检出（成功）]");
        Document liDoc = repository.checkout(1, "李四");
        System.out.println("  李四检出的副本：" + liDoc);
        liDoc.modifyContent(liDoc.getContent() + "；李四补充了第 3 章");
        repository.commit(liDoc, "李四");
        System.out.println("  李四提交完成，库中最终内容：" + repository.getStoredContent(1));

        // 7. 与乐观离线锁对比总结
        //    演示特征：悲观 = 读前锁死、冲突挡在源头（适合冲突代价高的场景）；
        //    乐观 = 读时不锁、提交时校验（适合冲突少的场景）——两种离线锁策略各有所长
        System.out.println("\n[7. 与乐观离线锁对比]");
        System.out.println("  悲观离线锁：检出即加锁，独占记录、冲突提前拦截——适合冲突代价高的场景（合同、图纸）；");
        System.out.println("  乐观离线锁：读时不锁，提交时比对版本/时间戳，冲突则重试——适合冲突少的场景（文档协作）；");
        System.out.println("  对照现实框架：SVN 的 lock-modify-unlock 模式、数据库 SELECT ... FOR UPDATE（查询即锁行）。");

        System.out.println("==================================================");
    }
}
