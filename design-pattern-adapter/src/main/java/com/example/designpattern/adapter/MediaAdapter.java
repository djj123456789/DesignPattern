package com.example.designpattern.adapter;

/**
 * 【适配器模式】（Adapter，结构型）——适配器：把高级播放器接口适配成统一的媒体播放接口
 * 意图：将一个类的接口转换成客户期望的另一个接口，使原本因接口不兼容而无法合作的类可以一起工作。
 * 角色：适配器（Adapter）
 * 类结构：本类实现目标接口 MediaPlayer 并聚合适配者接口 AdvancedMediaPlayer
 *         （包装：把不兼容的旧对象裹一层，翻译成目标接口的调用方式），
 *         被客户端 AudioPlayer 在播放新格式时创建并调用；构造时按格式选择
 *         VlcPlayer 或 Mp4Player 作为真正干活的对象。
 * 设计思路：适配器是"翻译官"——把客户端统一的 play(audioType, fileName) 调用
 *         翻译成旧接口各自的 playVlc / playMp4，新旧代码零侵入。
 * 适用场景：新旧接口并存、旧类不能修改的演进期；也常用于封装第三方 SDK 的调用方式。
 * 优点：让两个没有关联的类一起运行，提高旧类的复用性；缺点：过多使用适配器会让系统变得凌乱、难以追踪调用链。
 * Spring 对照：Spring MVC 的 DispatcherServlet 通过 HandlerAdapter 接口把不同类型的处理器
 *             （@Controller 映射的 HandlerMethod、实现 HttpRequestHandler 的类等）
 *             统一适配成 handle(request, response) 调用；
 *             JdbcTemplate 则把底层的 DataSource / Connection / Statement 适配成
 *             简洁的 query / update 方法，屏蔽 JDBC 繁琐的样板代码。
 * 通俗理解：本类就是出国旅行必带的"转换插头"——一头符合国外插座（MediaPlayer）的标准插孔，
 *         一头咬住国内插头（VlcPlayer / Mp4Player）；旅行者（AudioPlayer）用统一的 play 插进来，
 *         它负责翻译成旧插头各自认得的 playVlc / playMp4。
 */
public class MediaAdapter implements MediaPlayer {

    /** 被适配的高级播放器：构造时按格式确定具体实现 */
    private AdvancedMediaPlayer advancedMediaPlayer;

    /**
     * 构造时根据格式选择对应的旧播放器（适配器与被适配者的"组合"发生在构造期）
     * @param audioType 媒体格式，用于决定选用哪个具体适配者
     */
    public MediaAdapter(String audioType) {
        // 按格式把适配者接口指向具体的旧播放器实现
        if ("vlc".equalsIgnoreCase(audioType)) {
            // 这行把适配者接口绑定到 VlcPlayer：构造时即定下"谁真正干活"，客户端无需关心
            advancedMediaPlayer = new VlcPlayer();
        } else if ("mp4".equalsIgnoreCase(audioType)) {
            // 同理：MP4 格式由 Mp4Player 真正干活
            advancedMediaPlayer = new Mp4Player();
        }
    }

    /**
     * 目标接口方法：把统一调用"翻译"成适配者各自的播放方法
     * @param audioType 媒体格式（vlc / mp4）
     * @param fileName  文件名
     */
    @Override
    public void play(String audioType, String fileName) {
        // 适配的核心：按格式分派到旧接口的对应方法
        if ("vlc".equalsIgnoreCase(audioType)) {
            // 转发调用：把统一的 play 翻译成旧接口的 playVlc，新旧双方都不改代码
            advancedMediaPlayer.playVlc(fileName);
        } else if ("mp4".equalsIgnoreCase(audioType)) {
            // 转发调用：同理翻译成旧接口的 playMp4
            advancedMediaPlayer.playMp4(fileName);
        }
    }
}
