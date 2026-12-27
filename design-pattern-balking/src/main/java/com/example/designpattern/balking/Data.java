package com.example.designpattern.balking;

/**
 * 【阻止模式】(Balking，并发模式)——数据（Data）：被保存的"内容"与"是否变化"标志
 * 职责：持有真正的数据内容，并用 changed 标志记录"自上次保存以来是否被修改过"，
 *       数据本身不懂保存，只管记录状态。
 * 角色：数据（Data）——被守护的对象：提供 change()（修改内容并置 changed=true）、
 *       isChanged()（查询是否变化）、markSaved()（保存完成后由 DataFile 调回，置 changed=false）。
 * 类结构：Data 持有 content（数据内容）与 changed（变更标志，又称脏标志，白话：内容有没有被
 *         "弄脏"过），全部为私有字段，只能通过方法访问——这正是"状态集中管理"的做法。
 * 设计思路：把"数据"与"保存行为"分开：Data 只回答两个问题——内容是什么？变了没有？
 *         该不该保存、怎么保存由 DataFile 决定，职责单一、各管一段。
 * 适用场景：需要"变更跟踪"（白话：知道数据从哪次之后变了）的任何领域：文档编辑器的
 *         自动保存、配置热更新、缓存失效标记等。
 * 通俗理解：写作业——本子（Data）上写着答案，写完用荧光笔在封面画个"改过了"的记号（changed=true）；
 *         妈妈检查并收好作业后擦掉记号（changed=false）。记号还在，才需要再检查一遍。
 */
public class Data {

    /** 数据内容：本演示用文本模拟"文档内容" */
    private String content;

    /** 变更标志（脏标志）：true = 内容被改过、还没保存；false = 已保存、和磁盘一致 */
    private boolean changed;

    /**
     * 构造数据：初始内容即为"刚保存过"的状态（changed=false）
     *
     * @param content 初始数据内容
     */
    public Data(String content) {
        this.content = content;
        this.changed = false; // 初始视为已保存：没有变更，第一次保存请求应被"阻止"
    }

    /**
     * 修改数据内容：改动后必须把 changed 置为 true，表示"内容与磁盘不一致了"
     * 说明：synchronized 保证"修改内容 + 置标志"两步对外表现为一个整体（原子操作），
     * 多线程下不会出现"内容改了、标志还没置"的中间状态。
     *
     * @param newContent 新的数据内容
     */
    public synchronized void change(String newContent) {
        this.content = newContent;
        this.changed = true; // 打上"脏标记"：下次保存请求会发现需要干活
    }

    /**
     * 查询是否有未保存的变更
     * 说明：synchronized 保证"读标志"与"写标志"互斥，多线程下不会读到半个状态
     *
     * @return true = 有变更需要保存；false = 无变更，保存请求应被"阻止"（balk）
     */
    public synchronized boolean isChanged() {
        return changed;
    }

    /**
     * 保存完成后调用：把变更标志复位为 false（内容已与磁盘一致）
     */
    public synchronized void markSaved() {
        this.changed = false;
    }

    /**
     * 读取当前数据内容
     *
     * @return 当前内容字符串
     */
    public synchronized String getContent() {
        return content;
    }
}
