package com.example.designpattern.businessobject;

/**
 * 【业务对象】(Business Object,J2EE 模式)模式演示:数据+行为 的账户对象,与纯数据 DTO 对比。
 * <p>
 * 类结构:本演示类作为程序入口(客户端 Client 角色),创建 Account(业务对象)与 AccountDTO(传输对象)各若干,
 *         分别演示"规则内嵌"与"数据袋子"两种形态。
 * <p>
 * 设计思路:先演示业务对象的 存钱/取钱/转账 三种行为及其规则拦截(金额为正、余额足够);
 *         再演示 DTO 对非法写入来者不拒的对比,凸显业务对象"防止贫血模型"的价值。
 * <p>
 * 适用场景:对照 DDD 充血模型(Account)与贫血模型(AccountDTO)之争;
 *         实际项目中 DTO 用于跨层传输,业务对象负责领域规则,两者可搭配使用。
 * <p>
 * 通俗理解:活人管钱包 vs 纸袋装钞票——活人(业务对象)守规矩、拦得住坏动作;
 *         纸袋(DTO)只会装,谁伸手都能掏能塞,防线得靠袋子外面的人守着。
 * <p>
 * 运行方式:java com.example.designpattern.businessobject.BusinessObjectDemo
 */
public class BusinessObjectDemo {

    /**
     * 程序入口:演示业务对象的规则内嵌行为与 DTO 的无防线对比。
     * @param args 命令行参数(本演示未使用)
     */
    public static void main(String[] args) {
        System.out.println("========== 业务对象（Business Object）演示 ==========");

        // 1. 创建业务对象
        //    演示特征:业务对象=数据(账户名/余额)+行为(存钱/取钱/转账),规则随对象走
        System.out.println("--- 1. 创建业务对象(数据+行为) ---");
        Account zhangsan = new Account("张三", 1000);
        Account lisi = new Account("李四", 500);
        System.out.println("  " + zhangsan);
        System.out.println("  " + lisi);

        // 2. 存钱:合法与非法
        //    演示特征:规则内嵌在对象里——存 500 成功,存 -100 被对象自己的规则拦截,
        //    外部调用方无法绕过规则把余额写坏
        System.out.println("--- 2. 存钱(规则:金额必须为正) ---");
        zhangsan.deposit(500);
        zhangsan.deposit(-100);

        // 3. 取钱:合法与非法
        //    演示特征:规则内嵌——取 300 成功,取 3000 因余额不足被拒,
        //    "余额不足拒绝"这条规则只存在于 Account 一处
        System.out.println("--- 3. 取钱(规则:余额不足拒绝) ---");
        zhangsan.withdraw(3000);
        zhangsan.withdraw(300);

        // 4. 转账:规则校验 + 双方余额联动
        //    演示特征:转账规则(目标存在/金额为正/余额足够)全部内嵌在 Account.transfer 里,
        //    一次调用完成 扣转出方+加收款方 两步,外部无法插手中间过程
        System.out.println("--- 4. 转账(规则:目标存在/金额为正/余额足够) ---");
        zhangsan.transfer(null, 100);      // 目标不存在:拦截
        zhangsan.transfer(lisi, -50);      // 金额为负:拦截
        zhangsan.transfer(lisi, 400);      // 合法转账:张三扣 400,李四加 400
        System.out.println("  " + zhangsan);
        System.out.println("  " + lisi);

        // 5. DTO 对比:数据袋子无防线
        //    演示特征:DTO 只有 getter/setter、没有任何行为与规则,
        //    余额直接写 -9999 也畅通无阻——贫血模型(数据与行为分离)的典型风险
        System.out.println("--- 5. 对比:AccountDTO 只是数据袋子 ---");
        AccountDTO dto = new AccountDTO();
        dto.setAccountName("王五");
        dto.setBalance(-9999);
        System.out.println("  " + dto);
        System.out.println("  注意:余额被直接写成了 -9999,DTO 没有任何规则拦截!");
        System.out.println("  规则只能靠外部的服务类来守,而外部服务类可以被绕过或忘记调用。");

        // 6. 总结
        //    演示特征辨析:业务对象=数据+行为,规则内嵌防篡改(充血模型,DDD 推荐);
        //    DTO=纯数据袋子,适合跨层传输但无防线(贫血模型),两者定位不同、可搭配使用
        System.out.println("--- 6. 总结:充血模型 vs 贫血模型 ---");
        System.out.println("  业务对象(充血):数据与规则同体,修改只能走规则校验,数据恒有效;");
        System.out.println("  传输对象(贫血):纯数据载体,轻便灵活,但规则外置、数据可能被写坏;");
        System.out.println("  实际项目:DTO 负责跨层搬数据,业务对象/实体负责守规则,各司其职。");

        System.out.println("==================================================");
    }
}
