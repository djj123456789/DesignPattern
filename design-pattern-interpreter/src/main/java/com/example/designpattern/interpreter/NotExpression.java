package com.example.designpattern.interpreter;

/**
 * 【解释器模式】（Interpreter，行为型）——非终结符表达式：NOT（非）
 * 意图：给定一个语言，定义它的文法的一种表示，并定义一个解释器，用该表示解释语言中的句子。
 * 角色：非终结符表达式（NonTerminalExpression）——语法树的分支节点，只组合一个子表达式并对结果取反
 * 类结构：实现 Expression 接口，持有单个子表达式（抽象类型 Expression，可以是
 *         终结符也可以是其他非终结符），interpret 时先递归求值子表达式，再对
 *         结果做"非"运算；子节点类型不受限，因此可以包住任意子树（如 NOT(A OR B)）。
 * 设计思路：本类是"后加入"的运算符节点，专门演示语法树的扩展性——与 And/Or
 *         二元节点不同，NOT 是单目（只有一个孩子）运算符，但同样遵守"同一种
 *         节点结构 + 不同的合并运算"的约定；新增它无需改动终结符、And、Or 任何
 *         一行代码，规则引擎的运算符集合便多了一种，且天然支持与既有节点任意
 *         嵌套，符合开闭原则（对扩展开放、对修改关闭）。
 * 适用场景：规则语义为"条件不成立"（取反）时使用，如"李四不是男"；也常与
 *         AND/OR 嵌套表达"都不满足"等复合规则。
 * 通俗理解：把叶子组合起来的"非"运算符——它只有一个孩子，把孩子算出来的答案
 *         整个翻转（真变假、假变真）。有了它，规则从"谁是谁"扩展到了"谁不是
 *         谁"；它还能把整棵子树一口吞下再取反，就像算式里的负号既能作用单个
 *         数字也能作用一整个括号——语法树因此又多了一种搭积木的姿势。
 */
public class NotExpression implements Expression {

    /** 被取反的子表达式 */
    private Expression expr;

    /**
     * 构造 NOT 表达式并持有待取反的子表达式。
     *
     * @param expr 被取反的子表达式（终结符或其他非终结符均可）
     */
    public NotExpression(Expression expr) {
        this.expr = expr;
    }

    /**
     * 解释：先对子表达式求值，再对结果取反。
     *
     * @param context 语境（规则引擎的数据上下文）
     * @return 子表达式不满足返回 true，子表达式满足返回 false
     */
    @Override
    public boolean interpret(String context) {
        // 非运算：子表达式满足则整体不满足，反之亦然——单目节点同样只面向
        // 抽象类型 Expression 递归，不关心孩子是叶子还是另一棵子树
        return !expr.interpret(context);
    }
}
