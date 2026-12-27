package com.example.designpattern.layers;

/**
 * 【分层架构模式】（Layers，架构类）——演示客户端：请求按 表现层 → 业务层 → 数据层 逐层传递，
 * 并对比"严格三层"与"跳层两层"两种组织方式
 * <p>
 * 意图：把系统按职责纵向切成若干层，每层只依赖紧邻的下一层（不允许跨层调用），
 *      让职责清晰、各层可独立替换，是绝大多数企业应用的基础骨架。
 * 角色：客户端（Client）——站在表现层之外的调用方，只能看到表现层。
 * 类结构：自下而上装配三层（数据层 → 业务层 → 表现层），随后只跟表现层打交道；
 *         通过日志观察请求如何沿"表现 → 业务 → 数据"的路径逐层传递。
 * 设计思路：演示两个变体——变体一：严格三层（每层只依赖下一层，业务规则有安身之处）；
 *         变体二：跳层两层反例（表现层直连数据层，业务规则无处安放、只能散落调用方），
 *         通过对比凸显分层架构的价值。
 * 适用场景：几乎一切企业应用——Web 应用、桌面应用、微服务内部结构。
 * 通俗理解：写字楼分层——客户（表现层）只找业务层，业务层只找数据层，不允许跨层乱串；
 *         就像办业务必须前台 → 业务部门 → 档案室按顺序走，不能直接闯进档案室。
 * 运行方式：java com.example.designpattern.layers.LayersDemo
 */
public class LayersDemo {

    /**
     * 程序入口：演示分层架构——严格三层逐层传递请求，并对比跳层两层反例
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 分层架构模式（Layers）演示 ==========");

        // 1. 自下而上装配三层：数据层 → 业务层 → 表现层
        //    演示特征：上层持有下一层的引用，注入方向固定，依赖只向下不向上
        DataAccessLayer dataLayer = new DataAccessLayer();
        BusinessLayer businessLayer = new BusinessLayer(dataLayer);
        PresentationLayer presentationLayer = new PresentationLayer(businessLayer);
        System.out.println("1. 三层装配完成：表现层 → 业务层 → 数据层\n");

        // 2. 存款请求：表现层收到请求 → 业务层校验编排 → 数据层存取
        //    演示特征：请求严格按"表现 → 业务 → 数据"逐层传递，每一层只跟自己的下一层说话
        System.out.println("--- 变体一：严格三层（请求逐层传递，每层各司其职）---");
        presentationLayer.handleDeposit("张三", 200.0);
        System.out.println();

        // 3. 查询请求：同样沿三层路径传递——表现层只做转述，业务层转发，数据层查库
        //    演示特征：无论请求简单还是复杂，路径一致，不因请求简单就允许跨层
        presentationLayer.handleQuery("张三");
        System.out.println();

        // 4. 非法请求（负数存款）：业务层按业务规则拦截，请求到不了数据层
        //    演示特征：业务规则住在业务层，数据层永远不会收到非法数据——这就是分层的价值之一
        System.out.println("--- 业务规则拦截：非法请求到不了数据层 ---");
        presentationLayer.handleDeposit("张三", -100.0);
        System.out.println();

        // 5. 变体二（反例）：跳层两层——表现层直连数据层，业务规则无处安放
        //    演示特征：没有业务层时，"表现层"不得不直接操作数据层（跨层乱串），
        //    业务规则只能散落在调用方；此处只能不校验直接写库，和上面被拦截形成鲜明对比
        System.out.println("--- 变体二（反例）：跳层两层——绕过业务层直接碰数据层 ---");
        System.out.println("  [两层调用方] 直接调数据层写库（负数金额无人拦截，脏数据入库）");
        dataLayer.saveBalance("张三", -100.0);
        System.out.println("  [两层调用方] 直接调数据层查库：" + dataLayer.findBalance("张三") + " 元（余额已被脏数据污染）");

        System.out.println("==================================================");
        System.out.println("要点：严格分层——每层只依赖下一层，职责清晰、可替换，业务规则不散落");
    }
}
