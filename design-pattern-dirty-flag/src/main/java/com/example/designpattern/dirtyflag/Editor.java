package com.example.designpattern.dirtyflag;

/**
 * 【脏标记模式】(Dirty Flag，并发模式)——编辑器（Editor）：模拟用户编辑的一方
 * 职责：模拟用户编辑文档——edit(Document, 新内容) 先假装打字（约 200ms），
 *       再调用 document.setContent 修改内容（间接点亮脏标志）。
 * 角色：修改者（Modifier）——模式的配角：它的动作是脏标志点亮的唯一原因。
 * 类结构：持有编辑者名字；edit() 打印"开始编辑 → 打字耗时 → 提交修改"三步。
 * 设计思路：修改动作与保存动作分属两个线程（编辑在主线程、保存在 AutoSaver 线程），
 *         它们之间唯一的通信就是 Document 上的脏标志——这正是脏标记模式的并发用法：
 *         两个线程不必互相等待，靠一个共享标志传递"有活干了"的信号。
 * 适用场景：模拟用户操作、模拟上游数据变更等任何"制造修改"的一方。
 * 通俗理解：坐在电脑前打字的人——他敲几下键盘（编辑），文档的小圆点就亮了（脏标志）；
 *         至于什么时候保存，他不管，自动保存会看着办。
 */
public class Editor {

    /** 模拟打字的耗时（毫秒）：编辑不是一瞬间的事 */
    private static final long TYPING_MILLIS = 200L;

    /** 编辑者名字：打印输出用 */
    private final String name;

    /**
     * 构造编辑器
     *
     * @param name 编辑者名字（用于输出）
     */
    public Editor(String name) {
        this.name = name;
    }

    /**
     * 模拟一次编辑：打字耗时后把新内容写入文档（setContent 会点亮脏标志）
     *
     * @param document   要编辑的文档
     * @param newContent 新内容
     * @throws InterruptedException 模拟打字时被中断
     */
    public void edit(Document document, String newContent) throws InterruptedException {
        System.out.println(">>> [" + name + "] 开始编辑...");
        Thread.sleep(TYPING_MILLIS); // 模拟打字耗时
        document.setContent(newContent); // 演示特征：编辑的最终动作就是 setContent——脏标志随之点亮
        System.out.println(">>> [" + name + "] 编辑完成");
    }
}
