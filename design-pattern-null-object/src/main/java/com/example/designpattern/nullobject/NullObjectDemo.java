package com.example.designpattern.nullobject;

import java.util.Arrays;
import java.util.List;

/**
 * 【空对象模式】演示：客户查询——查无此人时返回"访客"空对象，调用方全程零判空。
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 CustomerFactory（工厂）与
 *         AbstractCustomer（抽象客户）等模式角色组装起来跑一遍，拿到的是真实客户还是空客户
 *         由工厂与多态决定，本类全程零判空。
 * <p>
 * 演示场景：客服系统按姓名查客户，名单里有张三/王五/赵六；依次查询三个名字，
 *          其中"李四"查无此人。传统写法会返回 null，调用方必须写 if (customer != null)；
 *          本演示中工厂返回空客户 NullCustomer，循环里直接调用 getName()，无一处判空。
 * 类结构：本类为演示入口，依赖工厂 CustomerFactory 与抽象父类 AbstractCustomer，
 *         不直接依赖具体实现类——拿到的是真实客户还是空客户，由工厂与多态决定。
 * 设计思路：把验证要点拆成"查询→统一调用零判空→业务需要时 isNull 显式区分"三步演示，
 *         每一步打印一行输出并配行注释，让学习者对照输出理解"用空对象填上 null 的位置，判空彻底消失"。
 * 适用场景：学习空对象模式时直接运行本类 main 方法，对照输出与注释理解全程零判空的统一调用，
 *         以及 isNull 显式区分"真实客户/访客"的适用时机。
 * 运行方式：java com.example.designpattern.nullobject.NullObjectDemo
 * <p>
 * 【通俗理解】本类就是酒店的迎宾流程：不管来的是有预约的张三，还是没预约的李四，
 * 迎宾都按同一套流程问好、登记、放行，从不先问"您到底约没约"。main 里的循环
 * 就是这套"一刀切"的迎宾流程——它一次 null 判断都没写，却永远不会因为
 * 查无此人而崩溃，这正是空对象模式的精髓：用"空对象"填上 null 的位置，判空消失。
 */
public class NullObjectDemo {

    /**
     * 程序入口：演示空对象模式下"查询-调用"全程无需判空
     * @param args 命令行参数（未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 空对象模式（Null Object）演示 ==========");

        // 1. 创建客户工厂：模拟数据库查询入口，内部持有注册客户名单
        CustomerFactory factory = new CustomerFactory();

        // 2. 依次查询三个姓名，其中"李四"不在名单中——
        //    注意：这里没有 if (customer != null)，因为工厂保证永不返回 null
        System.out.println("\n--- 查询三个客户（李四查无此人） ---");
        AbstractCustomer customer1 = factory.getCustomer("张三");
        AbstractCustomer customer2 = factory.getCustomer("李四");
        AbstractCustomer customer3 = factory.getCustomer("王五");

        // 3. 统一调用 getName()：演示模式核心特性——调用方对真实客户与空客户一视同仁，
        //    全程无任何判空代码，也不会触发 NullPointerException（空指针异常）
        System.out.println("\n--- 统一调用 getName()，全程零判空 ---");
        List<AbstractCustomer> customers = Arrays.asList(customer1, customer2, customer3);
        for (AbstractCustomer customer : customers) {
            System.out.println("  客户姓名：" + customer.getName() + "，是否访客：" + customer.isNull());
        }

        // 4. 业务上需要区分"真实客户/访客"时（如访客只能看不能买），显式调用 isNull() 一次即可
        System.out.println("\n--- 业务需要时显式区分访客与真实客户 ---");
        for (AbstractCustomer customer : customers) {
            if (customer.isNull()) {
                // 这里允许一次判断：这不是"判空防崩溃"，而是"区分两类合法对象"
                System.out.println("  【" + customer.getName() + "】是访客，仅开放浏览权限");
            } else {
                System.out.println("  【" + customer.getName() + "】是注册客户，开放全部权限");
            }
        }

        System.out.println("\n==================================================");
    }
}
