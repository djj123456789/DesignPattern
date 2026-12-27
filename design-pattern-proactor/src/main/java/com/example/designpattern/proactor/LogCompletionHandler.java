package com.example.designpattern.proactor;

/**
 * 【前摄器模式】(Proactor，并发模式)——具体完成处理器：日志完成处理器，收到完成通知后把结果打印出来
 * 意图：扮演"取件人"——不关心操作什么时候完成、由哪条线程完成，只要前摄器回调
 *      onCompleted()，就把结果打印出来。
 * 角色：具体完成处理器（ConcreteCompletionHandler）——实现 CompletionHandler 契约的处理器。
 * 类结构：持有一个主人名字 owner（演示输出用，区分是给谁注册的处理器）；
 *         被异步操作 AsyncOperation 持有，完成时被前摄器统一回调。
 * 设计思路：处理器只写"怎么收拾结果"（这里就是打印日志），与异步操作的执行逻辑
 *         完全解耦——同一个处理器可以注册给任意多个异步操作。
 * 适用场景：异步任务完成后的日志记录、通知、页面回填等收尾处理。
 * 通俗理解：取件人接到快递柜电话（onCompleted 回调）后只做一件事：取件并记一笔
 *         （打印结果）。包裹是谁寄的、路上走了几天，取件人都不管。
 */
public class LogCompletionHandler implements CompletionHandler {

    /** 处理器主人名字（演示输出用） */
    private final String owner;

    /**
     * 构造日志完成处理器
     * @param owner 处理器主人名字（演示输出用）
     */
    public LogCompletionHandler(String owner) {
        this.owner = owner;
    }

    /**
     * 完成回调：打印收到完成通知及操作结果
     * @param result 异步操作的产出结果
     */
    @Override
    public void onCompleted(Object result) {
        // 处理器收拾结果：此处为教学演示，只打印收到的完成通知与结果
        System.out.println("    [完成回调] " + owner + " 收到系统完成通知：" + result);
    }
}
