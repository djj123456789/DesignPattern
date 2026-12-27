package com.example.designpattern.adapter;

/**
 * 【适配器模式】（Adapter，结构型）——适配者接口：高级媒体播放器
 * 意图：将一个类的接口转换成客户期望的另一个接口，使原本因接口不兼容而无法合作的类可以一起工作。
 * 角色：适配者（Adaptee）
 * 类结构：本接口是"旧系统"的现有接口，被适配器 MediaAdapter 聚合使用；
 *         VlcPlayer / Mp4Player 分别实现本接口中的一个方法，对不支持的格式抛出异常。
 * 设计思路：被适配者完全不知道适配器的存在，旧接口保持原样不动，
 *         新旧系统通过适配器解耦（让新旧两部分各自独立、互不依赖），旧代码零侵入。
 * 适用场景：存在一个已经在运行、不能轻易修改接口的旧类，需要把它接入新系统时。
 * 通俗理解：本接口相当于"国内插头"的接口规格——插脚形状与国外插座（MediaPlayer）不兼容，
 *         直接插会失败；它自身保持原样不改，全靠转换插头（MediaAdapter）来对接。
 */
public interface AdvancedMediaPlayer {

    /**
     * 播放 VLC 格式视频（旧接口方法：仅 VlcPlayer 支持，Mp4Player 调用会抛异常）
     * @param fileName 视频文件名
     */
    void playVlc(String fileName);

    /**
     * 播放 MP4 格式视频（旧接口方法：仅 Mp4Player 支持，VlcPlayer 调用会抛异常）
     * @param fileName 视频文件名
     */
    void playMp4(String fileName);
}
