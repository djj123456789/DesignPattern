package com.example.designpattern.adapter;

/**
 * 【适配器模式】（Adapter，结构型）——目标接口：媒体播放器
 * 意图：将一个类的接口转换成客户期望的另一个接口，使原本因接口不兼容而无法合作的类可以一起工作。
 * 角色：目标（Target）
 * 类结构：本接口（约定类必须提供哪些方法的合同）是客户端 AudioPlayer（发起调用的那一方）面向的稳定抽象；
 *         适配器 MediaAdapter 实现本接口，并在内部聚合（整体持有部分的引用）
 *         被适配者 AdvancedMediaPlayer（由旧类 VlcPlayer / Mp4Player 实现），
 *         旧类通过适配器间接接入本接口，客户端全程只面对本接口编程。
 * 设计思路：把"接口不兼容"这一变化点隔离在适配器里，复用旧类时旧类一行代码都不用改，
 *         符合开闭原则（对扩展开放、对修改关闭）。
 * 适用场景：需要复用已有类但其接口与系统要求的接口不一致时；或想把多个第三方库统一成同一调用入口时。
 * 通俗理解：本接口相当于"国外插座"——整个系统只认这一种标准插孔；
 *         国内插头（VlcPlayer / Mp4Player）插不进去，必须经转换插头（MediaAdapter）中转才能通电。
 */
public interface MediaPlayer {

    /**
     * 播放媒体文件（目标接口的统一入口：客户端只认这一个方法）
     * @param audioType 媒体格式（如 mp3、vlc、mp4）
     * @param fileName  文件名
     */
    void play(String audioType, String fileName);
}
