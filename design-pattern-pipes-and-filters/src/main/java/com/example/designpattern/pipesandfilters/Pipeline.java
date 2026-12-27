package com.example.designpattern.pipesandfilters;

import java.util.ArrayList;
import java.util.List;

/**
 * 【管道过滤器模式】(Pipes and Filters，架构模式)——管道：把一串过滤器按顺序串起来，数据从头流到尾
 * 意图：把零散的过滤器组装成一条完整的处理流水线，调用方只需把原料交给管道，
 *      管道自动让数据依次流过每一道工序——调用方不再需要知道"有几步、每步是谁"。
 * 角色：管道（Pipe）——负责连接与传输：既"装"过滤器（addFilter 装配顺序），
 *      又"送"数据（execute 让数据依次流过）。
 * 类结构：持有 List&lt;Filter&gt; 过滤器列表；addFilter() 链式装配并返回 this（可连续追加）；
 *         execute() 遍历列表逐道工序加工数据。被客户端（PipesAndFiltersDemo）调用。
 * 设计思路：管道只面向 Filter 接口编程（只依赖接口类型），与任何具体过滤器解耦；
 *         顺序就是"装配顺序"（列表顺序），重组管道只需改变 addFilter 的先后——
 *         这正是"工序可任意组合"的落地方式。execute 中打印每道工序的加工结果，
 *         是教学演示用日志，真实框架（如 Spring Integration）会换成统一日志/监控。
 * 适用场景：把固定组合的过滤步骤封装成可复用的处理链，例如"清洗链路""日志链路"等。
 * Spring 对照：Spring Integration 用管道/过滤器架构搭企业集成流程——过滤器（各类转换组件）
 *             之间用 Channel（管道）连接，可声明式编排顺序；Servlet 的 FilterChain 也是
 *             "请求沿过滤器链顺序流动"的同一思想。
 * 通俗理解：本类就是"流水线传送带"——工位（过滤器）按装配顺序摆在传送带两边，
 *         零件盒（Data）从传送带头放上去，自动经过每一个工位，出来就是成品；
 *         想换工艺顺序，把工位挪个位置（改 addFilter 顺序）就行，工位本身不用改。
 */
public class Pipeline {

    /** 过滤器列表：列表顺序就是加工顺序（装配顺序 = 执行顺序） */
    private final List<Filter> filters = new ArrayList<Filter>();

    /**
     * 向管道尾部追加一道工序（过滤器）
     * @param filter 要追加的过滤器
     * @return 管道自身（返回 this，支持链式连续追加：pipeline.addFilter(a).addFilter(b)）
     */
    public Pipeline addFilter(Filter filter) {
        // 追加过滤器：只保存接口类型引用，管道不知道也不关心具体是哪道工序
        filters.add(filter);
        return this;
    }

    /**
     * 执行整条流水线：让数据依次流过所有过滤器，返回最终加工结果
     * @param input 送入管道的原始数据
     * @return 全部工序加工完毕后的最终数据
     */
    public Data execute(Data input) {
        // 当前数据：初始为原料，每过一道工序就替换为该工序的产出
        Data current = input;
        System.out.println("  [管道] 原料进入流水线：" + input.getContent());
        // 遍历过滤器列表：数据依次流过每一道工序（装配顺序即加工顺序）
        for (int i = 0; i < filters.size(); i++) {
            Filter filter = filters.get(i);
            current = filter.transform(current);
            // 教学日志：打印每道工序的加工结果，直观看到数据在管道中一步步变化
            System.out.println("  [管道] 第 " + (i + 1) + " 道工序 " + filter.getClass().getSimpleName()
                    + " 加工后：" + current.getContent());
        }
        return current;
    }

    /**
     * 查询管道内已装配的工序数量
     * @return 过滤器个数
     */
    public int getFilterCount() {
        return filters.size();
    }
}
