package com.example.designpattern.proxy;

/**
 * 【代理模式】（Proxy，结构型）——代理：延迟加载的图片代理（虚拟代理）
 * 意图：为其他对象提供一种代理以控制对这个对象的访问，延迟真实对象的创建与加载。
 * 角色：代理（Proxy）——与真实主题实现同一接口，客户端察觉不到差别
 * 类结构：实现抽象主题 Image 并聚合（整体持有部分的引用）真实主题 RealImage，被客户端 ProxyDemo 持有；
 *         真实对象在第一次 display 时才创建（虚拟代理：延迟加载/懒加载，第一次真正要用时才创建开销大的对象，而不是一开始就创建）。
 * 设计思路：代理对外表现与真实对象完全一致，对内控制访问时机并在
 *         真实操作前后织入日志等横切逻辑（与业务无关、但想统一附加的公共能力），
 *         真实对象一行代码都不改。
 * 适用场景：大图/大文件延迟加载、访问控制、日志埋点等不侵入业务代码的增强需求。
 * 优点：构造开销小，真实对象按需创建，且可在前后织入日志等横切逻辑；
 * 缺点：如果代理承担的职责过多（日志、缓存、权限），代理类会逐渐膨胀。
 * Spring 对照：Spring AOP 用 JDK 动态代理（接口）/ CGLIB（类）为 bean 织入增强，
 *             @Transactional 方法的事务开启/提交，就是在目标方法（此处 RealImage.display）
 *             之外织入的横切逻辑（此处是加载前后日志）。
 * 通俗理解：经纪人——演出邀约先找他，他不急着惊动明星（构造代理零开销），
 *          真到登台那一刻才请明星出场（首次 display 才创建 RealImage），
 *          之后再有人邀约直接安排，明星不用重复出场（命中缓存，不再重复加载）。
 */
public class ProxyImage implements Image {

    /** 图片文件名：构造代理时不加载图片 */
    private String fileName;

    /** 真实图片引用：第一次 display 时才创建（延迟加载：懒加载，第一次真正要用时才创建，而不是一开始就加载） */
    private RealImage realImage;

    /**
     * 构造代理：只记录文件名，不加载图片
     * @param fileName 图片文件名
     */
    public ProxyImage(String fileName) {
        this.fileName = fileName;
    }

    /**
     * 显示图片：首次调用延迟创建真实对象并加载，之后直接复用缓存
     */
    @Override
    public void display() {
        if (realImage == null) {
            // 代理在真正加载前后增加日志：这正是 AOP 织入增强的雏形
            System.out.println("  [Proxy] 第一次显示，开始加载…");
            // 延迟加载：第一次真正需要显示时才创建真实对象，此前零磁盘 IO 开销
            realImage = new RealImage(fileName);
            System.out.println("  [Proxy] 加载完成，委托真实对象显示");
            // 转发：代理自己不干活，把显示请求原样转交给真实对象完成
            realImage.display();
        } else {
            // 已加载过：直接委托，避免重复磁盘 IO
            System.out.println("  [Proxy] 图片已缓存，直接显示");
            realImage.display();
        }
    }
}
