package com.example.designpattern.composite;

import java.util.ArrayList;
import java.util.List;

/**
 * 【组合模式】（Composite，结构型）——容器节点：部门
 * 意图：将对象组合成树形结构以表示"部分-整体"的层次结构，使客户端对单个对象和组合对象的使用具有一致性。
 * 角色：容器（Composite）
 * 类结构：继承（子类复用父类的已有实现）抽象组件 OrganizationComponent，聚合（整体持有部分的引用）子组件集合 children，
 *         子组件可以是叶子 Employee（员工）也可以是下级容器 Department（子部门），
 *         从而形成可无限嵌套的树形结构。
 * 设计思路：容器的 display 先打印自身再递归（方法自己调用自己，一层层往下算）遍历子节点，递归正是组合模式的灵魂——
 *         一次调用即可遍历整棵子树，且支持运行期动态增删节点。
 * 适用场景：部门、目录、菜单等"可以包含同类子项"的容器节点。
 * 通俗理解：文件系统里的文件夹——里面既可以装文件，也可以装文件夹；
 *         统一按"查看内容"处理：先报自己的名字，再挨个打开里面的东西，一层层直到全部打开。
 */
public class Department extends OrganizationComponent {

    /** 子组件集合：可容纳叶子（员工）或下级容器（子部门） */
    private List<OrganizationComponent> children = new ArrayList<OrganizationComponent>();

    /**
     * 构造部门容器节点
     * @param name 部门名称
     */
    public Department(String name) {
        super(name);
    }

    /**
     * 容器节点重写：向子组件集合添加节点（员工或子部门）
     * @param component 要添加的子组件
     */
    @Override
    public void add(OrganizationComponent component) {
        // 把子组件加入列表——容器"聚合"子组件的关键：部门持有员工（或子部门）的引用
        children.add(component);
    }

    /**
     * 容器节点重写：从子组件集合移除节点
     * @param component 要移除的子组件
     */
    @Override
    public void remove(OrganizationComponent component) {
        children.remove(component);
    }

    /**
     * 统一入口：容器节点从第 0 层（根）开始打印整棵子树
     */
    @Override
    public void display() {
        display(0);
    }

    /**
     * 先打印部门自身，再对每个子节点以 depth + 1 递归调用，实现整棵树的缩进输出
     * @param depth 当前部门所在层级，子节点层级在此基础上加 1
     */
    @Override
    protected void display(int depth) {
        System.out.println(buildIndent(depth) + "部门：" + name);
        // 遍历每个子组件，递归调用它自己的 display：子节点层级 +1，一层层往下直到叶子为止
        for (OrganizationComponent child : children) {
            child.display(depth + 1);
        }
    }
}
