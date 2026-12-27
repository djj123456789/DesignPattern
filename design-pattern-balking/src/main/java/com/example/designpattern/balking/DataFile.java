package com.example.designpattern.balking;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * 【阻止模式】(Balking，并发模式)——数据文件（DataFile）：带"阻止"逻辑的保存者
 * 职责：对外提供 save() 保存入口；保存前先检查变更标志——没变化就立刻返回（阻止执行），
 *       有变化才真正执行保存。
 * 角色：数据文件（DataFile）——执行保存的一方，Balking 判断的主体：它决定"这次请求做还是不做"。
 * 类结构：DataFile 持有被保存的 Data 引用，save() 先判 isChanged()，为 false 直接 return
 *         （这就是"阻止"：立即放弃、绝不等待）；为 true 才模拟写入文件，然后 markSaved() 复位标志。
 * 设计思路：阻止模式的核心一句话——"条件不满足，立即返回，不等待、不排队、不重试"。
 *         它和守护挂起模式（Guarded Suspension）正好相反：后者条件不满足时"等着"，
 *         前者条件不满足时"走人"。保存本来就是"内容没变就不用存"的幂等操作，用阻止最自然。
 * 适用场景：自动保存、防重复提交、定时清理（已清理就跳过）、防抖（白话：重复点击只生效一次）等
 *         "条件不满足就直接放弃本次执行"的场景。
 * 通俗理解：办公软件的"防重复劳动"——文档没改动时按 Ctrl+S 没有任何反应：
 *         软件看了一眼"变更标志"发现没变化，直接放弃保存动作（阻止），一秒都不浪费；
 *         有改动才真正写盘。本类就是那个"先看一眼再决定动不动手"的保存者。
 */
public class DataFile {

    /** 输出时间的格式：HH:mm:ss.SSS 毫秒级，观察两次保存的时间差 */
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    /** 被保存的数据对象：判断"要不要保存"就看它的 changed 标志 */
    private final Data data;

    /**
     * 构造数据文件，绑定要保存的数据
     *
     * @param data 被保存的数据对象
     */
    public DataFile(Data data) {
        this.data = data;
    }

    /**
     * 保存数据（带阻止逻辑）：数据没有变更时立即返回，不做任何保存动作
     * 演示要点：isChanged() 为 false 的那次调用会走"阻止"分支——打印一行提示后直接 return，
     *         耗时几乎为 0，与真正保存（模拟 500ms 写盘）形成鲜明对比。
     */
    public void save() {
        // 阻止判断（Balk Check）：没变化 → 立即放弃本次保存，这是模式的核心
        if (!data.isChanged()) {
            System.out.println("[" + LocalTime.now().format(TIME) + "] 保存请求被阻止（balk）："
                    + "数据未变更，直接返回，不执行保存");
            return;
        }
        // 有变更 → 执行真正的保存：模拟写盘耗时 500ms
        System.out.println("[" + LocalTime.now().format(TIME) + "] 数据有变更，开始保存："
                + data.getContent());
        doSave();
        data.markSaved(); // 保存完成后复位变更标志：内容与磁盘一致，下次保存会被阻止
        System.out.println("[" + LocalTime.now().format(TIME) + "] 保存完成，变更标志已复位");
    }

    /**
     * 模拟真实的磁盘写入：用 Thread.sleep(500) 假装在写文件
     */
    private void doSave() {
        try {
            Thread.sleep(500); // 假装写盘很慢，衬托"阻止"分支省下的时间
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
