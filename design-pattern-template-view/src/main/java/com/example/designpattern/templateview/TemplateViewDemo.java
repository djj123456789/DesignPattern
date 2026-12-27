package com.example.designpattern.templateview;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 【模板视图】(Template View,J2EE 模式)模式演示:同一模板渲染不同数据,模板与数据分离。
 * <p>
 * 类结构:本演示类作为程序入口(客户端 Client 角色),创建 模板视图(TemplateView / SafeTemplateView)
 *         与 两份数据模型(User),按"模板+数据→成品"流程渲染。
 * <p>
 * 设计思路:先打印模板原文与数据模型,展示"模板只写占位符、数据另备"的分离形态;
 *         再用变体一(字符串替换)把同一模板渲染两次(两份数据);
 *         随后用变体二(正则替换)对比:缺键占位符原样保留、重复占位符全部替换;
 *         最后总结模板与数据分离的收益:美工与后端并行。
 * <p>
 * 适用场景:对照 Thymeleaf/FreeMarker 模板引擎、JSP EL 表达式(${...} 占位语法同源)。
 * <p>
 * 通俗理解:同一张汇款通知单,填张三是一封信、填李四是另一封信——单子(模板)不用重印,
 *         营业员(render)按客户资料(数据)填空即可;排版员(美工)改单子时也不用管客户是谁。
 * <p>
 * 运行方式:java com.example.designpattern.templateview.TemplateViewDemo
 */
public class TemplateViewDemo {

    /**
     * 程序入口:演示模板与数据分离及两种替换实现的对比。
     * @param args 命令行参数(本演示未使用)
     */
    public static void main(String[] args) {
        System.out.println("========== 模板视图（Template View）演示 ==========");

        // 1. 定义模板与数据
        //    演示特征:模板与数据分离——模板只留 ${name}/${amount} 占位符,
        //    数据另备两份,渲染时才合并(模板与数据分离,页面美工与后端开发并行)
        System.out.println("--- 1. 模板原文与数据模型(两者分离、互不相识) ---");
        String template = "尊敬的 ${name}:您本期账单金额为 ${amount} 元,请于月底前完成支付。";
        System.out.println("  [模板] " + template);
        User zhangsan = new User("张三", 1000);
        User lisi = new User("李四", 2000);
        System.out.println("  [数据] " + zhangsan);
        System.out.println("  [数据] " + lisi);

        // 2. 变体一:字符串替换渲染
        //    演示特征:同一模板渲染两份不同数据——模板复用,改模板只需改一处
        System.out.println("--- 2. 变体一:TemplateView(字符串替换)渲染两份数据 ---");
        TemplateView templateView = new TemplateView(template);
        Map<String, String> modelZhangsan = buildModel(zhangsan);
        System.out.println("  [渲染] " + templateView.render(modelZhangsan));
        Map<String, String> modelLisi = buildModel(lisi);
        System.out.println("  [渲染] " + templateView.render(modelLisi));

        // 3. 变体二:正则替换渲染
        //    演示特征:同一模板、第二种替换实现——正则一次扫描全部占位符;
        //    缺键占位符原样保留(不输出 null),重复占位符全部替换
        System.out.println("--- 3. 变体二:SafeTemplateView(正则替换)渲染对比 ---");
        SafeTemplateView safeTemplateView = new SafeTemplateView(template);
        System.out.println("  [渲染] " + safeTemplateView.render(modelZhangsan));

        // 4. 变体二的健壮性:数据缺键
        //    演示特征:model 里只有 name 没有 amount,${amount} 原样保留,
        //    而变体一的实现同样不会动未知占位符——两种实现殊途同归
        System.out.println("--- 4. 数据缺键时两种实现的输出对比 ---");
        Map<String, String> incompleteModel = new LinkedHashMap<String, String>();
        incompleteModel.put("name", "王五");
        System.out.println("  [变体一] " + templateView.render(incompleteModel));
        System.out.println("  [变体二] " + safeTemplateView.render(incompleteModel));

        // 5. 总结
        //    演示特征辨析:模板与数据分离——美工改模板(结构/样式)、后端备数据(业务),
        //    互不阻塞、并行开发;${...} 占位语法与 Thymeleaf/FreeMarker/JSP EL 同源
        System.out.println("--- 5. 总结:模板与数据分离的收益 ---");
        System.out.println("  1) 同一模板可渲染任意多份数据,模板复用度高;");
        System.out.println("  2) 页面美工与后端开发并行:美工改模板结构,后端只备数据;");
        System.out.println("  3) 框架对照:Thymeleaf/FreeMarker/JSP EL 的 ${...} 表达式与本演示占位符同源;");
        System.out.println("  4) 变体对照:简单场景用字符串替换,复杂场景用正则/成熟模板引擎。");

        System.out.println("==================================================");
    }

    /**
     * 把用户模型转成渲染数据表:占位符键(name/amount)对应模型字段。
     * @param user 用户数据模型
     * @return 渲染数据表,如 {name=张三, amount=1000}
     */
    private static Map<String, String> buildModel(User user) {
        Map<String, String> model = new LinkedHashMap<String, String>();
        model.put("name", user.getName());
        model.put("amount", String.valueOf(user.getAmount()));
        return model;
    }
}
