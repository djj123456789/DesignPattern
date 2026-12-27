package com.example.designpattern.dirtyflag;

/**
 * 【脏标记模式】(Dirty Flag，并发模式)——演示客户端
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 Document（脏标记文档——用脏标志把"每次都保存"优化成"改了才保存"）、NaiveDocument（朴素文档——无脏标志的反例）、AutoSaver（自动保存线程——每轮例行检查脏标志）、Editor（编辑者——点亮脏标志）等模式角色组装起来跑一遍
 * 类结构：DirtyFlagDemo 扮演编排者：第一幕用单线程对照"朴素文档（无脏标志）"与
 *         "脏标记文档"的保存行为差异；第二幕启动 AutoSaver 自动保存线程，
 *         与主线程的编辑动作并发交错，观察"改了才保存、没改就跳过"。
 * 设计思路：第一幕先讲清"脏标记省的是什么"——同样保存两次，朴素文档写盘两次、
 *         脏标记文档一次都不写；第二幕再还原真实自动保存场景——8 轮例行检查里，
 *         只有修改后的那 2 轮真正写盘，其余 6 轮全部跳过。
 * 适用场景：教学演示，直观对比"无脏标记"与"有脏标记"的保存开销。
 * 运行方式：java com.example.designpattern.dirtyflag.DirtyFlagDemo
 * 通俗理解：先看两台编辑器——旧版没有小圆点、每次都重写磁盘；新版有小圆点、
 *         没改就跳过。再打开新版编辑器的自动保存，观察它 8 次例行检查里
 *         只有 2 次真的写盘，其余 6 次一看小圆点没亮扭头就走。
 */
public class DirtyFlagDemo {

    /**
     * 程序入口：第一幕单线程对照朴素版与脏标记版，第二幕自动保存线程并发演示
     *
     * @param args 命令行参数（本演示不使用）
     * @throws InterruptedException 主线程 sleep/join 被中断
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 脏标记模式（Dirty Flag）演示 ==========");
        System.out.println("核心：一个布尔脏标志，把【每次都保存】优化成【改了才保存】\n");

        // ---- 第一幕：单线程对照"无脏标志 vs 有脏标志" ----
        System.out.println("【第一幕】单线程对照：朴素文档(无脏标志) vs 脏标记文档");
        // 1. 朴素文档：内容从没改过，连续保存两次
        //    演示特征：没有脏标志 → 每次都无条件写盘，两次保存两次写盘，全是浪费
        System.out.println("1. 朴素文档（无脏标志）连续保存两次：");
        NaiveDocument naive = new NaiveDocument("第 1 版内容");
        naive.save(); // 内容没改也写盘
        naive.save(); // 还是没改，照样写盘
        // 2. 脏标记文档：同样没改过，连续保存两次
        //    演示特征：脏标志为 false → 两次都跳过，一次写盘都不发生
        System.out.println("\n2. 脏标记文档（同样没改过）连续保存两次：");
        Document doc = new Document("第 1 版内容");
        doc.save(); // 脏标志 false → 跳过
        doc.save(); // 依然 false → 再跳过
        // 3. 脏标记文档编辑后再保存
        //    演示特征：setContent 点亮脏标志 → 下一次 save 真正执行并在完成后熄灭标志
        System.out.println("\n3. 脏标记文档编辑后再保存：");
        doc.setContent("第 2 版内容（新增脏标记章节）");
        doc.save(); // 脏标志 true → 真正保存并清除标志
        doc.save(); // 刚保存完、没再改 → 跳过

        // ---- 第二幕：自动保存线程与编辑线程并发 ----
        System.out.println("\n【第二幕】自动保存并发演示：每 500ms 例行检查一次，共 8 轮");
        Document autoDoc = new Document("自动保存场景：初始内容");
        AutoSaver saver = new AutoSaver(autoDoc, 8, 500L);
        // 演示特征：保存线程与编辑线程并发跑，二者只通过文档的脏标志通信
        Thread saverThread = new Thread(saver, "AutoSaver");
        saverThread.start();
        // 主线程扮演编辑者：错峰编辑两次，让"跳过"与"保存"交替出现
        // （保存发生在哪一轮由脏标志决定，编辑时机偏移时对应的轮次应会顺延）
        Editor editor = new Editor("小编");
        Thread.sleep(1050); // 先让自动保存器跑完第 1、2 轮检查（都无修改，应全部跳过）
        editor.edit(autoDoc, "自动保存场景：第 1 次修改（约 1.1 秒处）");
        Thread.sleep(1250); // 下一轮检查应真正保存；再之后几轮无修改、应跳过
        editor.edit(autoDoc, "自动保存场景：第 2 次修改（约 2.6 秒处）");
        saverThread.join(); // 等 8 轮巡逻全部跑完

        System.out.println("\n==================================================");
        System.out.println("演示结束：8 轮例行检查只有 2 轮真正写盘，其余 6 轮被脏标志挡下——");
        System.out.println("对照：Hibernate 脏检查(dirty checking) 只在字段真变时生成 UPDATE；");
        System.out.println("      游戏渲染引擎用脏矩形(dirty rectangle) 只重绘变化区域。");
    }
}
