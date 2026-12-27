package com.example.designpattern.proxy;

/**
 * 【代理模式】（Proxy，结构型）——代理变体：计数代理
 * 意图：为其他对象提供一种代理以控制对这个对象的访问，在转发之外额外统计被代理对象的调用次数。
 * 角色：代理（Proxy）——与真实主题实现同一接口，并在"转发调用"前后织入计数增强
 * 类结构：与 ProxyImage 平行，是其"计数变体"：同样实现抽象主题 Image 并聚合
 *         （整体持有部分的引用）真实主题 RealImage，另加 displayCount / loadCount
 *         两个计数器；本模块中由 ProxyDemo 的 main 连续调用 3 次 display()，
 *         用统计数字演示"代理增强不侵入目标"。
 * 设计思路：本类回答代理模式"增强逻辑放哪里"的问题——调用次数统计、日志这类
 *         横切关注点（与业务无关、但多处都要做的公共能力）全部写在代理里，
 *         真实主题 RealImage 对计数一无所知、一行代码都不用改：
 *         目标类保持纯粹，增强职责由代理独立承担，两者可各自演化。
 *         与 ProxyImage 一样保留"首次 display 才创建真实对象"的延迟加载（懒加载，
 *         第一次真正要用时才创建开销大的对象），因此 displayCount 与 loadCount
 *         的差值恰好量化了"缓存命中避免了重复加载"的收益。
 * 适用场景：需要对目标对象做调用频次统计、性能埋点、审计日志等非侵入式增强时。
 * 通俗理解：给经纪人配了一个"计次器"——明星本人依旧只负责登台（RealImage 零改动），
 *         经纪人每次接到邀约就按一下计数器（displayCount++），
 *         再决定是请明星出场（首次才真正加载）还是直接安排（命中缓存）；
 *         最后看计数器就知道：邀约 3 次，明星只出场了 1 次。
 */
public class CountingProxyImage implements Image {

    /** 图片文件名：构造代理时不加载图片 */
    private String fileName;

    /** 真实图片引用：第一次 display 时才创建（延迟加载，与 ProxyImage 相同的虚拟代理职责） */
    private RealImage realImage;

    /** 显示请求次数：display() 被调用的总次数，即"客户端请求了几次" */
    private int displayCount;

    /** 真实加载次数：RealImage 实际被创建（触发磁盘 IO）的次数 */
    private int loadCount;

    /**
     * 构造代理：只记录文件名，不加载图片
     *
     * @param fileName 图片文件名
     */
    public CountingProxyImage(String fileName) {
        this.fileName = fileName;
    }

    /**
     * 显示图片：先计数、再转发——首次调用延迟创建真实对象，之后直接复用缓存
     * 为什么不侵入目标：计数与日志全部在代理方法内完成，真实主题 RealImage 的
     * 构造与 display 一行未改，增强能力与业务能力彻底分离。
     */
    @Override
    public void display() {
        displayCount++;                              // 计数增强：每次调用先记录一次，这就是"代理在目标之外完成的横切职责"
        if (realImage == null) {
            loadCount++;                             // 只有首次调用才真正创建目标对象：缓存命中时该计数不再增加
            System.out.println("  [CountingProxy] 第 " + displayCount + " 次显示请求：首次加载 " + fileName + "…");
            realImage = new RealImage(fileName);
            // 转发：代理自己不干活，把显示请求原样转交给真实对象完成
            realImage.display();
        } else {
            System.out.println("  [CountingProxy] 第 " + displayCount + " 次显示请求：命中缓存，直接委托");
            realImage.display();
        }
    }

    /**
     * 获取显示请求次数（演示用：客户端总共调用了多少次 display）
     *
     * @return display() 被调用的总次数
     */
    public int getDisplayCount() {
        return displayCount;
    }

    /**
     * 获取真实加载次数（演示用：真实对象实际被创建了几次）
     *
     * @return RealImage 实际创建（触发磁盘加载）的次数
     */
    public int getLoadCount() {
        return loadCount;
    }
}
