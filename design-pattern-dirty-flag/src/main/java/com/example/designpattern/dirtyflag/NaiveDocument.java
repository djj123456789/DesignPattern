package com.example.designpattern.dirtyflag;

/**
 * 【脏标记模式】(Dirty Flag，并发模式)——朴素文档（NaiveDocument）：没有脏标志的对照变体
 * 职责：与 Document 做对照——它没有脏标志，每次 save() 都无条件执行保存（哪怕内容从未修改），
 *       用来展示脏标记模式要消除的浪费。
 * 角色：带脏标志对象的对照变体（Naive Variant）——同一角色、没有优化手段的"反面教材"。
 * 类结构：只有内容字段与 save()；save() 不做任何检查，直接模拟写盘。
 * 设计思路：把"没有脏标记会怎样"演出来——自动保存场景下，一天几十次例行保存里
 *         绝大多数都是"内容没变也重写一遍"，脏标记模式正是为消灭这种浪费而生。
 * 适用场景：教学对照；真实世界里对应"没有变更检测的定时全量保存"
 *         （如某些旧版软件的定时备份）。
 * 通俗理解：没有小圆点的旧版编辑器——哪怕你一个字没改，到了自动保存的点儿，
 *         它也老老实实把整个文件重写一遍磁盘。
 */
public class NaiveDocument {

    /** 模拟写盘耗时（毫秒） */
    private static final long SAVE_MILLIS = 300L;

    /** 文档内容 */
    private String content;

    /**
     * 构造朴素文档
     *
     * @param content 初始内容
     */
    public NaiveDocument(String content) {
        this.content = content;
    }

    /**
     * 修改内容（没有脏标志可置）
     *
     * @param newContent 新内容
     */
    public void setContent(String newContent) {
        this.content = newContent;
        System.out.println("    [朴素文档] 内容已修改：" + newContent);
    }

    /**
     * 保存文档（无脏检查）：每次调用都执行保存，哪怕内容从没改过——浪费写盘
     */
    public void save() {
        System.out.println("    [朴素文档] 执行保存到磁盘：" + content
                + "（没有脏标志，每次都写——改了没改一个样）");
        try {
            Thread.sleep(SAVE_MILLIS); // 模拟写盘耗时
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
        }
        System.out.println("    [朴素文档] 保存完成");
    }
}
