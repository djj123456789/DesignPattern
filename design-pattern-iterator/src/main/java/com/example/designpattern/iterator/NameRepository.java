package com.example.designpattern.iterator;

/**
 * 【迭代器模式】（Iterator，行为型）——具体容器：员工花名册
 * 意图：提供一种方法顺序访问聚合对象中的各个元素，而又不暴露该对象的内部表示。
 * 角色：具体容器（ConcreteAggregate）
 * 类结构：实现 Container 接口，内部用 String[] 数组存储员工姓名；getIterator()
 *         每次创建并返回一个配套的具体迭代器 NameIterator（同包独立类），创建时
 *         通过构造器把 names 数组注入给它（构造注入），由它完成遍历；客户端
 *         （IteratorDemo）只依赖 Container/Iterator 接口。
 * 设计思路：把内部存储细节（数组下标、越界处理）全部封装在容器与迭代器内部，
 *         客户端从头到尾没见过 names 数组；将来把数组换成 List，只需改本类与
 *         NameIterator，客户端遍历代码一行不用动——这正是"封装变化、开闭原则"。
 * 适用场景：以集合形式维护数据、需要对外提供标准遍历能力的业务对象（花名册、
 *         商品列表、菜单树等）。
 * 优点：客户端只依赖 Iterator 接口，花名册内部无论用数组还是 List 存储，
 *       更换存储结构都不影响客户端遍历代码（封装变化、开闭原则）；
 * 缺点：每新增一种聚合对象就要新增一种迭代器，类数量成对增加。
 * Spring 对照：JDK 集合的 java.util.Iterator 与增强 for 底层都是迭代器思想；
 *             Spring 的 CompositeIterator 可把多个迭代器合并成一个按序遍历，
 *             同样是"顺序访问、不暴露内部表示"的体现。
 * 通俗理解：NameRepository 就像"花名册本子"——想看名单的人（客户端）不需要自己
 *         翻页、也不需要知道名单写在什么纸（内部存储）上；本子会递给他一根"手指"
 *         （NameIterator）逐个指过去，他只要按顺序问"还有下一个吗？下一个是谁？"即可。
 */
public class NameRepository implements Container {

    /** 花名册内部存储：客户端完全不知道这里是数组（封装内部细节） */
    private String[] names = {"张三", "李四", "王五", "赵六"};

    /**
     * 获取遍历花名册的迭代器。
     *
     * @return 一个全新的迭代器实例，各自独立遍历
     */
    @Override
    public Iterator getIterator() {
        // 每次调用都返回一个全新的迭代器，各自维护游标、互不影响；
        // 拆分后迭代器改为构造注入方式接收 names 数组（本类 names 仍保持 private 不外泄）
        return new NameIterator(names);
    }
}
