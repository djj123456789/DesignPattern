package com.example.designpattern.delegation;

/**
 * 【委派模式】（Delegation，架构类）——委派者：自己不打印，把打印请求转发给被委派者，并可在转发前后附加职责
 * 意图：以组合（对象里持有另一个对象，借它的能力干活）方式复用被委派者的能力，
 *      转发时可加前置/后置处理。
 * 角色：委派者（Delegator，只转发不干活的"传话筒"），委派模式两大角色之一。
 * 类结构：implements Printer 且组合持有 Printer 类型的目标对象；被 DelegationDemo 演示——
 *         同一委派者先后指向 RealPrinter 与 FilePrinter 两个不同目标，验证委派目标可运行时替换。
 * 设计思路：解决"复用能力"的两条路线之争——继承（子类直接拥有父类的方法）是静态的、
 *         编译期写死且只能单继承，容易造成紧耦合；委派用组合，目标对象运行时想换就换，
 *         转发前后还能附加日志、换行等额外职责，这正是"优先组合而非继承"
 *         （设计原则：能用组合就别用继承）的核心示范。
 * 适用场景：包装（Wrapper）第三方类、代理、日志增强、权限校验等"在调用前后加戏"的场景。
 * JDK 对照：java.util.Properties 内部组合 Hashtable 干活；Collections.unmodifiableList 等
 *          包装类把读写请求转发给原始集合、转发时额外拦截写操作；IO 流的
 *          BufferedReader 组合 Reader，转发读请求时额外做缓冲。
 * 通俗理解：委派者就是公司前台——收到打印任务（print 请求）自己不碰机器，
 *         先登记（前置日志）、再把文件原样转给机房那台打印机（被委派者）、
 *         最后回执确认（后置换行）。明天换成新买的打印机（换委派目标），前台流程一点不变。
 */
public class DelegatingPrinter implements Printer {

    /** 被委派的目标打印机：运行时可按需替换（动态替换：运行期换用不同的对象，不用改代码），面向 Printer 接口编程 */
    private Printer delegate;

    /**
     * 构造委派者：绑定初始的被委派目标
     * @param delegate 初始被委派的打印机对象
     */
    public DelegatingPrinter(Printer delegate) {
        // 接收被委派对象：委派者自己不实现打印，必须先持有目标，转发时才有对象可调
        this.delegate = delegate;
    }

    /**
     * 运行时替换被委派目标：委派模式"目标可变"的关键动作
     * @param delegate 新的被委派打印机对象
     */
    public void setDelegate(Printer delegate) {
        // 换掉手里的目标对象：换了对象就等于换了打印方式，本类代码一行不用改
        this.delegate = delegate;
    }

    /**
     * 打印：把请求转发给被委派者，并在转发前后附加额外职责（前置日志、后置换行）
     * @param content 要打印的文本内容
     */
    @Override
    public void print(String content) {
        // 前置处理：打印前先记录日志——委派者可以在转发前后"加戏"，这是它区别于简单转发的地方
        System.out.println("[委派者] 前置日志：收到打印任务（" + content.length() + " 个字符）");
        // 转发（委派的核心动作）：自己不实现打印逻辑，把请求原样交给被委派对象执行
        delegate.print(content);
        // 后置处理：打印完成后追加一行分隔，让输出更清晰——同样是委派者附加的职责
        System.out.println("[委派者] 后置处理：本次打印完成，输出换行");
    }
}
