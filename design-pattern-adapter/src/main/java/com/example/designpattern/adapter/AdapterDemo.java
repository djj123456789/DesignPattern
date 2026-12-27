package com.example.designpattern.adapter;

/**
 * 【适配器模式】（Adapter，结构型）——演示入口：用一段完整的播放流程展示适配器如何让新旧接口协作
 * 角色：演示入口（Demo）
 * 类结构：本类创建客户端 AudioPlayer，由它依赖（自己不直接实现，而是借助别的对象完成）
 *         适配器 MediaAdapter，适配器再包装（把不兼容对象裹一层，翻译成目标接口的调用方式）
 *         VlcPlayer / Mp4Player 这两个旧播放器；类适配器 VlcClassAdapter / Mp4ClassAdapter
 *         则用继承直接适配旧播放器，与对象适配器形成对照；本类只负责按顺序发起播放调用。
 * 设计思路：用一个可运行的 main 方法把模式的调用链完整走一遍——
 *         mp3 走客户端原生能力、vlc/mp4 走适配器翻译、avi 走"不支持"兜底分支，
 *         让初学者直接看到适配器模式"用与不用"的差别。
 * 适用场景：想快速看懂一个设计模式时——运行演示类，对照输出逐行理解模式如何工作。
 * 通俗理解：本类就是"整段出国旅行演示"——从收拾行李（创建 AudioPlayer）开始，
 *         依次展示：用国内插座（mp3）、掏出转换插头接国外插座（vlc/mp4）、
 *         以及转换插头也没有对应接头的尴尬（avi）。
 * 演示场景：播放器扩展新格式，新旧接口兼容。
 * 运行方式：java com.example.designpattern.adapter.AdapterDemo
 */
public class AdapterDemo {

    /**
     * 程序入口：依次演示原生播放、适配器转发、不支持格式、类适配器对照四种分支
     * @param args 命令行参数（未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 适配器模式（Adapter）演示 ==========");

        AudioPlayer player = new AudioPlayer();

        // 1. MP3：播放器原生支持，直接播放
        // 本步演示：客户端自身能力——mp3 不经过适配器，直接由 AudioPlayer 处理
        System.out.println("--- 播放 MP3（原生支持） ---");
        player.play("mp3", "夜曲.mp3");

        // 2. VLC：原生不支持，经适配器转发给 VlcPlayer
        // 本步演示：适配器包装 VlcPlayer 并翻译调用，客户端仍只喊同一个 play 方法
        System.out.println("--- 播放 VLC（经适配器转发） ---");
        player.play("vlc", "星球大战.vlc");

        // 3. MP4：同样经适配器转发给 Mp4Player
        // 本步演示：同一个 MediaAdapter 按格式自动切换被包装的旧播放器，客户端代码零改动
        System.out.println("--- 播放 MP4（经适配器转发） ---");
        player.play("mp4", "流浪地球.mp4");

        // 4. AVI：适配器也没有对应实现，提示不支持
        // 本步演示：模式的能力边界——超出已知格式时由客户端给出兜底提示，不抛异常中断
        System.out.println("--- 播放 AVI（不支持） ---");
        player.play("avi", "纪录片.avi");

        // 5. 类适配器（继承）对照：同一个目标接口，换用"继承适配者"的方式实现适配
        // 本步演示：类适配器用 extends 继承旧类直接获得播放能力、implements 目标接口对外提供统一 play，
        // 与前面"组合包装旧对象"的对象适配器（MediaAdapter）形成两种适配实现方式的对照
        System.out.println("--- 类适配器对照：继承 VlcPlayer 实现 MediaPlayer ---");
        MediaPlayer vlcClassAdapter = new VlcClassAdapter();
        vlcClassAdapter.play("vlc", "教父.vlc");

        // 6. 类适配器对照：MP4 同样单独继承，一个类适配器只绑定一个旧类
        // 本步演示：类适配器"继承绑死一个适配者"的特性——Java 单继承下无法像对象适配器那样
        // 一个类按格式动态切换旧播放器，只能为每种格式各写一个适配器类
        System.out.println("--- 类适配器对照：继承 Mp4Player 实现 MediaPlayer ---");
        MediaPlayer mp4ClassAdapter = new Mp4ClassAdapter();
        mp4ClassAdapter.play("mp4", "千与千寻.mp4");

        System.out.println("==================================================");
    }
}
