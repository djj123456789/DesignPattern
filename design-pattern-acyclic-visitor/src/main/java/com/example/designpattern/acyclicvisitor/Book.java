package com.example.designpattern.acyclicvisitor;

/**
 * 【无环访问者模式】(Acyclic Visitor，行为型变体)——具体元素：图书，只认识"图书访问者"这一种能力
 * 意图：扮演"体检者"——接受访问者时自己核对：对方是不是 BookVisitor？
 *      是就分派 visit(this)（调用方的对象类型交给重载方法定位，实现按类型分派），
 *      不是就打印跳过信息（教学可见），保证系统安全运行。
 * 角色：具体元素（ConcreteElement）——访问者模式中被访问的图书对象。
 * 类结构：持有书名 title；实现 Element 接口的 accept()，内部用 instanceof 判断
 *         访问者是否实现 BookVisitor 小接口；被客户端与具体访问者协作使用。
 * 设计思路：accept 里的 instanceof 判断是无环访问者的"分派开关"——它替代了
 *         经典访问者"总接口全类型重载"的编译期分派，把"支持与否"的判断挪到运行时；
 *         代价是失去编译期强制检查（访问者忘实现某类型不会被编译器提醒），
 *         换来元素类型的自由扩展（新增类型不破坏任何已有类）。
 * 适用场景：图书档案系统等按类型分派处理的场景。
 * 通俗理解：图书就是"内科体检者"——见到医生先看他的内科证（instanceof BookVisitor）：
 *         有证就让他查（visit(this)），没证就客客气气说"您看不了我，下一位"。
 */
public class Book implements Element {

    /** 书名 */
    private final String title;

    /**
     * 构造图书元素
     * @param title 书名
     */
    public Book(String title) {
        this.title = title;
    }

    /**
     * 接受访问者：判断访问者是否实现 BookVisitor，支持则分派访问，不支持则安全跳过
     * @param visitor 前来访问的访问者
     */
    @Override
    public void accept(AcyclicVisitor visitor) {
        // instanceof 判断（运行时类型检查：判断对象是否属于某个接口/类）：
        // 访问者实现了 BookVisitor 小接口才具备"访问图书"的能力
        if (visitor instanceof BookVisitor) {
            // 强转后分派：把"我（this）"交给访问者处理——支持则调用对应小接口的 visit
            ((BookVisitor) visitor).visit(this);
        } else {
            // 不支持则安全跳过：无环访问者的"忽略机制"——访问者不关心图书，系统照常运转
            System.out.println("    [图书] 当前访问者不支持访问图书，自动跳过（安全忽略）");
        }
    }

    /**
     * 查询书名
     * @return 书名
     */
    public String getTitle() {
        return title;
    }
}
