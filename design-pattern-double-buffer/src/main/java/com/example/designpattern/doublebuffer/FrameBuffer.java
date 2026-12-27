package com.example.designpattern.doublebuffer;

/**
 * 【双缓冲】(Double Buffer,架构类)——帧缓冲:一块二维字符画布,保存"一帧完整画面"的每个像素
 * 角色:缓冲(Buffer)——被双缓冲显示器持有,是"后台备幕"与"前台正在演"的具体画面
 * 类结构:DoubleBufferDisplay 持前/后两块 FrameBuffer;WriterTask 经后台缓冲逐格填色,
 *         ReaderTask 只读前台缓冲逐格校验;SingleBufferDisplay(单缓冲变体)只持一块直写。
 * 设计思路:画面先画进缓冲再整体展示,把"绘制过程"(一格一格填)与"展示瞬间"(一次切换)分开——
 *         观众永远只能看到完整缓冲,看不到画到一半的过程,这就是消除撕裂(画面半新半旧的错乱)的关键。
 * 适用场景:显卡的帧缓冲(frame buffer)与 vsync(垂直同步:等显示器刷新的间隙再切换缓冲)即此思想。
 * 通俗理解:帧缓冲就是话剧的"一块幕布"——演员换装、布景都在幕后(缓冲)完成,幕布一拉(切换),
 *         观众看到的永远是布置完成的整场戏,而不是搬道具搬到一半的场面。
 */
public class FrameBuffer {

    /** 像素网格:char[y][x],一个字符代表一个像素 */
    private final char[][] pixels;

    /** 画面宽度(列数) */
    private final int width;

    /** 画面高度(行数) */
    private final int height;

    /**
     * 创建一块全空白的帧缓冲(全部填 '.' 表示空像素)
     * @param width 画面宽度(列数)
     * @param height 画面高度(行数)
     */
    public FrameBuffer(int width, int height) {
        this.width = width;
        this.height = height;
        this.pixels = new char[height][width];
        fill('.');
    }

    /**
     * 把整块缓冲填成同一个字符(画一整帧纯色画面,演示用)
     * @param c 要填充的字符(如 'A' 代表第 1 帧画面、'B' 代表第 2 帧)
     */
    public void fill(char c) {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                pixels[y][x] = c;
            }
        }
    }

    /**
     * 把指定行的像素填成某个字符(模拟"一行一行地画",用于演示写到一半的画面)
     * @param row 行号(0 起)
     * @param c 要填充的字符
     */
    public void fillRow(int row, char c) {
        for (int x = 0; x < width; x++) {
            pixels[row][x] = c;
        }
    }

    /**
     * 读取某个像素的颜色
     * @param x 列(0 起)
     * @param y 行(0 起)
     * @return 该像素的字符
     */
    public char getPixel(int x, int y) {
        return pixels[y][x];
    }

    /**
     * 获取画面宽度
     * @return 列数
     */
    public int getWidth() {
        return width;
    }

    /**
     * 获取画面高度
     * @return 行数
     */
    public int getHeight() {
        return height;
    }
}
