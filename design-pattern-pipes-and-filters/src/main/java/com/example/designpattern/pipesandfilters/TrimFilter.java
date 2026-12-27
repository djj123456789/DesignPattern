package com.example.designpattern.pipesandfilters;

/**
 * 【管道过滤器模式】(Pipes and Filters，架构模式)——具体过滤器：去空格过滤器，去掉文本首尾的空白字符
 * 意图：只做"去首尾空格"这一件事，是流水线上的第二类示例工位。
 * 角色：具体过滤器（ConcreteFilter）——实现 Filter 契约的一道具体工序。
 * 类结构：实现 Filter 接口的 transform()；无状态（不保存会变化的数据），可被任意组合与复用。
 * 设计思路：把"去空格"这个单一职责封装成独立类；与转大写过滤器互不依赖、互不感知，
 *         它们之间唯一的联系就是"都实现 Filter 接口"——这正是过滤器可以自由换序、自由组合的基础。
 * 适用场景：用户输入清洗（去掉手误敲入的前后空格）、日志行规范化等。
 * 通俗理解：流水线上的"除尘工位"——只负责把零件盒表面（字符串首尾）的灰尘（空白字符）吹掉，
 *         中间的内容一概不动。
 */
public class TrimFilter implements Filter {

    /**
     * 加工数据：去掉文本首尾的空白字符（空格/制表符等），返回新数据（原数据保持不变）
     * @param data 待加工的数据对象
     * @return 去掉首尾空白后的新数据对象
     */
    @Override
    public Data transform(Data data) {
        // String.trim() 返回去除首尾空白后的新字符串
        return new Data(data.getContent().trim());
    }
}
