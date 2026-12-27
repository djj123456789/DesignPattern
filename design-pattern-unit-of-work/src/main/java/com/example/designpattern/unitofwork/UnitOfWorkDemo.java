package com.example.designpattern.unitofwork;

/**
 * 【工作单元模式】（Unit of Work，架构/持久层常用模式）模式演示：
 * 第一轮登记一批合法改动并统一提交成功；第二轮混入非法数据，提交失败整体回滚；
 * 第三轮演示主动调用回滚（后悔药）。
 * <p>
 * 职责：作为程序入口，演示工作单元模式"先登记、统一提交、任一失败整体回滚"的完整机制。
 * <p>
 * 角色：客户端（Client）——本演示类扮演发起业务改动并调用工作单元的业务层角色。
 * <p>
 * 类结构：本类先初始化模拟数据库，再经 UnitOfWork 完成"读 → 改 → 登记 → 提交/回滚"；
 * 通过对比"提交前后数据库内容"，
 * 直观展示工作单元"先登记、后统一提交、失败整体回滚"三大特性。
 * <p>
 * 设计思路：第一轮演示"新增 + 修改 + 删除"三种登记在提交时一次性落库；
 * 第二轮故意混入一个非法实体（姓名为空），展示"任一失败整体回滚"——
 * 同一批里其它合法改动也一并作废，数据库保持原样，模拟事务的原子性；
 * 第三轮演示提交前可随时主动回滚，已登记的改动全部作废。
 * <p>
 * 适用场景：理解 JPA EntityManager、MyBatis SqlSession、数据库事务提交/回滚机制的入门演示。
 * <p>
 * 通俗理解：三轮点餐体验——第一轮点的菜全部能做，记菜员整单交给后厨（提交成功）；
 * 第二轮混进一道做不了的菜（非法数据），整张单子作废（回滚），后厨一道菜都没做；
 * 第三轮点完又反悔，说"算了都不要了"（主动回滚），后厨同样一道菜都没做。
 * <p>
 * 运行方式：java com.example.designpattern.unitofwork.UnitOfWorkDemo
 */
public class UnitOfWorkDemo {

    /**
     * 程序入口：分三轮演示工作单元的登记、统一提交、失败整体回滚与主动回滚。
     * @param args 命令行参数（本演示未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 工作单元（Unit of Work）演示 ==========");
        // 初始化模拟数据库：预置 id=1、id=2 两条用户记录（模拟数据库里已有的数据）
        InMemoryDatabase.init();
        System.out.println("[初始数据库]");
        InMemoryDatabase.printAll();

        // ---------- 第一轮：登记一批合法改动，统一提交成功 ----------
        System.out.println("[第一轮：先登记、后统一提交（成功路径）]");
        UnitOfWork unitOfWork = new UnitOfWork();

        // 1. 读 id=1 并改名：演示"先读后改"——get 返回的是数据库副本，改副本不会直接改库
        Entity user1 = unitOfWork.get(1L);
        ((User) user1).setName("张三丰");
        unitOfWork.registerDirty(user1);     // 登记"修改"：此刻只记在登记表上，数据库还没变

        // 2. 新建用户：演示"登记新增"——同样只是登记，提交前数据库里没有它
        User newUser = new User(3L, "王五", 42);
        unitOfWork.registerNew(newUser);

        // 3. 删除 id=2：演示"登记删除"——读出来后标记并登记删除
        Entity user2 = unitOfWork.get(2L);
        unitOfWork.registerRemoved(user2);

        // 4. 提交前观察：演示"先登记后统一提交"的中间状态——改动全部躺在登记表里，数据库分毫未动
        System.out.println("  [提交前] 待提交清单：" + unitOfWork.pendingEntities());
        System.out.println("  [提交前] 数据库内容：");
        InMemoryDatabase.printAll();

        // 5. 统一提交：演示"统一提交"特性——全部合法，三条改动一次性写库（一批操作作为整体落地）
        boolean committed = unitOfWork.commit();
        System.out.println("  [提交后] 提交结果：" + committed + "，数据库内容：");
        InMemoryDatabase.printAll();

        // ---------- 第二轮：混入非法数据，提交失败整体回滚 ----------
        System.out.println("[第二轮：任一失败整体回滚（失败路径）]");
        UnitOfWork unitOfWork2 = new UnitOfWork();

        // 6. 登记一个合法修改和一个非法新增：模拟"下单 + 扣库存"这类必须同生共死的批量操作
        Entity user1Again = unitOfWork2.get(1L);
        ((User) user1Again).setName("张三");
        unitOfWork2.registerDirty(user1Again);      // 合法改动：改名
        User invalidUser = new User(4L, "", 20);    // 非法数据：姓名为空
        unitOfWork2.registerNew(invalidUser);

        // 7. 统一提交：演示"任一失败整体回滚"特性——校验发现非法实体，整批放弃，合法的改名也一并作废
        boolean committed2 = unitOfWork2.commit();
        System.out.println("  [提交后] 提交结果：" + committed2 + "，数据库内容（应保持原样）：");
        InMemoryDatabase.printAll();

        // ---------- 第三轮：提交前主动回滚（后悔药） ----------
        System.out.println("[第三轮：主动调用回滚（后悔药）]");
        UnitOfWork unitOfWork3 = new UnitOfWork();

        // 8. 登记后主动 rollback：演示"回滚"特性——提交前随时可反悔，已登记改动全部丢弃
        Entity user3 = unitOfWork3.get(1L);
        ((User) user3).setName("临时改名，马上回滚");
        unitOfWork3.registerDirty(user3);
        unitOfWork3.rollback();                      // 主动回滚：登记表清空，数据库不变
        System.out.println("  [回滚后] 数据库内容（应保持原样）：");
        InMemoryDatabase.printAll();

        System.out.println("==================================================");
    }
}
