package com.example.designpattern.pipesandfilters;

/**
 * 【管道过滤器模式】(Pipes and Filters，架构模式)——具体过滤器：替换过滤器，把文本中的指定子串替换成另一个子串
 * 意图：只做"字符替换"这一件事，是流水线上的第三类示例工位；替换目标由构造参数决定，
 *      因此同一个类可以造出"把 e 换成 *""把 - 换成空格"等多种工序。
 * 角色：具体过滤器（ConcreteFilter）——实现 Filter 契约的一道具体工序。
 * 类结构：持有两个构造时确定、之后不变的参数（目标子串 target、替换串 replacement）；
 *         实现 Filter 接口的 transform()。参数在创建时固定（不可变配置），运行期不会被修改。
 * 设计思路：通过构造参数把"同一个替换逻辑"实例化成不同的工序，比每种替换写一个类更灵活；
 *         配置在构造时固定，保证过滤器实例可安全复用（同一个实例装进多条管道行为一致）。
 * 适用场景：敏感词替换、格式统一（如把 "-" 统一成 " "）、日志脱敏等。
 * 通俗理解：流水线上的"贴标工位"——工位投料前先告诉它"见到什么就换成什么"
 *         （构造参数 target/replacement），之后每个经过的零件盒都按这条规则处理；
 *         换一条规则不用换工位，重新投料（new 一个新实例）即可。
 */
public class ReplaceFilter implements Filter {

    /** 要被替换掉的旧子串（构造时确定，之后不变） */
    private final String target;

    /** 替换成的新子串（构造时确定，之后不变） */
    private final String replacement;

    /**
     * 构造替换过滤器，指定替换规则
     * @param target      要被替换掉的旧子串
     * @param replacement 替换成的新子串
     */
    public ReplaceFilter(String target, String replacement) {
        this.target = target;
        this.replacement = replacement;
    }

    /**
     * 加工数据：把文本中所有出现的目标子串替换成新子串，返回新数据（原数据保持不变）
     * @param data 待加工的数据对象
     * @return 替换完成后的新数据对象
     */
    @Override
    public Data transform(Data data) {
        // String.replace(旧串, 新串) 会把旧串所有出现的位置全部替换，返回新字符串
        return new Data(data.getContent().replace(target, replacement));
    }
}
