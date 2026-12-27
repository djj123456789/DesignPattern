package com.example.designpattern.adapter;

/**
 * 【适配器模式】（Adapter，结构型）——客户端：音频播放器
 * 意图：将一个类的接口转换成客户期望的另一个接口，使原本因接口不兼容而无法合作的类可以一起工作。
 * 角色：客户端（Client）
 * 类结构：本类实现目标接口 MediaPlayer，依赖（自己不直接实现，而是借助别的对象完成）
 *         适配器 MediaAdapter 处理自身不认识的格式；对使用者而言新旧播放能力统一为同一个 play 方法。
 * 设计思路：客户端自身能力（mp3）与扩展能力（vlc/mp4）在代码里分离——
 *         新格式走适配器分支，将来再加新格式只需让适配器认识它，客户端主体不用动。
 * 适用场景：客户端需要以一种统一方式同时使用新旧两类服务时。
 * 通俗理解：本类就是"带着国内电器出国旅行的人"——自己只会插国内插座（原生播放 mp3），
 *         到了国外（遇到 vlc/mp4）就掏出转换插头（MediaAdapter）帮忙；
 *         连转换插头都搞不定的格式（如 avi），就明确提示不支持。
 */
public class AudioPlayer implements MediaPlayer {

    /**
     * 播放媒体文件：mp3 原生播放，vlc/mp4 经适配器转发，其余提示不支持
     * @param audioType 媒体格式（mp3 / vlc / mp4 / ...）
     * @param fileName  文件名
     */
    @Override
    public void play(String audioType, String fileName) {
        if ("mp3".equalsIgnoreCase(audioType)) {
            // 原生支持 MP3：直接播放，不经过适配器
            System.out.println("正在播放 MP3 音乐：" + fileName);
        } else if ("vlc".equalsIgnoreCase(audioType) || "mp4".equalsIgnoreCase(audioType)) {
            // 新格式：委托适配器转发，旧播放器类一行代码都不用改
            // 创建转换插头（委托：把自己的活交给另一个对象去做）：构造时按格式自动装配对应的旧播放器
            MediaAdapter adapter = new MediaAdapter(audioType);
            adapter.play(audioType, fileName);
        } else {
            // 适配器也不认识的格式：给出明确提示，而不是抛异常中断
            System.out.println("不支持的音频格式：" + audioType + "，无法播放文件 " + fileName);
        }
    }
}
