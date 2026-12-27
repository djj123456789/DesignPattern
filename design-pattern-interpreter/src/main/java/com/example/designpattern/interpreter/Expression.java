package com.example.designpattern.interpreter;

/**
 * 【解释器模式】（Interpreter，行为型）——抽象表达式：规则
 * 意图：给定一个语言，定义它的文法的一种表示，并定义一个解释器，用该表示解释语言中的句子。
 * 角色：抽象表达式（AbstractExpression）——所有终结符/非终结符表达式的公共接口
 * 类结构：只声明唯一的 interpret(context) 入口；终结符（TerminalExpression）与
 *         非终结符（OrExpression/AndExpression）都实现本接口，使叶子节点与组合
 *         节点可以无缝嵌套成语法树，客户端（InterpreterDemo）只面向本接口编程。
 * 设计思路：把"语言规则"本身建模为对象树——每个规则节点自己懂得如何解释自己，
 *         解释过程即对语法树的递归求值；这样新增规则只需新增表达式类，规则之间
 *         可以自由组合，避免了在客户端堆砌大量 if-else 规则判断。
 * 适用场景：文法简单、规则需要频繁组合变化的领域语言（规则引擎、SQL 解析、
 *         Spring EL、正则引擎等）；文法复杂时应考虑改用现成的解析器。
 * <p>
 * 通俗理解：计算器上的"算式"——不管它是单个数字，还是"1+2"这样的整条式子，
 *         敲等号时都必须能给出一个结果（interpret 判断语境是否满足）；
 *         至于它内部怎么拆、怎么算，问的人不用关心。
 */
public interface Expression {

    /**
     * 解释：判断语境是否满足当前表达式
     *
     * @param context 语境（规则引擎的数据上下文），如 "张三 男 李四 女 王五 已婚 赵六 已婚"
     * @return true=满足；false=不满足
     */
    boolean interpret(String context);
}
