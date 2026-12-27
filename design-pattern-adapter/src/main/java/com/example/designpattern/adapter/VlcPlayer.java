package com.example.designpattern.adapter;

/**
 * 【适配器模式】（Adapter，结构型）——具体适配者：VLC 播放器（旧类，接口与客户端不兼容）
 * 意图：将一个类的接口转换成客户期望的另一个接口，使原本因接口不兼容而无法合作的类可以一起工作。
 * 角色：具体适配者（ConcreteAdaptee）
 * 类结构：实现（按接口的合同提供具体方法）适配者接口 AdvancedMediaPlayer，被适配器 MediaAdapter 按格式选择并调用。
 * 设计思路：旧类保持自身行为不动，只做好"播放 VLC"这一件事；格式调度交给适配器，
 *         对不支持的格式抛出异常，把自身能力边界表达清楚。
 * 适用场景：旧系统里已经存在的播放组件，需要被新系统复用时。
 * 通俗理解：国内插头的一种——"VLC 规格插头"，只会按自己的规格用电（播放 VLC）；
 *         想插进国外插座（MediaPlayer），得先接上转换插头（MediaAdapter），
 *         遇到非 VLC 格式会"跳闸"（抛异常）。
 */
public class VlcPlayer implements AdvancedMediaPlayer {

    /**
     * 旧类自己的播放能力：播放 VLC 格式视频
     * @param fileName 视频文件名
     */
    @Override
    public void playVlc(String fileName) {
        System.out.println("正在播放 VLC 视频：" + fileName);
    }

    /**
     * 旧接口要求实现但本类不支持的格式：抛异常明确能力边界
     * @param fileName 视频文件名
     */
    @Override
    public void playMp4(String fileName) {
        // VLC 播放器原生只支持 VLC 格式，MP4 由 Mp4Player 负责
        throw new UnsupportedOperationException("VlcPlayer 不支持播放 MP4 视频");
    }
}
