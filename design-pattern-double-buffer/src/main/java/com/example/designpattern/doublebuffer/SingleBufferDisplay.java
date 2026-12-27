package com.example.designpattern.doublebuffer;

/**
 * 【双缓冲】(Double Buffer,架构类)——变体一(单缓冲直写):只有一块缓冲,绘制过程直接暴露给观众,会撕裂
 * 角色:单缓冲(Single Buffer)——用于对比的反例实现,演示双缓冲要解决的问题
 * 类结构:只持一块 FrameBuffer;renderFrame(char) 一行一行地改写这块唯一的画面,
 *         绘制中途画面处于"半新半旧"状态,任何此刻的读取都会看到撕裂(tearing)。
 * 设计思路:作为反例演示双缓冲存在的意义——没有后台备幕,绘制过程(一行一行填)就是展示过程,
 *         观众(读者)随时可能撞见画到一半的画面:上半新帧、下半旧帧,即撕裂;
 *         真实并发中"正在画"与"正在看"的时刻不可控,所以单缓冲的闪烁与撕裂无法避免。
 * 适用场景:仅用于教学对比;历史上部分老平台(如无硬件缓冲的早期游戏机)直写显存时常见闪烁与撕裂。
 * 通俗理解:单缓冲就像"直接在舞台上搭布景"——工人搬道具的过程观众看得一清二楚,
 *         演到一半抬头,看到的就是半台新布景半台旧布景的穿帮场面。
 */
public class SingleBufferDisplay {

    /** 唯一画面缓冲:既当画布又当屏幕,绘制过程观众全程可见 */
    private final FrameBuffer screen;

    /**
     * 创建单缓冲显示器(一块空白画面)
     * @param width 画面宽度(列数)
     * @param height 画面高度(行数)
     */
    public SingleBufferDisplay(int width, int height) {
        this.screen = new FrameBuffer(width, height);
    }

    /**
     * 一行一行地把整块画面改写为新帧(每行之间停顿,模拟真实绘制耗时)
     * @param c 新帧画面字符
     * @param rowDelayMs 每画一行后的停顿毫秒数(0 表示不停顿)
     */
    public void renderFrame(char c, long rowDelayMs) {
        for (int y = 0; y < screen.getHeight(); y++) {
            screen.fillRow(y, c);
            if (rowDelayMs > 0) {
                try {
                    Thread.sleep(rowDelayMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
    }

    /**
     * 只改写上面几行(模拟"换幕换到一半"的画面,用于确定性演示撕裂)
     * @param c 新帧画面字符
     * @param rowCount 改写前多少行
     */
    public void renderTopRows(char c, int rowCount) {
        for (int y = 0; y < rowCount && y < screen.getHeight(); y++) {
            screen.fillRow(y, c);
        }
    }

    /**
     * 读取当前唯一画面(可能正处于"画到一半"的中间态)
     * @return 正在展示的缓冲
     */
    public FrameBuffer getScreen() {
        return screen;
    }
}
