package com.example.designpattern.viewhelper;

/**
 * 【视图助手】(View Helper,J2EE 模式)——视图助手:替视图完成数据准备与业务加工,返回可直接展示的内容。
 * <p>
 * 意图:把"为展示准备数据"的逻辑(计算、格式化、查询组装)从视图剥离,视图只负责显示。
 * 角色:视图助手(View Helper),视图助手三大角色之一。
 * 类结构:提供 prepareView(Student) 方法,对成绩算总分/平均分/等级并格式化为字符串;
 *         被 ViewHelperDemo 的 main 调用,输出交给被动视图 StudentView 渲染。
 * 设计思路:计算逻辑(总分、平均分、等级判断)全部集中在助手类里,视图不写任何 Java 逻辑;
 *         助手可以独立单元测试,视图改样式完全不影响助手,等级标准变更只改助手一处。
 * 适用场景:JSP 页面需要 Java 代码准备数据的场景——由助手/标签库代劳,JSP 只留展示标签。
 * JSP 对照:传统 JSP 中常把 <% 计算代码 %> 写在页面里;JSP+JSTL(标签库)的正确做法是
 *           把计算挪进 JavaBean/标签/助手,JSP 里只剩 <c:forEach> 等展示标签。
 * 模板引擎对照:Thymeleaf/FreeMarker 模板中,模板只写 ${...} 占位与展示结构,
 *              计算在模板外的 Controller/Service 里完成——思想与本助手一致。
 * <p>
 * 通俗理解:婚纱照修图师——顾客(视图)只负责把照片摆进相框(渲染),
 *         修图、调色、排版这些"看不见的活"全由修图师(助手)在幕后做好,
 *         相框里的照片已经是成品,不需要顾客再动手。
 */
public class StudentHelper {

    /**
     * 准备视图数据:对原始成绩做加工(总分/平均分/等级),返回格式化好的成绩单字符串。
     * 职责:承担全部业务加工逻辑,让视图可以"拿到什么就显示什么"。
     * @param student 原始学生数据(姓名+三科成绩)
     * @return 已格式化、可直接展示的成绩单文本(视图无需再做任何计算)
     */
    public String prepareView(Student student) {
        int[] scores = student.getScores();
        int total = scores[0] + scores[1] + scores[2];              // 加工 1:算总分
        double average = total / 3.0;                               // 加工 2:算平均分
        String grade = computeGrade(average);                       // 加工 3:按平均分定等级
        StringBuilder builder = new StringBuilder();                // 加工 4:拼接成展示文本
        builder.append("姓名:").append(student.getName())
                .append(" | 语文:").append(scores[0])
                .append(" 数学:").append(scores[1])
                .append(" 英语:").append(scores[2])
                .append(" | 总分:").append(total)
                .append(" 平均分:").append(String.format("%.1f", average))
                .append(" 等级:").append(grade);
        return builder.toString();
    }

    /**
     * 按平均分计算等级:优/良/及格/不及格。
     * 为什么私有:等级规则只服务于视图数据的准备,属于助手的内部加工细节,
     * 不对外暴露,规则变更(如 85 分才算优)只需改这一处。
     * @param average 平均分
     * @return 等级文字
     */
    private String computeGrade(double average) {
        if (average >= 90) {
            return "优";
        } else if (average >= 80) {
            return "良";
        } else if (average >= 60) {
            return "及格";
        }
        return "不及格";
    }
}
