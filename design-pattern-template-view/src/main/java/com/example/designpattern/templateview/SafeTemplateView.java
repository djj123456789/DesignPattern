package com.example.designpattern.templateview;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 【模板视图】(Template View,J2EE 模式)——模板视图(变体二:正则替换):更健壮的占位符替换实现。
 * <p>
 * 类结构:该模板视图扮演"模板视图 Template View"角色的第二种实现变体,
 *         与 TemplateView 目标相同(模板+数据→成品文本)、实现不同(正则匹配替换)。
 * <p>
 * 设计思路:变体二用正则表达式一次扫描模板中所有 ${键} 占位符:
 *         数据表里没有的键,占位符原样保留(不渲染成 null);
 *         同一占位符出现多次也全部替换;
 *         与变体一的简单 replace 对比:实现更健壮,代价是代码稍复杂(适合占位符多、模板长的场景)。
 * <p>
 * 适用场景:模板较复杂、需要区分"未提供数据"与"数据为空"的渲染场景;
 *         对照 FreeMarker 的 ${missingKey} 默认留空/占位、Thymeleaf 的表达式解析器行为。
 * <p>
 * 通俗理解:升级版营业员——不但会填空格,还会检查"客户没提供的信息"就保留空格不瞎填,
 *         一份单据里同名空格出现几次都能一一填上。
 */
public class SafeTemplateView {

    /** 占位符正则:匹配 ${字母/数字/下划线} 形态的占位符 */
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\$\\{(\\w+)\\}");

    /** 模板字符串:占位符渲染时才被数据替换 */
    private final String template;

    /**
     * 构造模板视图(变体二):给定模板字符串。
     * @param template 含占位符的模板文本
     */
    public SafeTemplateView(String template) {
        this.template = template;
    }

    /**
     * 渲染模板:用正则一次性扫描所有 ${键} 占位符并替换;
     * 数据表缺键时占位符原样保留,重复出现的占位符全部替换。
     * @param model 数据表(占位符键 → 数据值)
     * @param String 数据表 Map 的键与值类型均为 String(占位符键名与替换文本都是字符串)
     * @return 替换占位符后的成品文本
     */
    public String render(Map<String, String> model) {
        Matcher matcher = PLACEHOLDER_PATTERN.matcher(template);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String key = matcher.group(1);
            String value = model.get(key);
            // 数据表里没有该键:原样保留占位符(而不是替换成 null),避免成品出现 "null" 字样
            String replacement = (value == null) ? matcher.group(0) : value;
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);
        return result.toString();
    }
}
