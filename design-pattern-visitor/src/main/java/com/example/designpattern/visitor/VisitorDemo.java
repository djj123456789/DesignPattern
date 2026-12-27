package com.example.designpattern.visitor;

/**
 * 【访问者模式】（Visitor，行为型）演示：购物车对图书/水果分别计价并统计总价；
 * 新增操作（如打折）无需修改任何元素类，只新增一个访问者即可。
 * <p>
 * 演示场景：购物车对图书/水果计价，新增操作（如打折）不改元素类，只新增访问者——
 *          验证"对稳定对象结构增加新操作而元素类零改动"。
 * 角色：客户端（Client）
 * 类结构：本类为演示入口，具体访问者等角色由同包独立类承担——ShoppingCartVisitor、
 *          DiscountVisitor 两个访问者与具体元素 BookElement/FruitElement 协作，
 *          main 遍历购物车逐元素 accept（接受访问者）。
 * 设计思路：元素只负责"接受访问者"，具体操作（计价/打折）全部放在访问者里；
 *         购物车结构稳定、操作却可能不断叠加，因此把操作做成可插拔的访问者，
 *         新增操作时元素类与已有访问者零改动（开闭原则：对扩展开放、对修改关闭）。
 * 适用场景：对稳定的对象结构（如购物车、报表、语法树）不断叠加新操作的场景。
 * 通俗理解：访问者模式 = "超市收银台"——商品（元素）摆在购物车里不动，收银员
 *         （访问者）来了挨个扫码算账；今天收银员 A 算总价，明天换成收银员 B 打九折，
 *         商品本身不用做任何改变。
 * 运行方式：java com.example.designpattern.visitor.VisitorDemo
 */
public class VisitorDemo {

    /**
     * 程序入口：演示访问者模式——对同一对象结构叠加计价与打折两个操作，元素类零改动
     * @param args 命令行参数（未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 访问者模式（Visitor）演示 ==========");

        // 1. 对象结构：购物车中的商品（具体元素，混合图书与水果两种类型）
        Element[] cart = new Element[] {
                new BookElement("Java 编程思想", 88.0, 2),
                new FruitElement("苹果", 5.5, 3),
                new FruitElement("香蕉", 3.0, 4)
        };

        // 2. 第一个访问者：购物车计价——演示"元素 accept 访问者"的双重分派按类型路由到不同 visit
        System.out.println("--- 访问者1：购物车计价 ---");
        ShoppingCartVisitor cartVisitor = new ShoppingCartVisitor();
        for (Element element : cart) {
            element.accept(cartVisitor);
        }
        System.out.println("购物车总价：" + cartVisitor.getTotal() + " 元");

        // 3. 新增操作：全场九折——演示"对稳定元素结构增加新操作只需新增访问者，元素类完全不用改"
        System.out.println("\n--- 访问者2：全场九折（新增操作，不改元素类） ---");
        DiscountVisitor discountVisitor = new DiscountVisitor(0.9);
        for (Element element : cart) {
            element.accept(discountVisitor);
        }

        // 4. 第三个新操作：称重统计——再叠加一个访问者，元素类仍然零改动
        // 演示特征：又一种全新操作（称重）只靠新增 WeightVisitor 一个类接入，
        //    购物车元素 BookElement/FruitElement 与既有访问者全部零改动——
        //    强化"新操作只加访问者、元素零改动"（开闭原则：对扩展开放、对修改关闭）
        System.out.println("\n--- 访问者3：称重统计（第三个新操作，元素类零改动） ---");
        WeightVisitor weightVisitor = new WeightVisitor();
        for (Element element : cart) {
            element.accept(weightVisitor);
        }
        System.out.println("购物车总重量：" + weightVisitor.getTotalWeight() + " 斤");

        System.out.println("==================================================");
    }
}
