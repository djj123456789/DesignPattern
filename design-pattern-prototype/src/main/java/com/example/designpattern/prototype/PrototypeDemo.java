package com.example.designpattern.prototype;

/**
 * 【原型模式】（Prototype，创建型）——客户端演示：克隆周报模板后修改原对象，对比浅拷贝与深拷贝的差异。
 *
 * <p>意图：通过"修改原对象的 sections，观察克隆对象是否受影响"这一对照实验，
 * 直观展示原型模式两种克隆策略的语义差异。
 *
 * <p>类结构：本类扮演原型模式的客户端（Client）角色，只面向抽象原型 Prototype 编程，
 * 通过模板实例调用 cloneReport() 获得副本，不关心具体实现是 Report 还是 DeepReport；
 * Report 与 DeepReport 作为具体原型提供各自的克隆策略，
 * 并接收 main 中"修改原对象"的操作以暴露浅拷贝/深拷贝的行为差异；
 * PrototypeRegistry 作为原型注册表在演示四中登记模板、按 key 返回克隆。
 *
 * <p>设计思路：演示没有用 new 重复构造两份周报并逐字段复制，而是先造好"模板原型"，
 * 需要新对象时克隆一份即可——这正是原型模式的价值：复用已初始化好的状态，
 * 省去重复的构造与装配，且对"运行时才知道要复制哪种对象"的场景依然有效。
 * main 刻意安排了四段对照：第一段验证浅拷贝共享 List 导致"修改原对象、克隆对象也被看见"的缺陷；
 * 第二段验证深拷贝新建 List 后完全隔离；第三段总结按需选择的准则；
 * 第四段演示原型注册表——把模板按 key 登记后按 key 克隆，客户端与具体原型类解耦。
 *
 * <p>适用场景：克隆出的副本需要长期独立演化时用深拷贝；模板只读、副本不修改共享字段时用浅拷贝。
 *
 * <p>通俗理解：复印机对比实验——同一份文件分别用"省纸模式"（浅拷贝）
 * 和"全印模式"（深拷贝）各复印一份，再往原件里加一页，观察哪份复印件跟着变：
 * 原件不动、按原件快速复制出新文件，但省纸模式的复印件与原件共用正文，
 * 原件加页复印件也跟着变；全印模式的复印件则完全不受影响。
 * 运行方式：java com.example.designpattern.prototype.PrototypeDemo
 */
public class PrototypeDemo {

    /**
     * 程序入口：依次演示浅拷贝、深拷贝与原型注册表，最后给出按需选择的建议。
     * 两段拷贝演示采用完全相同的操作序列——"先克隆，再修改原对象，最后观察克隆对象"，
     * 通过同一操作得到的不同结果，直观对比两种拷贝策略的语义差异；
     * 注册表演示则展示"按 key 登记模板、按 key 克隆"如何让客户端摆脱对具体类的依赖。
     *
     * @param args 命令行参数（本演示未使用）
     */
    public static void main(String[] args) {
        // 开场横幅：界定演示范围，接下来的两段实验都用"修改原对象"这一动作来检验拷贝深度
        System.out.println("========== 原型模式（Prototype）演示 ==========");

        // 演示一：浅拷贝——克隆后与模板共享同一个 sections 列表
        // 步骤1：先构造一个"原型/模板"，原型模式的起点就是预先准备好可复制的样本
        Report template = new Report("2026 年第 33 周周报");
        template.addSection("完成原型模式模块开发");
        template.addSection("编写单元测试");

        // 步骤2：调用模板的 cloneReport() 克隆出副本——不 new、不逐字段装配，直接复用模板已初始化好的状态
        Report shallowCopy = (Report) template.cloneReport();
        // 步骤3：修改原对象（克隆对象保持不动），验证浅拷贝的缺陷——共享同一 List，副本被"波及"
        template.addSection("追加：性能优化");            // 修改原对象：浅拷贝下克隆对象共享同一 List，此改动会被克隆对象"看见"
        System.out.println("浅拷贝：修改原对象后，克隆对象 sections = " + shallowCopy.getSections());
        System.out.println("（克隆对象与模板共享 List 引用，原对象新增内容被'看见'）");

        // 演示二：深拷贝——克隆时连可变字段一起复制，克隆后完全独立
        // 步骤4：构造深拷贝的"原型/模板"，初始内容与演示一保持一致，保证对比公平
        DeepReport deepTemplate = new DeepReport("2026 年第 33 周周报");
        deepTemplate.addSection("完成原型模式模块开发");

        // 步骤5：同样通过克隆创建副本，但深拷贝内部为 sections 新建了 List 并逐项复制
        DeepReport deepCopy = (DeepReport) deepTemplate.cloneReport();
        // 步骤6：执行与演示一完全相同的"修改原对象"操作，验证深拷贝的隔离性——副本不受影响
        deepTemplate.addSection("追加：性能优化");          // 修改原对象：深拷贝下各自持有 List，此改动不会波及克隆对象
        System.out.println("深拷贝：修改原对象后，克隆对象 sections = " + deepCopy.getSections());
        System.out.println("（深拷贝新建 List 复制内容，克隆对象不受原对象修改影响）");

        // 演示三：小结——浅拷贝省内存但共享引用（副本会被波及），深拷贝独立但成本更高（多占内存与复制时间）
        System.out.println("按需选择：可变字段多/常被修改 → 用深拷贝；只读模板 → 浅拷贝即可。");

        // 演示四：原型注册表——先登记模板、再按 key 克隆，客户端与具体原型类解耦
        // 步骤7：把演示一、演示二中的两个模板登记进注册表——模板集中管理，之后只凭 key 取克隆
        PrototypeRegistry registry = new PrototypeRegistry();
        registry.register("周报模板", template);
        registry.register("深拷贝周报模板", deepTemplate);
        System.out.println("注册表已登记模板数：" + registry.getRegisteredCount());

        // 步骤8：按 key 克隆两次——演示特征：注册表每次现克隆新副本，同一 key 两次克隆内容相同但身份不同（== 为 false）
        Report clonedByKey = (Report) registry.getClone("周报模板");
        Report clonedAgainByKey = (Report) registry.getClone("周报模板");
        System.out.println("按 key 克隆两次：是同一个对象？" + (clonedByKey == clonedAgainByKey)
                + "（标题：" + clonedByKey.getTitle() + "）");

        // 步骤9：按 key 克隆深拷贝模板并修改副本——演示特征：注册表返回的是新副本，改副本不会污染登记在册的模板
        DeepReport deepClonedByKey = (DeepReport) registry.getClone("深拷贝周报模板");
        deepClonedByKey.addSection("副本自己追加的内容");        // 修改克隆出的副本：模板在注册表里安然无恙
        System.out.println("按 key 克隆深拷贝模板后，模板 sections = " + deepTemplate.getSections());
        System.out.println("（注册表每次现克隆新副本，改副本不会污染登记的模板）");

        // 收尾横幅：演示结束
        System.out.println("==================================================");
    }
}
