package com.example.designpattern.viewhelper;

/**
 * 【视图助手】(View Helper,J2EE 模式)模式演示:助手准备数据→被动视图渲染,两步走。
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 Student（数据模型）、StudentHelper（视图助手）
 *         与 StudentView（被动视图）等模式角色组装起来跑一遍。
 * <p>
 * 演示场景:成绩单展示——原始成绩先经助手加工成成品,视图只负责摆出来。
 * 类结构:本类为演示入口(客户端 Client),协作对象为 Student(数据模型)、
 *         StudentHelper(视图助手)、StudentView(被动视图)。
 * 设计思路:用两位学生(高分/低分)演示等级计算(优/不及格)的加工效果;
 *         再以"视图自己算分"的反例对比,凸显助手把业务逻辑从视图剥离的价值。
 * 适用场景:对照 JSP+JSTL、Thymeleaf/FreeMarker 模板中"模板只展示、数据提前备好"的写法。
 * 通俗理解:相框装照片——照片先由修图师修好(助手准备),相框只负责摆出来(视图渲染),
 *         而不是让相框自己冲印修图。
 * 运行方式:java com.example.designpattern.viewhelper.ViewHelperDemo
 */
public class ViewHelperDemo {

    /**
     * 程序入口:演示"助手准备→视图渲染"两步流程及反例对比。
     * @param args 命令行参数(本演示未使用)
     */
    public static void main(String[] args) {
        System.out.println("========== 视图助手（View Helper）演示 ==========");

        // 1. 创建数据模型:原始数据(姓名+三科成绩),不含任何加工结果
        //    演示特征:模型只装数据——总分/平均分/等级此刻还不存在,后面全部由助手算出
        Student zhangsan = new Student("张三", 95, 92, 90);
        Student lisi = new Student("李四", 55, 60, 48);
        System.out.println("--- 1. 原始数据模型 ---");
        System.out.println("  " + zhangsan);
        System.out.println("  " + lisi);

        // 2. 助手准备数据
        //    演示特征:总分/平均分/等级的计算全部发生在助手里,视图拿到手的就是成品文本;
        //    两位学生分数一高一低,覆盖等级规则的"优"与"不及格"分支
        System.out.println("--- 2. 视图助手准备数据 ---");
        StudentHelper helper = new StudentHelper();
        String zhangsanView = helper.prepareView(zhangsan);
        String lisiView = helper.prepareView(lisi);
        System.out.println("  [助手] 已为两位学生加工好展示数据");

        // 3. 被动视图渲染
        //    演示特征:视图只做显示,拿到什么就渲染什么,不写任何 Java 业务逻辑
        //    (不自己算总分、不自己判断等级)
        System.out.println("--- 3. 被动视图渲染 ---");
        StudentView view = new StudentView();
        view.render(zhangsanView);
        view.render(lisiView);

        // 4. 反例对比:如果视图自己加工数据(把算分逻辑写进页面),业务规则就散落在视图里,
        //    换一个页面就要复制一遍算法,改规则要改所有页面——这正是视图助手要解决的问题
        System.out.println("--- 4. 反例:视图里混入业务逻辑会怎样 ---");
        System.out.println("  若把 算总分/平均分/等级 的代码直接写进 JSP 页面:");
        System.out.println("  1) 每个展示页面都要复制一遍计算代码,重复且易漏改;");
        System.out.println("  2) 等级标准变更(如 85 分才算优)要翻遍所有页面逐处修改;");
        System.out.println("  3) 页面里 <% Java 代码 %> 与 HTML 混杂,可读性、可测试性都差。");

        // 5. 正例收益总结
        //    演示特征辨析:助手把加工集中到一处,视图只负责显示;
        //    对应 JSP+JSTL(JSP 只留展示标签)与 Thymeleaf/FreeMarker 模板思想
        System.out.println("--- 5. 视图助手的收益 ---");
        System.out.println("  1) 业务逻辑集中在助手,可独立测试、一处修改处处生效;");
        System.out.println("  2) 视图退化为纯展示,改样式不影响计算,改计算不牵连样式;");
        System.out.println("  3) 对应 Thymeleaf/FreeMarker 模板思想:模板只写展示结构,数据提前备好。");

        System.out.println("==================================================");
    }
}
