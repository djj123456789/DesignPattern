package com.example.designpattern.roleobject;

/**
 * 【角色对象模式】（Role Object，架构类）——演示客户端：同一客户动态挂两种角色、各干各的事，并对比上帝类反例
 * 类结构：RoleObjectDemo 扮演使用方：场景一创建上帝类客户（反例对比）；场景二起创建 Customer（核心+角色表），
 *         依次挂借阅者角色借书、挂投资者角色投资，再演示两角色共存、动态摘角色。
 * 设计思路：演示按“反例 → 挂角色 → 双角色共存 → 动态摘除”组织——（1）上帝类：所有方法堆一个类（对比反例）；
 *         （2）挂借阅者角色 → 借书（角色行为按马甲取用）；
 *         （3）挂投资者角色 → 投资（同一核心，换一件马甲换一套行为）；
 *         （4）双角色共存：同一客户对象既借书又投资（多角色并存，继承做不到）；
 *         （5）动态摘下借阅者角色 → 借书行为立即不可用（角色可运行时增减）。
 * 适用场景：教学演示，直观感受“把领域行为按角色拆开、动态挂到同一核心”的建模方式。
 * 运行方式：java com.example.designpattern.roleobject.RoleObjectDemo
 * 通俗理解：同一个人（核心）在公司披经理马甲（审批）、在图书馆披读者马甲（借书）、
 *         在证券公司披投资者马甲（投资）——马甲随穿随脱，人还是那个人。
 */
public class RoleObjectDemo {

    /**
     * 程序入口：演示角色对象的动态挂载、多角色共存与摘除，并对比上帝类反例
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 角色对象模式（Role Object）演示 ==========");
        System.out.println("核心思想：核心对象只装身份数据，领域行为拆成角色动态挂到核心上，避免一个类堆砌所有方法（类爆炸）\n");

        // ---- 场景一：变体对比反例——上帝类把所有领域方法堆在一个类里 ----
        // 演示特征：不拆角色时，借书、投资等所有场景的方法全堆在客户类里（上帝类/God Object）；
        //          业务每扩展一个场景，这个类就要被改一次、膨胀一圈——角色对象模式要解决的就是这个问题
        System.out.println("【场景一】变体对比反例：上帝类客户（借书/投资/还书/赎回全堆一个类）...");
        MonolithicCustomer godCustomer = new MonolithicCustomer("张三");
        godCustomer.borrowBook("设计模式");
        godCustomer.invest(10000);
        System.out.println("  痛点：新增“健身”“听课”等场景都得改这个类，类越来越臃肿（类爆炸），各场景代码互相纠缠\n");

        // ---- 场景二：核心 + 角色表，挂上借阅者角色并借书 ----
        // 演示特征：核心对象（身份证）只装身份数据，借书行为全部来自刚挂上的借阅者角色——
        //          核心类没有一行借书代码，行为与身份分离
        System.out.println("【场景二】创建客户核心，挂上「借阅者」角色，演示借书/还书...");
        CustomerCore core = new CustomerCore(1001, "张三");
        Customer customer = new Customer(core);
        customer.addRole(new BorrowerRole(core)); // 披上“读者马甲”（角色持有同一个核心对象）
        BorrowerRole borrower = customer.getRole(BorrowerRole.class); // 按类型取角色（泛型返回，无需强转）
        borrower.borrowBook("设计模式");
        borrower.returnBook("设计模式");

        // ---- 场景三：同一客户再挂投资者角色并投资 ----
        // 演示特征：同一个核心对象，换一件“投资者马甲”就多出一套投资行为——新增场景只加新角色类，
        //          核心与已有角色零修改（开闭原则：对扩展开放、对修改关闭）
        System.out.println("\n【场景三】同一客户再挂「投资者」角色，演示投资/赎回...");
        customer.addRole(new InvestorRole(core));
        InvestorRole investor = customer.getRole(InvestorRole.class);
        investor.invest(10000);
        investor.redeem(3000);

        // ---- 场景四：同一对象两种角色共存 ----
        // 演示特征：两个角色同时挂在同一个 Customer 上，同一对象既借书又投资（多角色并存）；
        //          对比继承（一个类只能“是”一种）：角色对象可以“同时是”多种
        System.out.println("\n【场景四】同一客户对象两种角色共存：既借书、又投资...");
        System.out.println("  [检查] 拥有借阅者角色？" + customer.hasRole(BorrowerRole.class)
                + "；拥有投资者角色？" + customer.hasRole(InvestorRole.class));
        customer.getRole(BorrowerRole.class).borrowBook("重构");
        customer.getRole(InvestorRole.class).invest(5000);

        // ---- 场景五：动态摘下角色 ----
        // 演示特征：角色运行时摘除，借书行为立即不可用（角色可动态增减，核心对象毫发无损）——
        //          继承做不到“运行时变种”，角色对象可以
        System.out.println("\n【场景五】动态摘下「借阅者」角色，借书行为随之消失...");
        customer.removeRole(BorrowerRole.class);
        System.out.println("  [检查] 拥有借阅者角色？" + customer.hasRole(BorrowerRole.class)
                + "（投资者角色不受影响：" + customer.hasRole(InvestorRole.class) + "）");
        customer.getRole(InvestorRole.class).invest(2000); // 投资者角色还在，投资行为照常可用

        System.out.println("\n==================================================");
        System.out.println("总结：核心只装身份，行为拆成角色动态挂载——同一对象多角色并存、可增可减，避免核心类堆砌所有领域方法（类爆炸）");
    }
}
