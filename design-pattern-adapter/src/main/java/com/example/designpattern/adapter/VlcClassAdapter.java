package com.example.designpattern.adapter;

/**
 * 【适配器模式】（Adapter，结构型）——类适配器（VLC）：用继承复用旧播放器，把其接口直接适配成目标接口
 * 意图：将一个类的接口转换成客户期望的另一个接口，使原本因接口不兼容而无法合作的类可以一起工作。
 * 角色：类适配器（Class Adapter）——同时扮演适配器与"旧类子类"双重身份：extends 适配者 VlcPlayer 获得其能力，implements 目标 MediaPlayer 提供新接口
 * 类结构：本类通过 extends VlcPlayer 继承 playVlc 播放能力，再 implements MediaPlayer 目标接口，
 *         在 play() 中把统一调用直接转发给继承来的 playVlc()；本模块中由 AdapterDemo 的 main
 *         创建本类并以 MediaPlayer 类型调用，与 MediaAdapter（对象适配器：组合包装旧播放器）形成对照。
 * 设计思路：类适配器用继承（extends：子类直接复用父类的方法）实现适配——旧类的公有方法天然成为
 *         适配器的一部分，省去"自己写转发"的组合字段，代码更短；但代价也很明显：Java 单继承，
 *         一个类适配器只能绑定一个具体适配者类（本类只能适配 VlcPlayer，适配 MP4 得另写一个类），
 *         而且继承是静态关系，运行期无法换成别的适配者。与之相对，对象适配器（MediaAdapter）
 *         用组合（把旧对象作为字段引用进来）可以包装任意实现 AdvancedMediaPlayer 的对象，
 *         更灵活、也更符合"组合优于继承"的原则。两者对照：继承 = 一对一绑死、代码更短；
 *         组合 = 一对多灵活、可运行时切换。
 * 适用场景：适配者只有一个且确定不会扩展、希望用最少的代码完成适配时；或适配者本身就是
 *         设计为可被继承复用的类（如适配者提供了大量可直接继承的行为）时。
 * 通俗理解：类适配器就像"把国内插头直接长在转换插头上"——转换插头（本类）生来就是
 *         VLC 插头（继承 VlcPlayer）的"亲生儿子"，天生会用老爸的 playVlc 能力，
 *         又在外壳上做了国外标准插孔（实现 MediaPlayer）；好处是省了中间转接件（少写转发代码），
 *         坏处是这个转换插头这辈子只能伺候 VLC 一种插头（继承绑死一个类）。
 */
public class VlcClassAdapter extends VlcPlayer implements MediaPlayer {

    /**
     * 目标接口方法：把统一调用转发给继承自父类的 playVlc
     * 为什么直接调 playVlc 就行：本类继承 VlcPlayer，父类的 playVlc 方法天然可用，
     * 无需再声明字段包装旧对象——这正是类适配器比对象适配器少写代码的地方。
     *
     * @param audioType 媒体格式（本类只处理 vlc，调用方按约定传入 vlc）
     * @param fileName  文件名
     */
    @Override
    public void play(String audioType, String fileName) {
        playVlc(fileName);    // 继承复用：父类 VlcPlayer 的 playVlc 就是旧系统真正的播放能力，这里直接调用即完成适配，无需组合字段
    }
}
