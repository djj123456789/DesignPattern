package com.example.designpattern.viewhelper;

/**
 * 【视图助手】(View Helper,J2EE 模式)——被动视图:只负责渲染助手准备好的数据,自身不含任何业务逻辑。
 * <p>
 * 意图:视图退化为"被动显示"(被动:数据递到手上,只做显示,不做加工),
 *      彻底消除"页面里混着 Java 业务代码"的老问题。
 * 角色:视图(View),视图助手三大角色之一。
 * 类结构:仅提供 render(String) 一个方法,把助手准备好的字符串原样展示;
 *         被 ViewHelperDemo 的 main 调用。
 * 设计思路:视图内不写 Java 逻辑(注意:连总分平均分都不算,只摆现成文本),
 *         改样式/换模板不影响业务计算,计算逻辑的修改也不牵连视图。
 * 适用场景:成绩单、详情页、报表页等纯展示页面。
 * 模板对照:JSP+JSTL 中 JSP 只负责展示;Thymeleaf/FreeMarker 模板只写展示结构,
 *           业务数据在进入模板前就已由助手/服务层准备好。
 * <p>
 * 通俗理解:相框——相框(视图)里放什么照片不是相框自己冲印的,
 *         它只负责把修图师(助手)递来的成品照片装裱展示。
 */
public class StudentView {

    /**
     * 渲染成绩单:把助手准备好的数据直接输出,不做任何计算与加工。
     * 为什么不做加工:视图一旦掺入计算逻辑(如自己算总分),业务规则就散落到页面里,
     * 重复且难维护;渲染只"照单展示",才能做到改规则只改助手、改样式只改视图。
     * @param preparedData 视图助手加工好的展示数据
     */
    public void render(String preparedData) {
        System.out.println("  [视图] 成绩单展示区(视图只做显示,不做任何计算)");
        System.out.println("  " + preparedData);
    }
}
