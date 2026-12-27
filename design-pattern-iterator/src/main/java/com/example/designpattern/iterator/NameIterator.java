package com.example.designpattern.iterator;

/**
 * 【迭代器模式】（Iterator，行为型）——具体迭代器：花名册数组迭代器
 * 角色：具体迭代器（ConcreteIterator），由具体容器 NameRepository 创建。
 * 类结构：实现迭代器接口 Iterator（接口＝约定类必须提供哪些方法的合同）；由
 *         NameRepository.getIterator() 通过 new NameIterator(names) 创建，只与
 *         具体容器的内部存储（String[] 数组）打交道；客户端只以 Iterator 接口
 *         引用它，看不到其具体类型。
 *         说明：本类原为 NameRepository 的非静态私有内部类，可以直接访问外部类的
 *         private String[] names 字段；拆分为独立顶层类后无法再直接访问外部类私有
 *         字段，因此改为构造注入（构造器把数组引用传进来、存到自己的 final 字段），
 *         对外行为完全不变。
 * 设计思路：迭代器与容器绑定最紧（知道数组结构、负责游标移动），把它独立成一个
 *         类、通过构造器注入数组，既保留了"专用迭代器"的职责内聚，又让迭代器不再
 *         依赖任何外部类实例；越界访问时给出友好提示，保证遍历过程的健壮性。
 * 适用场景：只服务于单一容器的专用迭代器；若多个容器共享同一遍历算法，可复用
 *         本类并分别注入各自的数据数组。
 * 通俗理解：NameIterator 就像"点名时的手指"——手指本身并不持有花名册，但点名的人
 *         把花名册（names 数组）递到它手里（构造注入），它就按顺序一个个指过去；
 *         指完最后一个再往下指时，它会礼貌地说"已到末尾"，而不是乱抓一通。
 */
public class NameIterator implements Iterator {

    /** 当前游标：指向下一个待访问元素的下标 */
    private int index;

    /** 被遍历的姓名数组：由 NameRepository 通过构造器注入，本类不再依赖外部类实例 */
    private final String[] names;

    /**
     * 构造迭代器，注入待遍历的姓名数组。
     * 说明：原实现为内部类可直接访问外部类 NameRepository 的 private 字段 names；
     * 拆分后改为构造注入，由外部类把数组引用传进来，遍历行为不变。
     *
     * @param names 待遍历的姓名数组
     */
    public NameIterator(String[] names) {
        this.names = names;
    }

    /**
     * 判断是否还有下一个元素。
     *
     * @return true=游标未越过数组末尾；false=已遍历完所有姓名
     */
    @Override
    public boolean hasNext() {
        return index < names.length;
    }

    /**
     * 返回当前元素并把游标移到下一位。
     *
     * @return 当前游标处的姓名；越界时打印提示并返回 null
     */
    @Override
    public Object next() {
        if (hasNext()) {
            // 先取出当前元素，再让游标前进一位（index++ 后移）
            return names[index++];
        }
        System.out.println("已到末尾，没有更多元素");
        return null;
    }
}
