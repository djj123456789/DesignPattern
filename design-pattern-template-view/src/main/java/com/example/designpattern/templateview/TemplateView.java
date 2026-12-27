package com.example.designpattern.templateview;

import java.util.Map;

/**
 * 【模板视图】(Template View,J2EE 模式)——模板视图(变体一:字符串替换):持有含占位符的模板,渲染时填数据。
 * <p>
 * 类结构:该模板视图扮演"模板视图 Template View"角色,
 *         持有模板字符串(含 ${name}/${amount} 占位符),对外提供 render(Map) 渲染方法。
 * <p>
 * 设计思路:模板与数据分离——模板只写结构与占位符,数据在渲染时才填进去;
 *         同一模板可反复渲染多份数据,改模板只需改模板字符串一处;
 *         变体一用 String.replace 逐个替换占位符,实现简单直观(页面少、占位符不多时够用)。
 * <p>
 * 适用场景:邮件模板、消息通知、代码生成器等"模板+数据"场景;
 *         对照 Thymeleaf/FreeMarker 模板引擎与 JSP EL 表达式(${...} 语法同源)。
 * <p>
 * 通俗理解:印好空格的汇款通知单——通知单(模板)先印好"收款人:____ 金额:____",
 *         营业员(render)按客户资料(数据)把空格填上,单据不用每笔重印。
 */
public class TemplateView {

    /** 模板字符串:占位符 ${name} 与 ${amount} 渲染时才被数据替换 */
    private final String template;

    /**
     * 构造模板视图:给定模板字符串。
     * @param template 含占位符的模板文本,如 "尊敬的${name}:您本期账单金额为 ${amount} 元"
     */
    public TemplateView(String template) {
        this.template = template;
    }

    /**
     * 渲染模板:遍历数据表,把模板中所有 ${键} 占位符替换为对应值,返回成品文本。
     * @param model 数据表(占位符键 → 数据值),如 name → 张三
     * @param String 数据表 Map 的键与值类型均为 String(占位符键名与替换文本都是字符串)
     * @return 替换占位符后的成品文本
     */
    public String render(Map<String, String> model) {
        String result = template;
        for (Map.Entry<String, String> entry : model.entrySet()) {
            result = result.replace("${" + entry.getKey() + "}", entry.getValue());
        }
        return result;
    }

    /**
     * 获取模板原文:供演示打印"模板与数据分离"的原始形态。
     * @return 含占位符的模板字符串
     */
    public String getTemplate() {
        return template;
    }
}
