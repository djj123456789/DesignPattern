package com.example.designpattern.anticorruptionlayer;

/**
 * 【防腐层模式】(Anti-Corruption Layer，DDD 架构类)——演示客户端：遗留脏数据经防腐层翻译成干净模型，领域服务零污染
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 LegacySystem（遗留系统）、AclTranslator（防腐层）、Customer（领域模型）、DomainService（领域服务）等模式角色组装起来跑一遍
 * <p>
 * 演示场景：海关边检——外部货物（遗留系统数据）一律在海关（防腐层）检查翻译成境内标准，
 *         不让外部"土话"污染境内。
 * 类结构：本类为演示入口（编排者），先看遗留系统吐出的两条脏数据，再让防腐层
 *         分别翻译两种不同脏法（变体一井号格式、变体二竖线格式），
 *         最后由领域服务消费干净对象，证明"外部怎么乱，领域都不沾土话"。
 * 设计思路：两条脏数据刻意设计成完全不同的脏法（分隔符、日期格式、性别土话、城市缩写
 *         各不相同），凸显防腐层"翻译 + 校验 + 隔离"三道工序缺一不可。
 * 适用场景：教学演示，直观展示 DDD 限界上下文之间防腐层的落地形态。
 * 运行方式：java com.example.designpattern.anticorruptionlayer.AntiCorruptionLayerDemo
 * 通俗理解：看一次海关通关——两箱包装五花八门的海外货（两条脏数据），
 *         海关（防腐层）逐箱查验翻译成境内标准货，收货商家（领域服务）只签标准货。
 */
public class AntiCorruptionLayerDemo {

    /**
     * 程序入口：演示脏数据 -> 防腐层翻译 -> 领域服务使用干净模型的完整链路
     *
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 防腐层模式（Anti-Corruption Layer）演示 ==========");
        System.out.println("场景：海关边检——外部货物（遗留系统数据）一律在海关（防腐层）检查翻译成境内标准\n");

        // 1. 遗留系统吐出脏数据：格式混乱、字段土话
        //    演示特征：外部系统的"土话"（沪、f、#分隔、中文日期）原样摆出来，这就是要防的"腐蚀源"
        System.out.println("--- 遗留系统（外部）产出的脏数据 ---");
        LegacySystem legacySystem = new LegacySystem();
        String dirtyData1 = legacySystem.findLegacyCustomer("1001");
        String dirtyData2 = legacySystem.findLegacyCustomer("1002");
        System.out.println("  脏数据一（井号分隔、手机带杠、日期斜杠、城市土话\"沪\"）：" + dirtyData1);
        System.out.println("  脏数据二（竖线分隔、性别土话\"f\"、日期中文、城市土话\"浙\"）：" + dirtyData2);
        System.out.println("  风险：新系统若直接消费这些数据，领域代码里将满是土话翻译，被彻底污染\n");

        // 2. 防腐层准备就绪（唯一翻译通道）
        System.out.println("--- 防腐层（海关）就绪 ---");
        AclTranslator acl = new AclTranslator();

        // 3. 变体一：翻译井号格式脏数据
        //    演示特征：手机去杠、斜杠日期转 LocalDate、城市土话"沪"翻译成"上海"——翻译 + 标准化
        System.out.println("\n--- 变体一：翻译井号格式脏数据 ---");
        Customer customer1 = acl.translate(dirtyData1);

        // 4. 变体二：翻译竖线格式脏数据（另一种脏法）
        //    演示特征：性别土话"f"翻译成"女"、中文日期转 LocalDate、城市土话"浙"翻译成"浙江"——
        //    外部格式再乱，防腐层内统一拦截翻译，输出始终是同一副干净样子
        System.out.println("\n--- 变体二：翻译竖线格式脏数据（另一种脏法） ---");
        Customer customer2 = acl.translate(dirtyData2);

        // 5. 领域服务只消费干净对象
        //    演示特征：领域服务的方法签名只认 Customer，两条不同脏法的数据翻译后一视同仁，
        //    领域代码零土话、零脏格式处理——防腐层隔离外部系统，外部变化不影响领域模型
        System.out.println("\n--- 领域服务（新系统）只消费干净模型 ---");
        DomainService domainService = new DomainService();
        domainService.onboardCustomer(customer1);
        domainService.onboardCustomer(customer2);

        // 6. 隔离性讲解：遗留系统哪天把分隔符从 # 改成 ;，只需改防腐层一处
        //    演示特征：领域模型 Customer 与领域服务 DomainService 一行不动——
        //    外部变化被防腐层这堵墙挡得死死的
        System.out.println("\n--- 对照讲解：防腐层的隔离价值 ---");
        System.out.println("  遗留系统改格式（如 # 改成 ;）=> 只改 AclTranslator 一处，领域服务零感知");
        System.out.println("  防腐层 vs 适配器：适配器强调接口形状转换（把 A 接口适配成 B 接口），");
        System.out.println("                   防腐层强调隔离与翻译（把外部土话翻译成领域语言并挡住外部变化）");
        System.out.println("  业界对照：DDD 限界上下文之间的防腐层、微服务对接遗留 CRM/ERP 的转换网关");

        System.out.println("\n==================================================");
    }
}
