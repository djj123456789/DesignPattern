package com.example.designpattern.doublebuffer;

/**
 * 【双缓冲】(Double Buffer,架构类)——双缓冲显示器:后台备幕 + 前台演出,swap() 原子换幕
 * 角色:双缓冲(Double Buffer)主体——持有前/后两块帧缓冲并负责原子切换(原子:要么完全发生、
 *         要么完全不发生,中间不存在"切换了一半"的状态)
 * 类结构:持 front(前台:观众正在看,约定只读)与 back(后台:画师正在画)两块 FrameBuffer;
 *         WriterTask 调 renderFrame(char) 往后台画满再 swap();ReaderTask 调 getFront() 读前台。
 * 设计思路:写入永远只发生在后台缓冲,前台缓冲只读;swap() 只做一次引用交换(Java 中引用赋值
 *         是原子操作),读者拿到的前台引用要么是完整旧帧、要么是完整新帧,绝无"半新半旧"的
 *         中间态——这就是"后台渲染 + 原子切换,避免画面闪烁与撕裂"的机制。
 * 适用场景:Swing 默认对每个组件启用双缓冲(先把组件画到内存缓冲再整体贴屏,消除闪烁);
 *         显卡 vsync/翻页(flip)也基于同思想;游戏引擎的交换链(swap chain)。
 * 通俗理解:话剧换幕——后台(back 缓冲)布置下一幕,前台(front 缓冲)继续演,幕布一拉(swap)无缝切换。
 */
public class DoubleBufferDisplay {

    /** 画面尺寸:宽度 */
    private final int width;

    /** 画面尺寸:高度 */
    private final int height;

    /** 前台缓冲:观众正在看的画面,约定只读 */
    private FrameBuffer front;

    /** 后台缓冲:正在绘制下一帧的工作区,写入只发生在这里 */
    private FrameBuffer back;

    /**
     * 创建双缓冲显示器,前后台各一块空白缓冲
     * @param width 画面宽度(列数)
     * @param height 画面高度(行数)
     */
    public DoubleBufferDisplay(int width, int height) {
        this.width = width;
        this.height = height;
        this.front = new FrameBuffer(width, height);
        this.back = new FrameBuffer(width, height);
    }

    /**
     * 在后台缓冲画满一整帧纯色画面,然后原子切换到前台(观众看到新帧)
     * @param c 本帧画面字符
     */
    public void renderFrame(char c) {
        back.fill(c);   // 只在后台缓冲上绘制:此刻前台仍在展示上一帧,观众看不到绘制过程
        swap();         // 绘制完成后一键换幕:新画面立刻成为前台
    }

    /**
     * 原子切换前后台:前台引用换成刚画好的后台,后台换成一块全新缓冲
     * 为什么换全新缓冲:旧前台(上一帧画面)直接退役、不再被写者复用改写,保证"已经拿到旧前台
     * 引用、还在慢慢读的读者"永远读到完整旧帧(真实引擎常用交换链/三缓冲解决缓冲复用竞争)。
     * 为什么一句 front = back 就够:Java 引用赋值是原子操作,读者要么读到旧引用、要么读到新引用,
     * 不存在"读到半个新半个旧"的中间态。
     */
    public void swap() {
        front = back;
        back = new FrameBuffer(width, height);
    }

    /**
     * 读取当前前台缓冲(只读约定:读者不许往里面写)
     * @return 正在展示的画面
     */
    public FrameBuffer getFront() {
        return front;
    }
}
