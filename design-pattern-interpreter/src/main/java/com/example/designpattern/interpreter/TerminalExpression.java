package com.example.designpattern.interpreter;

/**
 * 【解释器模式】（Interpreter，行为型）——终结符表达式：关键词
 * 意图：给定一个语言，定义它的文法的一种表示，并定义一个解释器，用该表示解释语言中的句子。
 * 角色：终结符表达式（TerminalExpression）——语法树的叶子节点，不再包含子表达式，负责最终判定
 * 类结构：实现 Expression 接口，内部只持有关键词 data；被非终结符表达式
 *         （OrExpression/AndExpression）组合成语法树的叶子，或被客户端直接使用，
 *         interpret 时不递归任何其他表达式。
 * 设计思路：把文法中的"最小不可再分单元"（关键词）封装为对象，语法树的递归求值
 *         到叶子节点为止；本示例刻意把关键词设计成"姓名+属性"短语（如 "张三 男"），
 *         使 "张三 AND 李四 都是男" 这类规则能被正确判定。
 * 适用场景：规则由"直接判定语境"的原子条件组成时使用，如关键词匹配、字段值
 *         相等判断等叶子规则。
 * 优点：文法易扩展，新增规则只需新增表达式类；缺点：文法复杂时类数量膨胀，难以维护。
 * Spring 对照：Spring EL（SpEL）中 ExpressionParser 解析表达式字符串生成 SpelExpression，
 *             再以 getValue(context) 求值，正是解释器模式的工业级实现。
 * <p>
 * 通俗理解：算式里的数字（叶子节点）——"1+2"里的 1 和 2，
 *         不用再往下拆，自己就知道自己的值（语境里有没有这个关键词）；
 *         整棵语法树算到最后，就是落在一片片叶子上。
 */
public class TerminalExpression implements Expression {

    /** 关键词：如 "张三 男"、"王五 已婚"（"姓名+属性"短语，命中语境即满足） */
    private String data;

    /**
     * 构造终结符表达式并保存其关键词。
     *
     * @param data 关键词（"姓名+属性"短语），如 "张三 男"
     */
    public TerminalExpression(String data) {
        this.data = data;
    }

    /**
     * 解释：判断语境中是否包含本终结符的关键词。
     *
     * @param context 语境（规则引擎的数据上下文）
     * @return 语境包含关键词返回 true，否则返回 false
     */
    @Override
    public boolean interpret(String context) {
        // 终结符的解释：语境中包含该关键词即满足
        return context.contains(data);
    }
}
