package com.example.designpattern.proxy;

/**
 * 【代理模式】（Proxy，结构型）——真实主题：从磁盘加载的真实图片
 * 意图：为其他对象提供一种代理以控制对这个对象的访问，延迟真实对象的创建与加载。
 * 角色：真实主题（RealSubject）——真正干重活的对象，构造即触发磁盘 IO（读写磁盘文件，比内存操作慢得多，属于耗时操作）
 * 类结构：实现抽象主题 Image，被代理 ProxyImage 聚合（整体持有部分的引用）并按需创建；
 *         客户端从不直接接触本类，一切访问都经过代理。
 * 设计思路：构造即模拟磁盘 IO（重活），由代理决定何时创建它——
 *         业务职责（加载、显示）与控制职责（何时加载）分离。
 * 适用场景：创建或加载成本高、不应在对象创建阶段立即执行的真实对象。
 * 优点：耗时的加载被推迟到真正需要显示时才发生；缺点：客户端多一次经由代理的间接调用。
 * Spring 对照：Spring AOP 中被代理的目标 bean 即此处的 RealImage，
 *             @Transactional 方法真正执行 SQL 的部分由目标对象完成。
 * 通俗理解：明星本人——加载和显示图片的活只有他会干，但他出场费高（构造即耗时加载），
 *          所以平时由经纪人（代理）挡在前面，真到要登台那一刻才被请出场。
 */
public class RealImage implements Image {

    /** 图片文件名 */
    private String fileName;

    /**
     * 构造即模拟从磁盘加载大图：耗时操作
     * @param fileName 图片文件名
     */
    public RealImage(String fileName) {
        this.fileName = fileName;
        System.out.println("  [RealImage] 从磁盘加载图片 " + fileName + "（模拟耗时操作，读取并解码 20MB 大图…）");
    }

    /**
     * 显示图片：真正的业务操作，只做显示这一件事
     */
    @Override
    public void display() {
        System.out.println("  [RealImage] 显示图片 " + fileName);
    }
}
