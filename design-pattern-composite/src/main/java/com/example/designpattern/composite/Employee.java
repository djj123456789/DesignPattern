package com.example.designpattern.composite;

/**
 * 【组合模式】（Composite，结构型）——叶子节点：员工
 * 意图：将对象组合成树形结构以表示"部分-整体"的层次结构，使客户端对单个对象和组合对象的使用具有一致性。
 * 角色：叶子（Leaf）
 * 类结构：继承（子类复用父类的已有实现）抽象组件（即抽象类，不能被直接 new 的类，用来搭骨架）
 *         OrganizationComponent，不重写（子类用自己的实现替换父类的方法） add / remove（沿用默认抛异常），
 *         是树形结构的末端节点，被容器 Department 通过 add 挂到部门下。
 * 设计思路：叶子不持有子节点集合，把"不能增删子节点"的约束用默认实现表达，
 *         同时保持与容器相同的展示入口，让客户端统一处理。
 * 适用场景：组织架构中的员工、文件系统中的文件、表达式树中的操作数等末端节点。
 * 通俗理解：文件系统里的普通文件——自身就是最终内容，里面不能再装任何东西，
 *         但和文件夹一样可以被统一"打开查看"，对外调用入口完全相同。
 */
public class Employee extends OrganizationComponent {

    /**
     * 构造员工叶子节点
     * @param name 员工姓名
     */
    public Employee(String name) {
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
     * 叶子节点没有子节点：按层级缩进后打印自身即可
     * @param depth 当前节点所在层级，用于缩进对齐
     */
    @Override
    protected void display(int depth) {
        // 叶子没有子节点：打印自己就结束了（树的末端），缩进由 buildIndent(depth) 生成
        System.out.println(buildIndent(depth) + "员工：" + name);
    }
}
