package com.example.designpattern.twostepview;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 【两步视图模式】（Two Step View，PoEAA 架构模式）——第一步视图：把领域数据整理成逻辑视图（中间"稿件"）
 * <p>
 * 职责：只做"数据整理"这一件事——把 User 对象翻译成统一的逻辑视图：日期统一格式化、
 * 字段统一命名、结构统一为"列名→值"的行表，完全不涉及任何输出格式（网页/报表）。
 * <p>
 * 角色：第一步视图（First Stage View）——两步视图模式的第一阶段，模式的核心角色之一。
 * <p>
 * 类结构：提供 render(List&lt;User&gt;) 方法，输入领域模型列表、输出 LogicalView；
 * 本模块中由 TwoStepViewDemo 调用，其产物分别交给 WebRenderer/PdfRenderer 两个渲染器消费。
 * <p>
 * 设计思路：把"领域数据 → 展示数据"的翻译集中在这一步，翻译规则（如日期格式、列名）只写一次；
 * 新增输出格式时复用现成的 LogicalView，绝不重写数据整理逻辑——这正是两步视图相对
 * "每个页面直接拼字符串"的收益所在。
 * <p>
 * 适用场景：数据整理规则复杂（多个日期格式、字段计算、国际化）而输出格式多样的系统；
 * 对照报表引擎（如 JasperReports）先构造数据源（Data Source）再由模板渲染的两段式流程。
 * <p>
 * 通俗理解：编辑部里的"采编人员"——把记者的零散素材（领域数据）整理成一份标点、日期、
 * 栏目名都统一好的定稿（逻辑视图），至于这份稿子排成报纸还是网页，他不管。
 */
public class FirstStageView {

    /** 日期统一格式：第一步规定"稿件"中日期的统一写法，第二步渲染器无需再关心日期格式 */
    private static final String DATE_PATTERN = "yyyy-MM-dd";

    /**
     * 第一步：把领域数据列表整理成逻辑视图（中间"稿件"）
     * 为什么列名用中文字符串：演示"数据与格式解耦"——列名只是数据的语义标签，
     * 渲染器按列名取数，网页版可以把它们翻译成表头标签，打印版可以翻译成文字栏。
     * 注意：SimpleDateFormat 不是线程安全的（多线程共用会出错），真实项目建议用
     * JDK 8 的 DateTimeFormatter（配合 LocalDate），本演示单线程使用故无碍。
     *
     * @param users 领域数据列表
     * @return 整理好的逻辑视图（结构化、已格式化、与输出格式无关）
     */
    public LogicalView render(List<User> users) {
        SimpleDateFormat dateFormat = new SimpleDateFormat(DATE_PATTERN);
        List<Map<String, String>> rows = new ArrayList<Map<String, String>>();
        for (User user : users) {
            // 用 LinkedHashMap 保证列顺序稳定，渲染器按此顺序输出
            Map<String, String> row = new LinkedHashMap<String, String>();
            row.put("编号", String.valueOf(user.getId()));
            row.put("姓名", user.getName());
            // 关键一步：日期在这里被统一格式化——渲染器拿到的永远是干净的字符串，不用各自处理 Date
            row.put("生日", dateFormat.format(user.getBirthday()));
            row.put("邮箱", user.getEmail());
            rows.add(row);
        }
        return new LogicalView("用户信息清单", rows);
    }
}
