package com.example.designpattern.callback;

/**
 * 【回调模式】（Callback，行为型）——任务结果：任务完成后回传给调用方的结果数据
 * <p>
 * 意图：把"任务完成后要做什么"作为参数传给任务执行方，执行方完成后反过来调用它。
 * 角色：结果对象（Result Object），回调的"信封"——把任务产出的数据打包回传。
 * 类结构：不可变对象（创建后字段不能再改），保存任务名 taskName、产出内容 data、
 *         耗时 durationMillis，提供对应 getter（只读访问方法）；作为泛型回调
 *         Callback&lt;TaskResult&gt; 的类型参数 T，保证 onSuccess 拿到的是强类型结果。
 * 设计思路：结果与任务本身分离——任务只负责执行，结果只负责携带数据，
 *         回调接口拿到结果后即可读取任意字段，职责单一、结构清晰。
 * 适用场景：任何需要把"任务产出 + 执行信息"一次性回传的异步或同步任务。
 * <p>
 * 【通俗理解】本类就是外卖送到时的"小票"：上面写着点了什么餐（任务名）、
 * 送了什么（data）、从下单到送达花了多久（耗时）。骑手（执行方）把小票连同外卖
 * 一起交给顾客（回调方），顾客一看小票就全明白了。
 */
public class TaskResult {

    /** 任务名称 */
    private final String taskName;

    /** 任务产出的数据（演示中为模拟的下载/计算产物） */
    private final String data;

    /** 任务执行耗时（毫秒） */
    private final long durationMillis;

    /**
     * 构造一个任务结果
     * @param taskName       任务名称
     * @param data           任务产出的数据
     * @param durationMillis 任务执行耗时（毫秒）
     */
    public TaskResult(String taskName, String data, long durationMillis) {
        this.taskName = taskName;
        this.data = data;
        this.durationMillis = durationMillis;
    }

    /**
     * 获取任务名称
     * @return 任务名称
     */
    public String getTaskName() {
        return taskName;
    }

    /**
     * 获取任务产出的数据
     * @return 产出数据
     */
    public String getData() {
        return data;
    }

    /**
     * 获取任务执行耗时
     * @return 耗时（毫秒）
     */
    public long getDurationMillis() {
        return durationMillis;
    }

    /**
     * 结果摘要：方便回调方直接打印
     * @return "任务名（耗时 xxx ms）：数据" 格式的摘要字符串
     */
    @Override
    public String toString() {
        return taskName + "（耗时 " + durationMillis + " ms）：" + data;
    }
}
