package com.example.designpattern.saga;

/**
 * 【SAGA 模式】（Saga，架构类）——演示客户端：三步全成功与第三步失败自动补偿，并对比“无补偿的朴素调用”
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 SagaOrchestrator（编排器）、OrderStep/PaymentStep/InventoryStep（事务步骤）等模式角色组装起来跑一遍
 * 类结构：SagaDemo 扮演客户端：创建 SagaOrchestrator，分别组装“正常库存”与“注入失败库存”两条 SAGA 链条；
 *         场景三手工直连三个步骤（不走编排器）演示无补偿的后果（变体对比）。
 * 设计思路：演示按“成功 → 失败补偿 → 对比无补偿”组织——（1）三步全成功证明正常链路；
 *         （2）注入 InventoryStep(fail=true) 让第三步失败，亲眼看到前两步被逆序补偿（先退款、再取消订单）；
 *         （3）变体对比：手工按顺序调三个步骤且不做任何补偿，展示“钱扣了、单下了，库存却没扣成”的数据不一致，
 *         反衬 SAGA 补偿机制的价值。
 * 适用场景：教学演示，直观感受分布式环境下“没有全局事务时靠补偿保证最终一致”的思想。
 * 运行方式：java com.example.designpattern.saga.SagaDemo
 * 通俗理解：先看接力队顺顺当当把箱子搬完（全成功）；再看第三棒摔了，前两棒按本子逆序搬回（补偿）；
 *         最后看一支“不写本子”的队伍——有人摔了，前面的人早忘了搬过什么，箱子散在半路（数据不一致）。
 */
public class SagaDemo {

    /**
     * 程序入口：演示 SAGA 全成功链路、失败自动补偿链路，以及无补偿朴素调用的数据不一致
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== SAGA 模式（Saga）演示 ==========");
        System.out.println("核心思想：分布式环境没有全局事务，长事务拆成局部事务顺序执行，失败靠逆序补偿保证最终一致\n");

        // ---- 场景一：三步全成功 ----
        // 演示特征：SAGA 正常链路——下单、扣款、扣库存顺序执行、各自提交，全部成功则无需任何补偿
        System.out.println("【场景一】三步全成功：下单 → 扣款 → 扣库存，整个订单链路顺利走完...");
        SagaOrchestrator okSaga = new SagaOrchestrator();
        okSaga.addStep(new OrderStep());
        okSaga.addStep(new PaymentStep());
        okSaga.addStep(new InventoryStep(false)); // 库存正常：不注入失败
        okSaga.execute();

        // ---- 场景二：第三步失败，自动逆序补偿前两步 ----
        // 演示特征：扣库存失败后，编排器自动按逆序补偿（先退款、再取消订单）——已提交的前两步数据被改回去，
        //          系统回到一致状态（最终一致：允许过程中短暂不一致，但最终对齐）
        System.out.println("\n【场景二】第三步“扣库存”失败 → 自动逆序补偿前两步（先退款、再取消订单）...");
        SagaOrchestrator failSaga = new SagaOrchestrator();
        failSaga.addStep(new OrderStep());
        failSaga.addStep(new PaymentStep());
        failSaga.addStep(new InventoryStep(true)); // 注入失败：模拟库存不足
        failSaga.execute();

        // ---- 场景三：变体对比——无补偿的朴素顺序调用 ----
        // 演示特征：手工按顺序调三个步骤、失败后不补偿（没有编排器兜底）——钱扣了、单下了，库存却没扣成，
        //          三个服务的数据互相矛盾（数据不一致），这正是 SAGA 补偿机制要解决的问题
        System.out.println("\n【场景三】变体对比：无补偿的朴素顺序调用（没有编排器兜底）...");
        System.out.println("  [朴素调用] " + (new OrderStep().execute() ? "下单成功" : "下单失败"));
        System.out.println("  [朴素调用] " + (new PaymentStep().execute() ? "扣款成功" : "扣款失败"));
        boolean inventoryOk = new InventoryStep(true).execute();
        System.out.println("  [朴素调用] " + (inventoryOk ? "扣库存成功" : "扣库存失败"));
        System.out.println("  结果：订单已创建、钱已扣走，但库存没扣成，且没有任何补偿动作——");
        System.out.println("  三个服务的数据库互相矛盾（数据不一致）；对比场景二：同样的失败，SAGA 自动把前两步改回去了");

        System.out.println("\n==================================================");
        System.out.println("总结：没有全局事务（2PC 强一致）时，SAGA 用“局部事务 + 逆序补偿”保证最终一致——");
        System.out.println("    每一步先提交、失败了靠补偿改回去，不阻塞、性能好，是微服务订单支付库存链路的标准答案");
    }
}
