package com.example.designpattern.twostepview;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 【两步视图模式】（Two Step View，PoEAA 架构模式）模式演示：
 * 同一批用户数据先经第一步视图整理成逻辑视图（中间"稿件"），
 * 再由 Web/Pdf 两个渲染器分别输出 HTML 网页与打印版式——换输出格式完全不用重写数据整理。
 * <p>
 * 职责：作为程序入口，演示两步视图"数据整理与格式排版分离、输出格式可插拔"的核心机制。
 * <p>
 * 角色：客户端（Client）——扮演"需要一个报表系统"的业务方。
 * <p>
 * 类结构：本类建 User 领域数据 → 调 FirstStageView.render 得 LogicalView →
 * 分别调 WebRenderer/PdfRenderer 渲染，打印三种产物对比。
 * <p>
 * 设计思路：演示严格按两步走——第一步只执行一次，两个渲染器消费的是同一份 LogicalView，
 * 借此证明"换输出格式不用重写数据整理"；读者可自行想象再新增一个渲染器（如邮件版），
 * 只需再写一个类，第一步与既有渲染器一行不改。
 * <p>
 * 适用场景：理解"数据与展示分离"的入门演示；对照 JSP 自定义标签分层、报表引擎的两段式渲染。
 * <p>
 * 通俗理解：一稿两排——编辑部先定稿（第一步），网页排字工与印刷排字工（两个渲染器）
 * 各自对着同一份定稿排出网页版和报纸版，谁都不用碰采访素材。
 * <p>
 * 运行方式：java com.example.designpattern.twostepview.TwoStepViewDemo
 */
public class TwoStepViewDemo {

    /**
     * 程序入口：演示第一步整理逻辑视图、第二步两种渲染器输出两种格式、以及两步的职责边界
     * @param args 命令行参数（本演示未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 两步视图（Two Step View）演示 ==========");

        // 1. 准备领域数据：两个用户（原始数据，无任何排版信息）
        //    演示特征：数据模型与展示解耦——User 只装数据，不知道将来排成网页还是报表
        System.out.println("[1. 准备领域数据（两个用户）]");
        List<User> users = new ArrayList<User>();
        // 注意：Date 的这个构造里年份从 1900 起算（95 表示 1995 年）、月份从 0 开始（2 表示 3 月）；
        // 该构造已过时，真实项目建议用 JDK 8 的 java.time.LocalDate
        users.add(new User(1, "张三", new Date(95, 2, 12), "zhangsan@example.com"));
        users.add(new User(2, "李四", new Date(99, 6, 1), "lisi@example.com"));
        System.out.println("  共 " + users.size() + " 条用户数据，均为纯领域对象（无 HTML 标签、无排版信息）");

        // 2. 第一步：数据 → 逻辑视图
        //    演示特征：第一步只做"整理"——日期统一格式化、字段统一命名，产出与输出格式无关的"稿件"
        System.out.println("\n[2. 第一步：FirstStageView 把领域数据整理成逻辑视图（中间稿件）]");
        FirstStageView firstStage = new FirstStageView();
        LogicalView logicalView = firstStage.render(users);
        System.out.println("  逻辑视图标题：" + logicalView.getTitle());
        System.out.println("  逻辑视图内容（结构化数据，与输出格式无关）：");
        for (Map<String, String> row : logicalView.getRows()) {
            System.out.println("    " + row);
        }

        // 3. 第二步变体一：逻辑视图 → HTML 网页
        //    演示特征：WebRenderer 只认逻辑视图、不认识 User——"数据整理"与"格式排版"分工完成
        System.out.println("\n[3. 第二步变体一：WebRenderer 渲染成 HTML 网页]");
        WebRenderer webRenderer = new WebRenderer();
        System.out.println(webRenderer.render(logicalView));

        // 4. 第二步变体二：逻辑视图 → 打印版式
        //    演示特征：PdfRenderer 消费的是同一份逻辑视图（第一步零改动），只换"第二步"就换了输出格式——
        //    这正是两步视图的核心价值：换输出格式不用重写数据整理
        System.out.println("[4. 第二步变体二：PdfRenderer 渲染成打印版式（同一份稿件）]");
        PdfRenderer pdfRenderer = new PdfRenderer();
        System.out.println(pdfRenderer.render(logicalView));

        // 5. 总结：两步的职责边界与可插拔性
        //    演示特征：第一步=数据到逻辑视图（整理规则只写一次），第二步=逻辑视图到具体格式（随意新增替换），
        //    输出格式可插拔（即插即用）；新增一种格式只需新增一个渲染器，数据整理逻辑一行不改
        System.out.println("[5. 两步职责总结]");
        System.out.println("  第一步（FirstStageView）：数据 → 逻辑视图，与输出格式无关，整理规则只写一次；");
        System.out.println("  第二步（WebRenderer/PdfRenderer）：逻辑视图 → 具体格式，可插拔，新增格式不影响既有代码；");
        System.out.println("  对照现实框架：JSP 自定义标签（tag）只负责渲染、数据由前置逻辑准备；报表引擎先造数据源、再套模板排版。");

        System.out.println("==================================================");
    }
}
