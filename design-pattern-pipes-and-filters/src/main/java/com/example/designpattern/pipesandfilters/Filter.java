package com.example.designpattern.pipesandfilters;

/**
 * 【管道过滤器模式】(Pipes and Filters，架构模式)——过滤器：流水线上的一道独立工序，只做一件事
 * 意图：把大的处理流程拆成一系列独立的小步骤，每个过滤器只承担一个单一职责（单一职责原则：
 *      一个类只做一件事），过滤器之间互相不认识，只通过管道串起来协作。
 * 角色：过滤器（Filter）——管道过滤器模式的核心角色，所有具体过滤器的统一契约（接口）。
 * 类结构：被具体过滤器 UppercaseFilter（转大写）/TrimFilter（去首尾空格）/ReplaceFilter（替换字符）实现；
 *         被管道 Pipeline 持有并按顺序调用 transform()。
 * 设计思路：过滤器面向接口编程（只依赖 Filter 接口类型），管道不关心每个过滤器内部怎么实现，
 *         只负责"把数据依次送进去、把结果拿出来传给下一道"；因此过滤器可以任意增删、换序、复用。
 * 适用场景：文本清洗步骤（转大写/去空格/替换敏感词）、日志加工链路、请求预处理链等。
 * JDK 对照：JDK 的 java.util.stream.Stream 的 map/filter 中间操作就是"过滤器"思想的函数式版本；
 *          Servlet 的 Filter 链（javax.servlet.Filter）同样是"请求依次流过多个过滤器"的管道模型。
 * 通俗理解：本接口就是流水线上的"工位标准"——不管这道工序是拧螺丝还是喷漆，都必须遵守
 *         "零件进、零件出"（transform(Data) 收数据、返回处理后的数据）的约定，流水线才能随便排列工位。
 */
public interface Filter {

    /**
     * 加工数据：接收一份数据，返回加工后的新数据（不改原数据）
     * @param data 待加工的数据对象
     * @return 加工后得到的新数据对象
     */
    Data transform(Data data);
}
