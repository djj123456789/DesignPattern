package com.example.designpattern.iterator;

import java.util.Stack;

/**
 * 【迭代器模式】（Iterator，行为型）——具体迭代器：反向遍历变体
 * 角色：具体迭代器（ConcreteIterator），是 NameIterator 的"反向"变体。
 * 类结构：实现迭代器接口 Iterator（接口＝约定类必须提供哪些方法的合同），构造时
 *         接收一个正向迭代器（由客户端传入 roster.getIterator() 的返回值），把元素
 *         依次压入内部栈；遍历时按"后进先出"弹出，即得到与正向相反的顺序。客户端
 *         只以 Iterator 接口引用它，看不到其具体类型。
 * 设计思路：把"反向遍历"做成一个独立的具体迭代器类——容器 NameRepository、既有
 *         NameIterator 与客户端遍历协议（hasNext/next）全部零改动（开闭原则：
 *         对扩展开放、对修改关闭）；同时反向迭代器持有自己的栈，与任何正向迭代器
 *         互不干扰，再次印证"遍历状态封装在迭代器自身"这一迭代器模式的核心思想。
 * 适用场景：需要逆序浏览聚合对象的场景（如倒序查看历史记录、日志回溯）；本类只
 *         依赖 Iterator 契约即可工作，无论容器内部是数组还是 List 都不受影响，
 *         充分体现迭代器对内部表示的隔离。
 * 通俗理解：ReverseNameIterator 就像"倒着点名的花名册"——它拿到正向点名的"手指"
 *         （正向迭代器）后，先把名单从头到尾抄进一个"后进先出"的桶里（压栈），
 *         点名时再从桶顶往外掏（弹栈），于是点出来的顺序恰好相反。
 */
public class ReverseNameIterator implements Iterator {

    /** 后进先出的栈：构造时按正序压入全部元素，遍历时弹出即得逆序 */
    private final Stack<String> stack = new Stack<String>();

    /**
     * 构造反向迭代器：先完整消费传入的正向迭代器，按正序把元素压入栈中。
     * 说明：构造完成后栈顶是最末尾的元素，弹出顺序即为反向遍历顺序；
     * 本类只依赖 Iterator 契约，不感知底层容器是数组还是 List。
     *
     * @param source 正向迭代器（会被一次性消费完，请传入全新实例）
     */
    public ReverseNameIterator(Iterator source) {
        // 一次性读完正向迭代器的全部元素并压栈：栈的"后进先出"特性天然给出逆序
        while (source.hasNext()) {
            stack.push((String) source.next());
        }
    }

    /**
     * 判断是否还有下一个元素（即栈中是否还有元素）。
     *
     * @return true=栈非空、还能弹出元素；false=已反向遍历完所有姓名
     */
    @Override
    public boolean hasNext() {
        return !stack.isEmpty();
    }

    /**
     * 返回当前元素并把它从栈中移出。
     *
     * @return 栈顶元素（反向顺序的下一个姓名）；栈空时打印提示并返回 null
     */
    @Override
    public Object next() {
        if (hasNext()) {
            // 弹出栈顶：栈顶始终是"反向顺序的下一个"，弹出即完成游标前移
            return stack.pop();
        }
        System.out.println("已到开头，没有更多元素");
        return null;
    }
}
