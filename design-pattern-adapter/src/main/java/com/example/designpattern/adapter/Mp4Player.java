package com.example.designpattern.adapter;

/**
 * 【适配器模式】（Adapter，结构型）——具体适配者：MP4 播放器（旧类，接口与客户端不兼容）
 * 意图：将一个类的接口转换成客户期望的另一个接口，使原本因接口不兼容而无法合作的类可以一起工作。
 * 角色：具体适配者（ConcreteAdaptee）
 * 类结构：实现（按接口的合同提供具体方法）适配者接口 AdvancedMediaPlayer，被适配器 MediaAdapter 按格式选择并调用。
 * 设计思路：与 VlcPlayer 对称——旧类只负责 MP4 一种格式，格式识别与调度全部收敛到适配器，
 *         避免旧类为了"兼容新客户端"而被修改。
 * 适用场景：旧系统里已经存在的播放组件，需要被新系统复用时。
 * 通俗理解：国内插头的另一种——"MP4 规格插头"，与 VlcPlayer 对称，只认 MP4 一种格式；
 *         同样要借助转换插头（MediaAdapter）才能接进国外插座（MediaPlayer）。
 */
public class Mp4Player implements AdvancedMediaPlayer {

    /**
     * 旧接口要求实现但本类不支持的格式：抛异常明确能力边界
     * @param fileName 视频文件名
     */
    @Override
    public void playVlc(String fileName) {
        // MP4 播放器原生只支持 MP4 格式，VLC 由 VlcPlayer 负责
        throw new UnsupportedOperationException("Mp4Player 不支持播放 VLC 视频");
    }

    /**
     * 旧类自己的播放能力：播放 MP4 格式视频
     * @param fileName 视频文件名
     */
    @Override
    public void playMp4(String fileName) {
        System.out.println("正在播放 MP4 视频：" + fileName);
    }
}
