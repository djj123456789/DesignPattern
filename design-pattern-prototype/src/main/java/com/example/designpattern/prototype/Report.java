package com.example.designpattern.prototype;

import java.util.ArrayList;
import java.util.List;

/**
 * 【原型模式】（Prototype，创建型）——具体原型：周报模板，采用浅拷贝（shallow copy）策略克隆。
 *
 * <p>角色：具体原型（ConcretePrototype），实现抽象原型 Prototype 接口，提供周报的克隆实现。
 *
 * <p>类结构：本类由客户端 PrototypeDemo 直接 new 出来作为"原型/模板"使用，
 * PrototypeDemo 随后面向 Prototype 接口调用 cloneReport() 批量"复印"出结构相同的周报，
 * 省去逐字段装配的重复代码。它与 DeepReport 同为 Prototype 的具体实现，
 * 两者唯一的区别就是 cloneReport 对可变字段 sections 的处理方式（共享引用 vs 新建复制），
 * 通过对照这两个实现可以直观看出浅拷贝与深拷贝的语义差异。
 *
 * <p>设计思路：浅拷贝只复制基本类型与不可变字段的值，对可变引用类型字段仅复制引用本身、
 * 不复制其指向的对象。好处是拷贝快、省内存；代价是克隆对象与原对象共享同一个 List，
 * 任何一方修改 sections 的内容都会"波及"另一方。
 * 本例中 title 是 String（不可变对象，共享引用也安全），直接赋值即可；
 * 而 sections 是可变 List，cloneReport 中直接共享引用，正是为了演示浅拷贝的缺陷——
 * 重写 clone 时若漏掉对可变引用类型字段的单独复制，就会得到浅拷贝而非真正独立的副本。
 *
 * <p>适用场景：原型对象的可变字段只会被读取、不会被修改（只读模板），或明确接受
 * "副本与原型共享可变数据"的语义时，用浅拷贝换取更高的性能与更低的内存占用。
 *
 * <p>通俗理解：复印时正文页偷懒共用——封面（标题）重新印了一份，
 * 正文却直接和原件共用同一沓纸（共享 List 引用）；
 * 任何一方在纸上写个字（修改 sections），另一方立刻能看到，
 * 这就是"复印件和原件绑在一起"的浅拷贝：复印快、省纸，但两边不再独立。
 */
public class Report implements Prototype {

    private String title;              // 报告标题：String 不可变，浅拷贝时直接共享引用也安全，不会互相影响
    private List<String> sections;     // 报告内容（可变引用）：浅拷贝只复制引用，克隆后与模板共享同一 List，这是浅拷贝缺陷的根源

    /**
     * 构造一个指定标题的空周报模板。
     *
     * @param title 报告标题（不可变 String，克隆时可直接共享，无需复制）
     */
    public Report(String title) {
        this.title = title;
        this.sections = new ArrayList<String>();
    }

    /**
     * 追加一节内容到报告正文。
     * 演示中通过它修改模板，观察浅拷贝下克隆对象是否被"波及"。
     *
     * @param section 要追加的正文小节内容
     */
    public void addSection(String section) {
        sections.add(section);
    }

    /**
     * 获取报告标题。
     *
     * @return 报告标题（不可变 String，原对象与克隆对象共享它不会产生数据安全问题）
     */
    public String getTitle() {
        return title;
    }

    /**
     * 获取报告正文列表。
     *
     * @return 正文小节列表；浅拷贝下克隆对象与本对象返回的是同一个 List，任何一方修改都会相互可见
     */
    public List<String> getSections() {
        return sections;
    }

    /**
     * 克隆一份周报，采用浅拷贝（shallow copy）策略。
     * 拷贝过程：新建 Report 对象，不可变的 title 直接共享，可变字段 sections 沿用原引用，
     * 因此克隆对象与原对象指向同一个 List——修改原对象的 sections 会同步反映到克隆对象，
     * 这正是浅拷贝的缺陷，也是 PrototypeDemo 第一段演示要验证的内容。
     *
     * @return 与模板共享 sections 引用的一份"浅"副本
     */
    @Override
    public Object cloneReport() {
        Report copy = new Report(this.title);
        copy.sections = this.sections;    // 共享同一个 List 引用，未做复制：两个对象从此绑定同一份数据，一方增删内容另一方立刻可见（浅拷贝的缺陷根源）
        return copy;
    }
}
