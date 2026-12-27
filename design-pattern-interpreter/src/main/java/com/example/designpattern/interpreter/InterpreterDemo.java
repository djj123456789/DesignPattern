package com.example.designpattern.interpreter;

/**
 * 【解释器模式】（Interpreter，行为型）——演示客户端：规则引擎布尔表达式求值
 * 语法：关键词 in 语境；终结符判断语境包含关键词，非终结符用 OR/AND 组合子表达式，构成语法树。
 * 角色：客户端（Client），负责组装语法树并发起解释求值。
 * 类结构：定义语境字符串，通过 getMaleExpression()/getMarriedExpression() 把终结符
 *         与非终结符拼装成语法树，再统一调用树根的 interpret(context) 完成求值。
 * 设计思路：演示"规则 = 对象树"的核心思想——客户端只负责按文法组装规则并求值，
 *         完全不关心每个节点内部如何判定；同一棵语法树可以对不同语境反复求值，
 *         规则（表达式）与数据（语境）彻底分离，规则可复用、可动态拼装。
 * 适用场景：规则引擎、配置化条件判断、DSL 解析的教学演示与客户端组装参考。
 * 演示场景：规则引擎解析人员规则——
 *   getMaleExpression()    = 张三 OR 李四（至少一个是男）
 *   getMarriedExpression() = 王五 AND 赵六（都是已婚）
 * 说明：为让"张三 AND 李四 都是男"能正确判 false，终结符关键词设计为"姓名+属性"短语
 *      （如 "张三 男"），语境中的"李四 女"不会命中关键词"李四 男"。
 * <p>
 * 通俗理解：拿计算器算"1+2"的全过程——先把算式拆成一棵语法树：
 *         数字（1、2）是叶子，运算符是把叶子组合起来的节点；
 *         敲等号时从树根出发一层层往下算（递归求值），
 *         同一棵树换个数据（语境）还能再算一遍，规则与数据互不掺和。
 * 运行方式：java com.example.designpattern.interpreter.InterpreterDemo
 */
public class InterpreterDemo {

    /**
     * 演示入口：组装三种规则语法树，对同一语境求值并输出结果。
     *
     * @param args 命令行参数（本演示未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 解释器模式（Interpreter）演示 ==========");

        // 语境：规则引擎的数据上下文，代表四个人的档案
        String context = "张三 男 李四 女 王五 已婚 赵六 已婚";
        System.out.println("语境（规则引擎上下文）：\"" + context + "\"\n");

        // 1. 语法树：(张三 男) OR (李四 男)——"张三 或 李四 中至少一个是男"
        Expression male = getMaleExpression();
        System.out.println("表达式 1：张三 OR 李四（终结符\"张三 男\"、\"李四 男\"，OR 组合）");
        // 演示特征：非终结符 OR 节点递归下发语境到两个终结符叶子求值，任一命中即为 true
        System.out.println("求值：\"张三 是男？\"（张三 OR 李四）→ " + male.interpret(context)
                + "（张三在语境中是男）\n");

        // 2. 语法树：(张三 男) AND (李四 男)——"张三 与 李四 都是男"
        Expression bothMale = new AndExpression(new TerminalExpression("张三 男"), new TerminalExpression("李四 男"));
        System.out.println("表达式 2：张三 AND 李四（终结符\"张三 男\"、\"李四 男\"，AND 组合）");
        // 演示特征：同样的叶子节点换 AND 组合，语义立刻不同——"李四 男"未命中语境，整棵树为 false
        System.out.println("求值：\"张三 与 李四 都是男？\"（张三 AND 李四）→ " + bothMale.interpret(context)
                + "（李四是女，语境中只有\"李四 女\"，不满足\"李四 男\"）\n");

        // 3. 语法树：(王五 已婚) AND (赵六 已婚)——"王五 与 赵六 都是已婚"
        Expression married = getMarriedExpression();
        System.out.println("表达式 3：王五 AND 赵六（终结符\"王五 已婚\"、\"赵六 已婚\"，AND 组合）");
        // 演示特征：规则以对象树形式存在，可独立组装、复用，对同一语境反复求值
        System.out.println("求值：\"王五 与 赵六 都是已婚？\"（王五 AND 赵六）→ " + married.interpret(context)
                + "（两人在语境中都是已婚）\n");

        // 4. 新增演示：NOT 非表达式——语法树新增一种单目非终结符节点
        // 演示特征：语法树扩展——新增运算符只需新增一个表达式类（NotExpression），
        //         终结符/OR/AND 等既有类一行不改，规则引擎的规则语义即得到扩充
        Expression notLiSiMale = new NotExpression(new TerminalExpression("李四 男"));
        System.out.println("表达式 4：NOT (李四 男)（新增 NotExpression 非终结符，单目取反）");
        // 演示特征：NOT 节点对子表达式递归求值后取反——语境中只有"李四 女"，
        //         "李四 男"为 false，取反后整体为 true
        System.out.println("求值：\"李四 不是男？\" → " + notLiSiMale.interpret(context)
                + "（语境中李四是女，NOT 取反后成立）\n");

        // 5. 新增演示：NOT 与 OR 组合嵌套——"张三 与 李四 都不是男"
        // 演示特征：语法树任意嵌套——NOT 的子节点既可以是叶子（表达式 4）也可以
        //         是整棵子树（这里包住 OR 树），规则像套娃一样自由组合
        Expression neitherMale = new NotExpression(getMaleExpression());
        System.out.println("表达式 5：NOT (张三 OR 李四)（NOT 节点包住 OR 子树）");
        // 演示特征：同一棵"张三 OR 李四"子树被 NOT 整体取反后语义翻转——
        //         张三确实是男，"至少一个是男"成立，NOT 后整体为 false
        System.out.println("求值：\"张三 与 李四 都不是男？\" → " + neitherMale.interpret(context)
                + "（张三在语境中是男，\"至少一个是男\"成立，整体 NOT 后为 false）\n");

        System.out.println("==================================================");
    }

    /**
     * 规则一：张三 OR 李四（两人中至少一个是男）。
     * 组装语法树：OR 节点连接两个终结符叶子。
     *
     * @return 代表"张三 OR 李四"规则的语法树根节点
     */
    private static Expression getMaleExpression() {
        return new OrExpression(new TerminalExpression("张三 男"), new TerminalExpression("李四 男"));
    }

    /**
     * 规则二：王五 AND 赵六（两人都是已婚）。
     * 组装语法树：AND 节点连接两个终结符叶子。
     *
     * @return 代表"王五 AND 赵六"规则的语法树根节点
     */
    private static Expression getMarriedExpression() {
        return new AndExpression(new TerminalExpression("王五 已婚"), new TerminalExpression("赵六 已婚"));
    }
}
