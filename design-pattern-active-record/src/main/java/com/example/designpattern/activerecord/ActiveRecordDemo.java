package com.example.designpattern.activerecord;

/**
 * 【活动记录】（Active Record，架构类）——演示：实体自带 CRUD 的完整流程 + 带校验变体
 * 角色：客户端（Client），活动记录模式的演示入口。
 * 类结构：先以基础 User 走完"增（save）→ 查（findById）→ 改（update）→ 删（delete）"全流程，
 *         再以变体 UserWithValidation 演示"保存前校验、非法数据被拦截"。
 * 设计思路：全程没有任何独立的数据访问类（对比 DAO 模式需要 StudentDao）——
 *         所有存取动作都由实体自己完成，直观展示"数据+行为合一"的形态；
 *         每步之后打印全表，让初学者看清数据库内容如何随实体行为变化。
 * 适用场景：对照 MyBatis-Plus 的 AR 模式与 Rails 的 ActiveRecord；
 *         与本项目 design-pattern-dao 模块对比——DAO 是实体与存取分离
 *         （Student 纯数据 + StudentDao 管存取），活动记录是数据与行为合一。
 * 通俗理解：就像"会自己办理存档的员工档案"——档案自己把自己存进档案柜（save）、
 *         自己更新（update）、自己撤下（delete），查档案直接问档案类（findById）；
 *         对比 DAO：普通档案只是张纸，存取都得找档案管理员（DAO 类）代办。
 * 运行方式：java com.example.designpattern.activerecord.ActiveRecordDemo
 */
public class ActiveRecordDemo {

    /**
     * 程序入口：演示活动记录的完整 CRUD 与带校验变体
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 活动记录（Active Record）演示 ==========");
        System.out.println("核心思想：实体对象自己会增删改查——数据与行为合二为一\n");

        // ================= 基础版：实体自带 CRUD =================
        System.out.println("--- 基础版：User 自带增删改查 ---");
        // 第 1 步：新建实体并 save()——实体把自己存进数据库，自动获得自增 id
        System.out.println("  1. 新建并保存 张三：");
        User zhangsan = new User("张三", 25);
        zhangsan.save();

        // 第 2 步：再保存一个——自增主键继续增长
        System.out.println("  2. 再新建并保存 李四：");
        new User("李四", 30).save();

        // 第 3 步：查看全表——两条记录已在库里
        System.out.println("  3. 当前数据库全表：" + MockTable.findAll());

        // 第 4 步：类方法 findById 查询——还没对象时，查询能力挂在"类"上
        System.out.println("  4. 按 id=1 查询：" + User.findById(1));

        // 第 5 步：改——取出实体 → 改字段 → 调 update()，实体自己把新状态写回数据库
        System.out.println("  5. 修改 李四 的姓名为 李四改：");
        User lisi = User.findById(2);
        lisi.setName("李四改");
        lisi.update();
        System.out.println("     修改后全表：" + MockTable.findAll());

        // 第 6 步：删——取出实体 → 调 delete()，实体自己从数据库消失
        System.out.println("  6. 删除 id=1：");
        User.findById(1).delete();
        System.out.println("     删除后全表：" + MockTable.findAll());

        // 第 7 步：查不存在的 id 返回 null（查无此记录）
        System.out.println("  7. 查询 id=99：" + User.findById(99) + "（查无此记录）\n");

        // ================= 变体：带校验的活动记录 =================
        // 演示特征：子类覆写 save() 插入前置校验——数据入口唯一，非法数据进不了库
        System.out.println("--- 变体：带校验的活动记录 UserWithValidation ---");
        // 第 8 步：合法数据——校验通过，正常入库
        System.out.println("  8. 合法数据（王五, 28）保存：");
        new UserWithValidation("王五", 28).save();
        System.out.println("     当前全表：" + MockTable.findAll());

        // 第 9 步：姓名非空校验——空姓名被拦下，数据不入库
        System.out.println("  9. 非法数据一（空姓名）保存：");
        try {
            new UserWithValidation("  ", 20).save();
        } catch (IllegalArgumentException e) {
            System.out.println("     拦截：" + e.getMessage() + "（数据未入库）");
        }

        // 第 10 步：年龄范围校验——年龄 200 被拦下，数据不入库
        System.out.println("  10. 非法数据二（年龄 200）保存：");
        try {
            new UserWithValidation("赵六", 200).save();
        } catch (IllegalArgumentException e) {
            System.out.println("     拦截：" + e.getMessage() + "（数据未入库）");
        }
        System.out.println("     校验拦截后全表：" + MockTable.findAll() + "（非法数据一条都没混进去）\n");

        // ================= 小结 =================
        // 演示特征：数据+行为合一（活动记录）vs 实体与存取分离（DAO）
        System.out.println("--- 小结 ---");
        System.out.println("  活动记录：数据与行为合二为一，User 自己会存自己，写法直观（Rails/MyBatis-Plus AR 模式）；");
        System.out.println("  DAO 模式：实体与存取分离（见本项目的 design-pattern-dao 模块），职责更纯粹、便于换存储。");
        System.out.println("==================================================");
    }
}
