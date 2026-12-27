package com.example.designpattern.pipesandfilters;

/**
 * 【管道过滤器模式】(Pipes and Filters，架构模式)——演示客户端：同一份原料分别用手写直连与 Pipeline 管道两种方式加工，
 * 再演示"换顺序结果不同"与"同一过滤器实例装进两条管线"两个核心特征。
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 Data（数据）、UppercaseFilter/TrimFilter/ReplaceFilter（具体过滤器）、Pipeline（管道）等模式角色组装起来跑一遍
 * 类结构：PipesAndFiltersDemo 扮演编排者（客户端）：变体一用手写直连方式逐个调用过滤器，
 *         变体二用 Pipeline 管道组装三个过滤器，再换顺序、复用实例，与
 *         Data/UppercaseFilter/TrimFilter/ReplaceFilter/Pipeline 协作演示。
 * 设计思路：分四步演示——(1) 手写直连：展示过滤器单一职责但调用代码把顺序写死；
 *         (2) Pipeline 组装：展示管道把"工序序列"当作数据管理，调用方只跟管道打交道；
 *         (3) 换顺序：同样三个过滤器换装配顺序得到不同结果，展示组合灵活性；
 *         (4) 复用：同一个过滤器实例装进两条不同管线，展示过滤器可独立复用。
 * 适用场景：教学演示，直观对比"手写调用链"与"管道装配"两种写法的差异。
 * 运行方式：java com.example.designpattern.pipesandfilters.PipesAndFiltersDemo
 * 通俗理解：看一条"文本清洗流水线"——原料是一句带空格、连字符的英文；先手工把三道工序
 *         挨个叫来干活（变体一），再换成传送带自动走完全程（变体二）；把工位顺序倒一倒，
 *         出来的成品就不一样（换顺序结果不同）；同一个工位还能同时租给两条流水线用（复用）。
 */
public class PipesAndFiltersDemo {

    /**
     * 程序入口：演示管道过滤器模式——过滤器单一职责、管道任意组合、顺序灵活、实例可复用
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 管道过滤器模式（Pipes and Filters）演示 ==========");
        System.out.println("玩法：原料依次流过「转大写→去空格→替换字符」三道工序，再演示换顺序、复用\n");

        // 1. 准备原料：一段带首尾空格、连字符的文本（Data 为不可变对象，所有工序都不改原数据）
        Data raw = new Data("  hello, design-pattern!  ");
        System.out.println("【第一步】准备原料：" + raw.getContent() + "\n");

        // 2. 变体一：手写直连——不建管道，客户端自己逐个调用过滤器
        //    演示特征：每个过滤器单一职责（各自只做一件事）、可独立调用；
        //    但缺点也暴露出来——三道工序的先后顺序被硬编码在调用代码里，想换顺序只能改代码
        System.out.println("【第二步】变体一：手写直连——客户端逐个手动调用过滤器");
        Data step1 = new UppercaseFilter().transform(raw);
        System.out.println("  工序1 转大写后：" + step1.getContent());
        Data step2 = new TrimFilter().transform(step1);
        System.out.println("  工序2 去空格后：" + step2.getContent());
        Data step3 = new ReplaceFilter("e", "*").transform(step2);
        System.out.println("  工序3 替换后：" + step3.getContent());
        System.out.println("  >> 点评：顺序写死在调用代码里，重组要改代码；工序多了调用方不堪重负\n");

        // 3. 变体二：Pipeline 管道——把过滤器按顺序装进管道，execute 一次过完全部工序
        //    演示特征：管道把"工序序列"当作数据管理，调用方只跟管道打交道，
        //    不知道也不需要知道管道里装了几道工序、每道是谁（调用方与工序解耦）
        System.out.println("【第三步】变体二：Pipeline 管道——装配三道工序，一次执行");
        Pipeline pipelineA = new Pipeline();
        pipelineA.addFilter(new UppercaseFilter())
                .addFilter(new TrimFilter())
                .addFilter(new ReplaceFilter("e", "*"));
        Data resultA = pipelineA.execute(raw);
        System.out.println("  >> 最终结果A（转大写→去空格→替换）：" + resultA.getContent() + "\n");

        // 4. 换顺序结果不同：同样的三个过滤器，换装配顺序得到不同结果
        //    演示特征：工序可任意组合——过滤器之间互不依赖，管道顺序（装配顺序）就是加工顺序，
        //    顺序一变结果就变，而过滤器类本身一行都不用改
        System.out.println("【第四步】换顺序结果不同——同样三个过滤器，先替换再转大写");
        Pipeline pipelineB = new Pipeline();
        pipelineB.addFilter(new ReplaceFilter("e", "*"))
                .addFilter(new UppercaseFilter())
                .addFilter(new TrimFilter());
        Data resultB = pipelineB.execute(raw);
        System.out.println("  >> 最终结果B（替换→转大写→去空格）：" + resultB.getContent());
        System.out.println("  >> 对比：结果A 是 " + resultA.getContent() + "，结果B 是 " + resultB.getContent()
                + "——顺序不同结果不同，工序本身无需改动\n");

        // 5. 复用：同一个过滤器实例同时装进两条不同管线
        //    演示特征：过滤器无状态、可独立复用——一个 ReplaceFilter 实例装进两条管线各自工作，
        //    互不干扰（复用是"单一职责+无状态"带来的直接好处）
        System.out.println("【第五步】复用：同一个替换过滤器实例，装进两条不同管线");
        ReplaceFilter sharedReplace = new ReplaceFilter("e", "*");
        Pipeline pipelineC = new Pipeline();
        pipelineC.addFilter(new TrimFilter()).addFilter(sharedReplace);
        Pipeline pipelineD = new Pipeline();
        pipelineD.addFilter(sharedReplace).addFilter(new UppercaseFilter());
        Data resultC = pipelineC.execute(raw);
        Data resultD = pipelineD.execute(raw);
        System.out.println("  >> 管线C（去空格→替换）结果：" + resultC.getContent());
        System.out.println("  >> 管线D（替换→转大写）结果：" + resultD.getContent());
        System.out.println("  >> 同一个 ReplaceFilter 实例被两条管线复用，各跑各的顺序、互不影响\n");

        // 6. 对照讲解：真实世界里的管道过滤器
        //    演示特征：模式在真实框架中的落地——思想一样（数据沿工序链流动），实现各异
        System.out.println("【第六步】对照真实世界");
        System.out.println("  - Unix 管道：ls | grep | sort——每个命令一个职责，管道符连接，输出作为下一个的输入");
        System.out.println("  - Spring Integration：过滤器（转换组件）之间用 Channel（管道）连接，声明式编排集成流程");
        System.out.println("  - JDK Stream：list.stream().map(...).filter(...) 的函数式管道，同一思想");
        System.out.println("  - 本模块设计：Data=数据、Filter=工序、Pipeline=管道——单一职责、可独立复用、可任意组合");

        System.out.println("\n==================================================");
        System.out.println("总结：管道过滤器=大流程拆成小工序，管道只管顺序不管细节；工序独立、复用、可重组");
    }
}
