package com.example.designpattern.composite;

/**
 * 【组合模式】（Composite，结构型）——叶子节点：外包人员
 * 意图：将对象组合成树形结构以表示"部分-整体"的层次结构，使客户端对单个对象和组合对象的使用具有一致性。
 * 角色：叶子（Leaf）
 * 类结构：继承抽象组件 OrganizationComponent，与 Employee 平行，是树形结构的另一种末端节点；
 *         不重写 add / remove（沿用默认抛异常），可被容器 Department 通过 add 挂到部门下，
 *         展示时打印"外包人员"标签以区别于正式员工。
 * 设计思路：本类的存在演示组合模式"新增叶子类型零侵入"的扩展性——增加一种末端节点
 *         只需继承 OrganizationComponent 并实现 display，抽象组件、容器 Department、
 *         已有叶子 Employee 全部无需改动，树仍可统一遍历；不同叶子类型可以共存于同一棵树，
 *         客户端仍只面向 OrganizationComponent 统一编程，对正式员工与外包人员一视同仁。
 * 适用场景：组织架构中区别于正式员工的末端节点（外包、实习生、兼职）；
 *         文件系统中新类型的文件；菜单中的特殊菜单项等。
 * 通俗理解：文件系统里冒出来的"快捷方式"——也是一种文件（叶子），
 *         只是打开方式（打印格式）和普通文件略有不同；文件夹照旧能装它、能删它，
 *         打开整个目录时它照样被统一遍历到。
 */
public class Contractor extends OrganizationComponent {

    /**
     * 构造外包人员叶子节点
     *
     * @param name 外包人员姓名
     */
    public Contractor(String name) {
        super(name);
    }

    /**
     * 统一入口：叶子节点从第 0 层开始打印自身
     */
    @Override
    public void display() {
        display(0);
    }

    /**
     * 叶子节点没有子节点：按层级缩进后打印自身，标签为"外包人员"以区别于正式员工
     *
     * @param depth 当前节点所在层级，用于缩进对齐
     */
    @Override
    protected void display(int depth) {
        // 叶子没有子节点：打印自己就结束了，缩进由 buildIndent(depth) 生成
        System.out.println(buildIndent(depth) + "外包人员：" + name);
    }
}
