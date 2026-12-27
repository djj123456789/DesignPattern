package com.example.designpattern.adapter;

/**
 * 【适配器模式】（Adapter，结构型）——类适配器（MP4）：与 VlcClassAdapter 对称，用继承把 MP4 旧播放器适配成目标接口
 * 意图：将一个类的接口转换成客户期望的另一个接口，使原本因接口不兼容而无法合作的类可以一起工作。
 * 角色：类适配器（Class Adapter）——extends 适配者 Mp4Player 获得其能力，implements 目标 MediaPlayer 提供新接口
 * 类结构：本类通过 extends Mp4Player 继承 playMp4 播放能力，再 implements MediaPlayer 目标接口，
 *         在 play() 中把统一调用直接转发给继承来的 playMp4()；本模块中由 AdapterDemo 的 main
 *         创建本类并以 MediaPlayer 类型调用，与 VlcClassAdapter 一起对照对象适配器 MediaAdapter。
 * 设计思路：与 VlcClassAdapter 完全对称，两个类适配器并排放在一起恰好暴露类适配器的短板——
 *         Java 单继承导致"一种旧类就得写一个适配器类"：适配 VLC 写一个、适配 MP4 再写一个，
 *         每增加一种格式就多一个类；而对象适配器 MediaAdapter 一个类就能按格式切换任意旧播放器。
 *         这正是 GoF 提醒"优先使用组合而非继承"的原因：继承适配代码短但扩展死板，组合适配更灵活。
 * 适用场景：与 VlcClassAdapter 相同——适配者单一且确定、追求最少代码量的场景。
 * 通俗理解：另一个"长在插头里的转换插头"——这次是 MP4 插头的亲生儿子，
 *         天生只会继承老爸的 playMp4；想再支持一种新格式，只能再去"生一个孩子"（再写一个类），
 *         而对象适配器就像"万能转换插座"，插上哪种旧插头就转哪种，不用生一窝孩子。
 */
public class Mp4ClassAdapter extends Mp4Player implements MediaPlayer {

    /**
     * 目标接口方法：把统一调用转发给继承自父类的 playMp4
     * 为什么直接调 playMp4 就行：本类继承 Mp4Player，父类的 playMp4 方法天然可用，
     * 适配逻辑只剩一行转发，体现了类适配器"代码最短"的特点。
     *
     * @param audioType 媒体格式（本类只处理 mp4，调用方按约定传入 mp4）
     * @param fileName  文件名
     */
    @Override
    public void play(String audioType, String fileName) {
        playMp4(fileName);    // 继承复用：父类 Mp4Player 的 playMp4 就是旧系统真正的播放能力，这里直接调用即完成适配，无需组合字段
    }
}
