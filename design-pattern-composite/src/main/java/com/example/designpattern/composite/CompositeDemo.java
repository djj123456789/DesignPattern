package com.example.designpattern.composite;

/**
 * 【组合模式】（Composite，结构型）——演示入口：公司组织架构树的构建、遍历与统一调用
 * 角色：客户端（Client，组合模式的使用者）
 * 类结构：与同模块其他类的关系——本类自己创建叶子 Employee（员工）、Contractor（外包人员）
 *         与容器 Department（部门），通过 Department.add() 把员工挂到部门、把部门挂到总部，
 *         最后只调用 OrganizationComponent 统一的 display() 入口遍历整棵树。
 * 设计思路：客户端不关心对象是叶子还是容器，全部按抽象组件（不能被直接 new 的类，用来搭骨架）
 *         OrganizationComponent 对待；一次 总部.display() 即可递归（方法自己调用自己，一层层往下算）
 *         打印整棵树，以此验证组合模式"对整体与部分的调用方式完全一致"的核心特性。
 * 适用场景：需要运行起来观察组合模式效果的教学演示；也对应任何"先搭树、再统一遍历"的客户端代码。
 * 演示场景：企业组织架构的树形管理与统一遍历（总部下辖研发部（张三、李四）与市场部（王五），
 *         容器还可动态增删子节点）。
 * 运行方式：java com.example.designpattern.composite.CompositeDemo
 * 通俗理解：统计整个目录大小——不用区分文件夹还是文件，统一"打开看一遍"：
 *         文件夹会继续打开里面的内容，文件直接报出大小，最终总大小自然汇总得出。
 */
public class CompositeDemo {

    /**
     * 程序入口：演示组织树的构建、递归展示、动态增删、叶子/容器的统一调用与新增叶子类型
     * @param args 命令行参数（未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 组合模式（Composite）演示 ==========");

        // 1. 构建组织架构树：总部 → 研发部/市场部 → 员工
        Employee zhangsan = new Employee("张三");
        Employee lisi = new Employee("李四");
        Employee wangwu = new Employee("王五");

        Department rnd = new Department("研发部");
        rnd.add(zhangsan);
        rnd.add(lisi);
        Department marketing = new Department("市场部");
        marketing.add(wangwu);

        Department headquarters = new Department("总部");
        headquarters.add(rnd);
        headquarters.add(marketing);

        // 2. 一次调用打印整棵树：容器与叶子统一 display()
        System.out.println("--- 公司组织架构（总部.display() 一次调用打印整棵树） ---");
        headquarters.display();

        // 3. 容器动态扩展：市场部新入职赵六，整棵树随之更新
        System.out.println("--- 市场部新入职赵六后 ---");
        marketing.add(new Employee("赵六"));
        headquarters.display();

        // 4. 单对象与组合对象统一操作：叶子员工也可单独 display
        System.out.println("--- 单独展示一名员工（叶子与容器调用方式一致） ---");
        // zhangsan 是叶子、headquarters 是容器，但两者都只调用同一个 display()：对待叶子与组合完全一致
        zhangsan.display();

        // 5. 叶子节点不支持增删子节点：调用 add 抛出默认异常
        try {
            zhangsan.add(lisi);
        } catch (UnsupportedOperationException e) {
            System.out.println("对叶子节点调用 add() 被拒绝：" + e.getMessage());
        }

        // 6. 新增叶子类型：外包人员 Contractor 无需改动任何现有类即可挂进同一棵树
        // 本步演示：组合模式对扩展开放——新增一种叶子类型只需新写一个 Component 子类，
        // 抽象组件、容器 Department、已有叶子 Employee 全部零改动，树照常统一遍历
        Contractor wangContractor = new Contractor("外包-阿强");
        marketing.add(wangContractor);
        System.out.println("--- 市场部加入外包人员后 ---");
        headquarters.display();

        // 7. 新叶子类型与老叶子一样统一调用：叶子/容器对客户端而言入口一致
        // 本步演示：客户端面向 OrganizationComponent 编程——Contractor 与 Employee、Department
        // 都只暴露同一个 display()，上层代码无需区分类型即可操作
        System.out.println("--- 单独展示外包人员（新叶子类型同样统一 display） ---");
        wangContractor.display();

        // 8. 容器批量操作：从容器统一移除子节点，叶子与外包人员同样适用
        // 本步演示：组合模式的一致性同样体现在增删上——容器 remove 不区分子节点具体类型，
        // 外包人员、正式员工、子部门一视同仁
        marketing.remove(wangContractor);
        System.out.println("--- 外包人员离场被移出后 ---");
        headquarters.display();

        System.out.println("==================================================");
    }
}
