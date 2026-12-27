package com.example.designpattern.pipesandfilters;

/**
 * 【管道过滤器模式】(Pipes and Filters，架构模式)——具体过滤器：转大写过滤器，把文本全部字母转成大写
 * 意图：只做"转大写"这一件事，是流水线上的第一类示例工位。
 * 角色：具体过滤器（ConcreteFilter）——实现 Filter 契约的一道具体工序。
 * 类结构：实现 Filter 接口的 transform()；不持有任何状态（无状态：对象不保存会变化的数据），
 *         可被 Pipeline 与其他过滤器任意组合使用。
 * 设计思路：把"转大写"这个单一职责封装成一个独立类，符合单一职责原则；
 *         无状态设计让同一个过滤器实例可以同时装进多条管道、被多个线程共享而无需同步。
 * 适用场景：文本规范化（统一大小写）、日志标准化等文本清洗环节。
 * 通俗理解：流水线上的"大写工位"——不管零件盒里装的什么内容，一律把字母翻成大写，装进新盒子传给下一位。
 */
public class UppercaseFilter implements Filter {

    /**
     * 加工数据：把文本中的全部字母转换为大写，返回新数据（原数据保持不变）
     * @param data 待加工的数据对象
     * @return 转大写后的新数据对象
     */
    @Override
    public Data transform(Data data) {
        // String.toUpperCase() 返回转大写后的新字符串（String 本身不可变，原串不受影响）
        return new Data(data.getContent().toUpperCase());
    }
}
