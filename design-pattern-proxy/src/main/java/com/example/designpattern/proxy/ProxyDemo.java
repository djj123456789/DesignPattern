package com.example.designpattern.proxy;

/**
 * 【代理模式】（Proxy，结构型）——演示入口：验证图片查看器的延迟加载（虚拟代理）行为
 * 角色：客户端（Client）——调用方，只与抽象主题 Image 打交道，看不到也不依赖真实主题
 * 类结构：位于同包 com.example.designpattern.proxy，创建并持有代理 ProxyImage，
 *         通过抽象主题接口 Image（约定类必须提供哪些方法的合同）调用 display()，
 *         全程不接触真实主题 RealImage；演示末尾再用计数代理 CountingProxyImage
 *         统计调用次数，展示"代理增强不侵入目标"。
 * 设计思路：用一小段可运行的 main 把模式"演"出来——两次调用 display() 对比
 *         "首次加载、二次命中缓存"，再创建第二个代理验证各代理相互独立，
 *         直观呈现"代理拦截调用、真实对象按需创建"这一核心特性。
 * 适用场景：教学演示与验证入口——想快速确认代理模式（尤其是延迟加载/懒加载，
 *         第一次真正要用时才加载，而不是一开始就加载）的行为时，运行本类 main。
 * 演示场景：相册里几十张照片，打开时只显示缩略图，真正点击某张时才加载原图——
 *          构造 ProxyImage 不加载，第一次 display 才触发加载，之后直接显示；
 *          代理还在加载前后织入日志，不侵入 RealImage 任何代码。
 * 通俗理解：演出方——想请明星演出，不直接联系明星本人，而是先找经纪人；
 *          经纪人谈妥、真要登台那一刻明星才出场，演出方全程只按合同（Image 接口）办事。
 * 运行方式：java com.example.designpattern.proxy.ProxyDemo
 */
public class ProxyDemo {

    /**
     * 程序入口：演示代理构造零开销、首次显示延迟加载、二次命中缓存与多代理相互独立，
     * 再用计数代理演示"增强不侵入目标"的调用次数统计
     * @param args 命令行参数（未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 代理模式（Proxy）演示 ==========");

        // 1. 创建代理：注意此时不会加载图片（RealImage 尚未创建）
        System.out.println("--- 创建 cat.jpg 的代理（不加载原图） ---");
        ProxyImage catImage = new ProxyImage("cat.jpg");
        System.out.println("（代理创建完成，图片尚未加载，省去了一次不必要的磁盘 IO）\n");

        // 2. 第一次显示：触发真正的加载，再由真实对象显示
        System.out.println("--- 第一次 display()：触发延迟加载 ---");
        catImage.display();

        // 3. 第二次显示：命中缓存，不再重复加载
        System.out.println("\n--- 第二次 display()：直接显示，不再加载 ---");
        catImage.display();

        // 4. 每个代理独立管理自己的真实对象，互不影响
        System.out.println("\n--- 再创建 dog.jpg 的代理，验证各代理相互独立 ---");
        ProxyImage dogImage = new ProxyImage("dog.jpg");
        dogImage.display();
        System.out.println("\n再次显示 cat.jpg 与 dog.jpg（各自命中缓存）：");
        catImage.display();
        dogImage.display();

        // 5. 计数代理变体：CountingProxyImage 在转发之外额外统计调用次数
        // 本步演示：代理增强不侵入目标——计数、日志等增强全部写在代理里，
        // 真实主题 RealImage 一行代码未改，却获得了"调用次数统计"的新能力
        System.out.println("\n--- 计数代理：统计显示请求次数（增强不侵入目标） ---");
        CountingProxyImage countingImage = new CountingProxyImage("bird.jpg");
        countingImage.display();
        countingImage.display();
        countingImage.display();

        // 6. 查看统计结果：3 次显示请求，真实加载只发生 1 次
        // 本步演示：计数代理同时量化"缓存复用"与"调用计数"——缓存命中的调用不重复加载，
        // 统计数字证明增强职责完全由代理承担，目标类零改动
        System.out.println("统计：display() 共被调用 " + countingImage.getDisplayCount() + " 次，"
                + "真实加载发生 " + countingImage.getLoadCount() + " 次");
        System.out.println("（RealImage 对计数一无所知：目标类零改动，增强完全由代理承担）");

        System.out.println("==================================================");
    }
}
