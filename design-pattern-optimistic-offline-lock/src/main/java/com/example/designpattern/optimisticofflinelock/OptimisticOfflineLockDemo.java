package com.example.designpattern.optimisticofflinelock;

/**
 * 【乐观离线锁模式】（Optimistic Offline Lock，PoEAA 架构模式）模式演示：
 * 两人同时取走同一份文档离线编辑，一人先保存成功，另一人保存时被版本检测拦下，
 * 重新加载最新版后合并重试成功；再用"修改时间戳"变体重演同一场冲突。
 * <p>
 * 职责：作为程序入口，演示乐观离线锁"读取不加锁、提交时校验、冲突则重试"的完整机制。
 * <p>
 * 角色：客户端（Client）——扮演两个并发编辑者（张三/李四）与仓库交互。
 * <p>
 * 类结构：本类先建"版本号比对"仓库演示主流程，再建"修改时间比对"仓库演示第二种变体，
 * 通过对比两种指纹的冲突检测结果，说明"校验时机相同、校验依据可变"。
 * <p>
 * 设计思路：演示遵循模式经典流程——读（两人拿同一版本副本）→ 改（各自离线改）→ 存（先存者成功版本 +1）→
 * 冲突（后存者版本不一致被拒）→ 重试（重新加载最新版合并后保存）；
 * 全程没有任何 synchronized/lock，冲突完全靠保存时的版本比对暴露。
 * <p>
 * 适用场景：理解 JPA @Version、CAS 思想、文档/表单并发编辑的入门演示。
 * <p>
 * 通俗理解：两个人先后借走同一本"第 3 版"的书——先还的人成功，书变成第 4 版；
 * 后还的人被管理员拦下："已经换新版了"，只能在新版上重做批注再还。
 * <p>
 * 运行方式：java com.example.designpattern.optimisticofflinelock.OptimisticOfflineLockDemo
 */
public class OptimisticOfflineLockDemo {

    /**
     * 程序入口：演示版本号检测冲突、冲突重试、时间戳变体对比三个环节
     * @param args 命令行参数（本演示未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 乐观离线锁（Optimistic Offline Lock）演示 ==========");

        // ===== 第一部分：版本号指纹（主方案） =====
        System.out.println("[第一部分：版本号指纹（JPA @Version 同款方案）]");

        // 1. 建仓库并保存初始文档：演示"库中保存文档及其版本号"——v1 是后续一切冲突检测的基准
        System.out.println("[1. 保存初始文档《需求说明书》]");
        DocumentRepository versionRepository = new VersionNumberDocumentRepository();
        versionRepository.update(new Document("DOC-001", "需求说明书 v1：初稿"));

        // 2. 张三、李四同时取出文档：演示"读取阶段完全不加锁"——两人各拿一份 v1 副本离线编辑，互不影响
        System.out.println("[2. 张三、李四同时取出文档（离线编辑）]");
        Document zhangDoc = versionRepository.findById("DOC-001");
        Document liDoc = versionRepository.findById("DOC-001");
        System.out.println("  两人拿到的都是 v" + zhangDoc.getVersion() + " 副本，各自离线编辑，互不影响");

        // 3. 张三先保存：演示"提交时校验"——张三的 v1 与库中 v1 一致，保存成功，版本 +1 变 v2
        System.out.println("[3. 张三修改后保存]");
        zhangDoc.modifyContent("需求说明书 v2：张三补充了第 2 章");
        Document latest = versionRepository.update(zhangDoc);
        System.out.println("  张三保存成功，库中最新版本：v" + latest.getVersion());

        // 4. 李四后保存：演示"提交时校验"的关键——李四仍基于 v1，库中已是 v2，版本不一致 → 冲突异常
        System.out.println("[4. 李四修改后保存（冲突！）]");
        liDoc.modifyContent("需求说明书 v2：李四补充了第 3 章");
        try {
            versionRepository.update(liDoc);
        } catch (OptimisticLockException e) {
            System.out.println("  李四保存被拒绝：" + e.getMessage());
        }

        // 5. 李四重新取最新版合并后重试：演示"冲突则重试"——基于 v2 重新改，保存成功变 v3
        System.out.println("[5. 李四重新加载最新版，合并修改后重试]");
        Document liRetry = versionRepository.findById("DOC-001");
        liRetry.modifyContent(liRetry.getContent() + "；李四补充了第 3 章");
        Document latest2 = versionRepository.update(liRetry);
        System.out.println("  李四重试成功，库中最终版本：v" + latest2.getVersion() + "，内容：" + latest2.getContent());

        // ===== 第二部分：时间戳变体对比 =====
        System.out.println("[第二部分：变体对比——修改时间戳指纹]");

        // 6. 用时间戳仓库重演同一场冲突：演示"校验依据可变"——不看版本号，只看修改时间是否对得上
        System.out.println("[6. 用修改时间戳仓库重演并发冲突]");
        DocumentRepository timestampRepository = new TimestampDocumentRepository();
        timestampRepository.update(new Document("DOC-002", "设计文档 v1"));
        Document userA = timestampRepository.findById("DOC-002");
        Document userB = timestampRepository.findById("DOC-002");
        userA.modifyContent("设计文档 v2：A 的修改");
        timestampRepository.update(userA);                       // A 先保存：成功，库中时间戳被刷新
        userB.modifyContent("设计文档 v2：B 的修改");
        try {
            timestampRepository.update(userB);                   // B 后保存：修改时间不一致 → 同样被检测为冲突
        } catch (OptimisticLockException e) {
            System.out.println("  B 保存被拒绝：" + e.getMessage());
        }

        // 7. 两种指纹对比总结：共同点——不加锁、提交时校验、冲突则重试，适合冲突少的场景
        System.out.println("[7. 两种检测指纹对比]");
        System.out.println("  版本号指纹：每次成功保存 +1，单调递增、绝不重号，是 JPA @Version 采用的主流方案；");
        System.out.println("  时间戳指纹：实现直观，但依赖系统时钟精度（同一毫秒两次保存可能漏检），实际项目中较少单独使用；");
        System.out.println("  两者共同点：读取不加锁、提交时校验、冲突则重试——这就是乐观离线锁，适合冲突少的场景（如文档编辑）。");

        System.out.println("==================================================");
    }
}
