package com.example.designpattern.interpreter;

/**
 * 【解释器模式】（Interpreter，行为型）——非终结符表达式：AND（与）
 * 意图：给定一个语言，定义它的文法的一种表示，并定义一个解释器，用该表示解释语言中的句子。
 * 角色：非终结符表达式（NonTerminalExpression）——语法树的分支节点，组合两个子表达式并定义组合语义
 * 类结构：实现 Expression 接口，持有左右两个子表达式（均为抽象类型 Expression，
 *         可以是终结符也可以是其他非终结符），interpret 时把语境递归下发给两个
 *         子表达式求值，再按"与"逻辑合并结果。
 * 设计思路：与 OrExpression 同构，只是组合语义不同——通过"同一种节点结构 +
 *         不同的合并运算"扩展文法，客户端组装规则如同搭积木；递归求值天然形成
 *         语法树的深度优先遍历，整棵树的语义由各节点自身语义叠加而成。
 * 适用场景：规则语义为"所有条件必须同时成立"（与运算）时使用，如"王五与赵六
 *         都是已婚"。
 * Spring 对照：SpEL 中的 and 运算符同样由 OpAnd 节点组合两个子表达式（SpelNodeImpl）后求值。
 * <p>
 * 通俗理解：把叶子组合起来的"与"运算符——和"或"长得一模一样，
 *         只是合并规则变成"两边都为真才为真"；
 *         同一个叶子（数字）换个运算符组合，整棵树的含义立刻不同，
 *         这就是"规则 = 积木拼接"的乐趣。
 */
public class AndExpression implements Expression {

    /** 左子表达式 */
    private Expression expr1;
    /** 右子表达式 */
    private Expression expr2;

    /**
     * 构造 AND 表达式并组合两个子表达式。
     *
     * @param expr1 左子表达式
     * @param expr2 右子表达式
     */
    public AndExpression(Expression expr1, Expression expr2) {
        this.expr1 = expr1;
        this.expr2 = expr2;
    }

    /**
     * 解释：对两个子表达式求值并做"与"运算。
     *
     * @param context 语境（规则引擎的数据上下文）
     * @return 两个子表达式都满足返回 true，否则返回 false
     */
    @Override
    public boolean interpret(String context) {
        // 与运算：两个子表达式都满足才满足（短路求值，左假则不再求值右）
        return expr1.interpret(context) && expr2.interpret(context);
    }
}
