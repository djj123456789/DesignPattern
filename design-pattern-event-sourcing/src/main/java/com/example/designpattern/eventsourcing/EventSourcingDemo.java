package com.example.designpattern.eventsourcing;

/**
 * 【事件溯源模式】（Event Sourcing，架构模式）模式演示：
 * 存 3 笔取 1 笔，余额完全由流水重放得出；删掉账户对象后，
 * 用"全量重放"与"快照 + 增量重放"两种变体重建账户，得到完全相同的余额。
 * <p>
 * 职责：作为程序入口，演示事件溯源"只存事实（事件）、状态可重放、可审计可回溯"的完整机制。
 * <p>
 * 角色：客户端（Client）——扮演柜员/业务系统，往事件库追加事件并让账户应用。
 * <p>
 * 类结构：本类先建事件库与账户演示"存 3 笔取 1 笔"主流程，
 * 再用两种静态重建方法对比"全量重放 / 快照 + 增量重放"两种重建变体，
 * 通过余额完全一致证明"余额 = 流水重放结果"。
 * <p>
 * 设计思路：演示遵循"业务动作 → 事件 → 状态"三步走——
 * 每个动作先 append 进事件库（事实落账）、再 apply 到账户（推导状态）；
 * 重建环节故意"扔掉"原账户对象，只用事件库重放，直观展示状态不依赖任何存储、随时可再生。
 * <p>
 * 适用场景：理解银行核心系统流水账、Axon Framework、CQRS 读写分离的入门演示。
 * <p>
 * 通俗理解：银行存折打了四行流水——余额从来没被"存"起来，每次都是现加出来的；
 * 就算存折（账户对象）烧了，凭流水账本重抄一遍，余额分毫不差。
 * <p>
 * 运行方式：java com.example.designpattern.eventsourcing.EventSourcingDemo
 */
public class EventSourcingDemo {

    /**
     * 程序入口：演示事件追加、余额推导、流水审计、两种重建变体
     * @param args 命令行参数（本演示未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 事件溯源（Event Sourcing）演示 ==========");

        // 1. 建事件库与账户：演示"系统不存余额"——账户余额从 0 开始，全靠事件推出来
        System.out.println("[1. 创建事件库与账户]");
        EventStore eventStore = new EventStore();
        Account account = new Account("ACC-10086");
        System.out.println("  账户 ACC-10086 初始余额 0 元，事件库为空");

        // 2. 存款 100：演示"业务动作先变成事件，再应用事件改状态"——事件追加进库，余额由应用事件得出
        System.out.println("[2. 存款 100 元]");
        AccountEvent deposit1 = AccountEvent.deposit(100);
        eventStore.append(deposit1);
        account.apply(deposit1);

        // 3. 存款 50：余额 150
        System.out.println("[3. 存款 50 元]");
        AccountEvent deposit2 = AccountEvent.deposit(50);
        eventStore.append(deposit2);
        account.apply(deposit2);

        // 4. 存款 200：余额 350
        System.out.println("[4. 存款 200 元]");
        AccountEvent deposit3 = AccountEvent.deposit(200);
        eventStore.append(deposit3);
        account.apply(deposit3);

        // 5. 取款 80：演示"取款也是一条事件"——账本只追加不修改，余额变化全部体现在流水里
        System.out.println("[5. 取款 80 元]");
        AccountEvent withdraw1 = AccountEvent.withdraw(80);
        eventStore.append(withdraw1);
        account.apply(withdraw1);

        // 6. 尝试超额取款：演示"业务校验在事件产生之前"——非法动作不产生事件，事件流保持干净
        System.out.println("[6. 尝试取款 1000 元（超额，应被拒绝）]");
        try {
            account.apply(AccountEvent.withdraw(1000));
        } catch (IllegalArgumentException e) {
            System.out.println("  拒绝：" + e.getMessage());
        }

        // 7. 打印全部流水：演示"事件是唯一事实源"——每一笔都有据可查，天然可审计
        System.out.println("[7. 查看事件库全部流水（共 " + eventStore.count() + " 条）]");
        for (AccountEvent event : eventStore.replay()) {
            System.out.println("  " + event);
        }
        System.out.println("  当前账户余额：" + account.getCurrentBalance() + " 元（这是重放流水的计算结果，并非存储值）");

        // 8. 重建账户（变体一：全量重放）：演示"状态可回放"——对象没了也没关系，流水重放一遍余额复原
        System.out.println("[8. 重建账户（变体一：全量重放）]");
        Account rebuilt = Account.rebuildFromEvents("ACC-10086", eventStore.replay());
        System.out.println("  重建后余额：" + rebuilt.getCurrentBalance() + " 元，与原账户一致？"
                + (rebuilt.getCurrentBalance() == account.getCurrentBalance()));

        // 9. 重建账户（变体二：快照 + 增量重放）：演示"快照优化"——从第 3 条事件后的快照起步，只重放快照之后的事件
        System.out.println("[9. 重建账户（变体二：快照 + 增量重放）]");
        // 在第 3 条事件（存款 200）应用后打快照：余额 350、已重放 3 条（生产环境中快照由系统定期自动生成）
        AccountSnapshot snapshot = new AccountSnapshot(350.0, 3);
        Account rebuiltBySnapshot = Account.rebuildFromSnapshot("ACC-10086", eventStore.replay(), snapshot);
        System.out.println("  重建后余额：" + rebuiltBySnapshot.getCurrentBalance() + " 元，两种重建方式结果一致？"
                + (rebuiltBySnapshot.getCurrentBalance() == rebuilt.getCurrentBalance()));

        // 10. 小结：事件为事实源、状态可回放、可审计可回溯，常与 CQRS 搭配
        System.out.println("[10. 小结]");
        System.out.println("  事件溯源 = 只存事实（事件流水），状态（余额）随时重放得出：可审计、可回溯、可修复；");
        System.out.println("  生产环境常与 CQRS（读写分离）搭配：写侧追加事件，读侧维护专门为查询优化的“余额投影”，与事件溯源天然互补。");

        System.out.println("==================================================");
    }
}
