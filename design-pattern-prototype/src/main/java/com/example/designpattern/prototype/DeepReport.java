package com.example.designpattern.prototype;

import java.util.ArrayList;
import java.util.List;

/**
 * 【原型模式】（Prototype，创建型）——具体原型：深拷贝周报，克隆时连可变字段一起复制，实现完全隔离。
 *
 * <p>角色：具体原型（ConcretePrototype），同样实现抽象原型 Prototype 接口。
 *
 * <p>类结构：与 Report 并列为 Prototype 的两个具体实现，类结构几乎对称；
 * PrototypeDemo 把它当作周报模板，先 new 出原型再调用 cloneReport() 生成独立副本。
 * 与 Report 的差异集中在 cloneReport 对 sections 的处理上：
 * Report 直接共享引用（浅拷贝），本类新建 List 并复制全部元素（深拷贝），
 * 两个类放在同一模块正是为了对照两种拷贝策略的语义差异。
 *
 * <p>设计思路：深拷贝（deep copy）不仅复制引用，还会为每个可变引用类型字段
 * 重新创建一份内容相同的独立对象。克隆对象与原对象各持有一份互不相干的 List，
 * 任何一方的修改都不会影响另一方，实现完全的数据隔离。
 * 这正是 GoF 原型模式提醒的核心要点：重写 clone 时，可变引用类型字段必须单独复制，
 * 否则得到的只是浅拷贝。代价是克隆需要额外的内存与逐项复制的时间，
 * 且字段嵌套越深（引用里还套引用），深拷贝的递归成本越高。
 *
 * <p>适用场景：克隆出的副本需要被独立修改（如模板生成后各业务方各自填充内容），
 * 或者必须保证原型与副本之间的数据安全隔离时，应使用深拷贝。
 *
 * <p>通俗理解：认真复印——封面、正文每一页都重新印了一份
 * （新建 List 并复制全部元素），复印件和原件各拿各的纸；
 * 你在复印件上乱涂乱画，原件毫发无损，
 * 代价是多花纸和复印时间（多占内存与逐项复制的时间）。
 */
public class DeepReport implements Prototype {

    private String title;              // 报告标题：String 不可变，深浅拷贝都只需复制引用即可保证安全
    private List<String> sections;     // 报告内容（可变引用）：深拷贝时必须在 cloneReport 中新建 List 逐项复制，否则退化为浅拷贝

    /**
     * 构造一个指定标题的空周报模板。
     *
     * @param title 报告标题（不可变 String，克隆时直接赋值即可）
     */
    public DeepReport(String title) {
        this.title = title;
        this.sections = new ArrayList<String>();
    }

    /**
     * 追加一节内容到报告正文。
     * 演示中通过它修改模板，验证深拷贝下克隆对象不受影响。
     *
     * @param section 要追加的正文小节内容
     */
    public void addSection(String section) {
        sections.add(section);
    }

    /**
     * 获取报告标题。
     *
     * @return 报告标题（不可变 String，克隆时无需额外复制）
     */
    public String getTitle() {
        return title;
    }

    /**
     * 获取报告正文列表。
     *
     * @return 正文小节列表；深拷贝下克隆对象与本对象各持有一份独立 List，互不影响
     */
    public List<String> getSections() {
        return sections;
    }

    /**
     * 克隆一份周报，采用深拷贝（deep copy）策略。
     * 拷贝过程：新建 DeepReport 对象后，为可变字段 sections 再 new 一个 ArrayList
     * 并复制全部元素，使克隆对象与原对象各持有一份互不相干的 List——
     * 修改原对象的 sections 不会影响克隆对象，实现完全的数据隔离，
     * 这正是 PrototypeDemo 第二段演示要验证的内容。
     *
     * @return 与原对象内容相同但数据完全独立的一份"深"副本
     */
    @Override
    public Object cloneReport() {
        DeepReport copy = new DeepReport(this.title);
        copy.sections = new ArrayList<String>(this.sections);    // 新建 List，复制全部内容：这是深拷贝的关键一步，可变字段不单独复制就会退化为浅拷贝（共享引用）
        return copy;
    }
}
