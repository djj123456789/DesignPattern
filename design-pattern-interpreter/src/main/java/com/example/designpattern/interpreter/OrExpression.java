package com.example.designpattern.interpreter;

/**
 * 【解释器模式】（Interpreter，行为型）——非终结符表达式：OR（或）
 * 意图：给定一个语言，定义它的文法的一种表示，并定义一个解释器，用该表示解释语言中的句子。
 * 角色：非终结符表达式（NonTerminalExpression）——语法树的分支节点，组合两个子表达式并定义组合语义
 * 类结构：实现 Expression 接口，持有左右两个子表达式（均为抽象类型 Expression，
 *         可以是终结符也可以是其他非终结符），interpret 时把语境递归下发给两个
 *         子表达式求值，再按"或"逻辑合并结果。
 * 设计思路：用"组合"而非"继承"表达文法规则——OR 节点不关心子节点是叶子还是
 *         另一个组合节点，天然支持任意深度的规则嵌套（如 A OR (B AND C)）；
 *         规则之间可自由拼装复用，规则引擎因此获得极佳的扩展性。
 * 适用场景：规则语义为"任一条件成立即可"（或运算）时使用，如"张三或李四中
 *         至少一个是男"。
 * Spring 对照：SpEL 中的 or 运算符同样由 OpOr 节点组合两个子表达式（SpelNodeImpl）后求值。
 * <p>
 * 通俗理解：把叶子组合起来的"或"运算符——它自己不直接知道答案，
 *         先把左右两个子式子各自算一遍（递归求值），
 *         再按"任一为真即为真"合并；左右两边还能继续套子式子，
 *         所以规则可以像套娃一样任意嵌套、无限加深。
 */
public class OrExpression implements Expression {

    /** 左子表达式 */
    private Expression expr1;
    /** 右子表达式 */
    private Expression expr2;

    /**
     * 构造 OR 表达式并组合两个子表达式。
     *
     * @param expr1 左子表达式
     * @param expr2 右子表达式
     */
    public OrExpression(Expression expr1, Expression expr2) {
        this.expr1 = expr1;
        this.expr2 = expr2;
    }

    /**
     * 解释：对两个子表达式求值并做"或"运算。
     *
     * @param context 语境（规则引擎的数据上下文）
     * @return 任一子表达式满足返回 true，否则返回 false
     */
    @Override
    public boolean interpret(String context) {
        // 或运算：任一子表达式满足即满足（短路求值，左真则不再求值右）
        return expr1.interpret(context) || expr2.interpret(context);
    }
}
