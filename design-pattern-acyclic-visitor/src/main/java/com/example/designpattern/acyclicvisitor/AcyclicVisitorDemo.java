package com.example.designpattern.acyclicvisitor;

/**
 * 【无环访问者模式】(Acyclic Visitor，行为型变体)——演示客户端：先看经典访问者的"全量负担"反例，
 * 再看无环访问者"只处理自己支持的类型"，最后演示新增手机元素对已有访问者零影响。
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 Book/Computer/Phone（元素 Element）与
 *         ClassicPrintingVisitor（经典访问者反例）、PrintingVisitor/PhonePrintingVisitor/AllPrinterVisitor（无环访问者）等模式角色组装起来跑一遍。
 * 类结构：AcyclicVisitorDemo 扮演编排者：变体一用经典访问者 ClassicVisitor/
 *         ClassicPrintingVisitor 演示依赖环的痛点；变体二用无环访问者
 *         AcyclicVisitor/BookVisitor/ComputerVisitor/Book/Computer/PrintingVisitor 演示
 *         instanceof 安全分派；再新增 Phone/PhoneVisitor/PhonePrintingVisitor 演示扩展零改动。
 * 设计思路：分五步演示——(1) 经典访问者：被迫实现不关心类型的空方法，点明"新增元素
 *         要改总接口+所有实现类"；(2) 无环访问者：打印访问者只处理图书、电脑被自动跳过；
 *         (3) 新增手机元素：已有接口/元素/访问者一行不改（无环核心卖点）；
 *         (4) 访问者自选支持范围：全能打印访问者组合两个小接口、手机自动跳过；
 *         (5) 对照总结：经典 vs 无环，JDK Listener 分层接口设计。
 * 适用场景：教学演示，直观对比经典访问者与无环访问者在扩展性与按需实现上的差异。
 * 运行方式：java com.example.designpattern.acyclicvisitor.AcyclicVisitorDemo
 * 通俗理解：看两家体检中心的"医生准入制度"——第一家（经典）：一张全科执照包全部科室，
 *         新科室一开全体医生重新考试；第二家（无环）：按科室发专科证，医生按需考证，
 *         新科室只影响来考新证的医生，老医生、老科室、老证件全都原封不动。
 */
public class AcyclicVisitorDemo {

    /**
     * 程序入口：演示无环访问者模式——小接口分层 + instanceof 安全分派 + 新增元素零改动
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 无环访问者模式（Acyclic Visitor）演示 ==========");
        System.out.println("玩法：访问者按元素类型实现小接口，元素用 instanceof 判断支持与否——新增元素不破坏已有访问者\n");

        // 准备三个元素（书、电脑、手机）
        Book book = new Book("设计模式之美");
        Computer computer = new Computer("ThinkPad");
        Phone phone = new Phone("Mate 60");

        // 1. 变体一：经典访问者（对照反例）——访问者被迫实现所有元素类型
        //    演示特征：经典方案的"全量负担"——只想访问图书的访问者，被迫给电脑
        //    写空壳方法；若新增手机元素，总接口与所有实现类都要跟着改（依赖环的代价）
        System.out.println("【第一步】变体一：经典访问者（总接口穷举所有元素类型）");
        ClassicPrintingVisitor classicPrinter = new ClassicPrintingVisitor();
        classicPrinter.visit(book);
        classicPrinter.visit(computer);
        System.out.println("  >> 点评：不关心电脑也得实现 visit(Computer)；新增手机则要改总接口+全部实现类\n");

        // 2. 变体二：无环访问者——打印访问者只实现 BookVisitor（只支持图书）
        //    演示特征：按需实现——访问者只实现自己关心的小接口，零空方法；
        //    访问电脑时元素用 instanceof 判断出"不支持"，安全跳过（运行时安全忽略）
        System.out.println("【第二步】变体二：无环访问者——打印访问者只实现 BookVisitor");
        PrintingVisitor printer = new PrintingVisitor();
        System.out.println("  让打印访问者依次访问图书、电脑：");
        book.accept(printer);     // 图书 instanceof BookVisitor 成立——分派 visit(Book)
        computer.accept(printer); // 电脑 instanceof BookVisitor 不成立——自动跳过，访问者零负担
        System.out.println();

        // 3. 新增元素类型：手机上线——已有接口/元素/访问者一行不改
        //    演示特征：无环核心卖点——新增元素只需"新元素类 + 新小接口 + 新访问者"抱团新增，
        //    已有 BookVisitor/ComputerVisitor、Book/Computer、PrintingVisitor 全部零改动
        //    （对比经典方案：总接口加 visit(Phone)、所有访问者实现类被迫同步修改）
        System.out.println("【第三步】新增手机元素：已有访问者零改动（无环核心卖点）");
        PhonePrintingVisitor phonePrinter = new PhonePrintingVisitor();
        System.out.println("  旧打印访问者访问手机（它没实现 PhoneVisitor，应自动跳过）：");
        phone.accept(printer);
        System.out.println("  新手机打印访问者访问三个元素：");
        phonePrinter.visit(phone);
        book.accept(phonePrinter);     // 图书自动跳过手机打印访问者
        computer.accept(phonePrinter); // 电脑自动跳过手机打印访问者
        System.out.println();

        // 4. 访问者自选支持范围：全能打印访问者同时实现两个小接口
        //    演示特征：支持什么类型由访问者自己决定——想支持谁就实现谁的小接口
        //    （组合自由）；没实现手机小接口，手机元素自动跳过
        System.out.println("【第四步】访问者自选支持范围：全能打印访问者实现 BookVisitor + ComputerVisitor");
        AllPrinterVisitor allPrinter = new AllPrinterVisitor();
        book.accept(allPrinter);
        computer.accept(allPrinter);
        phone.accept(allPrinter); // 全能访问者没实现 PhoneVisitor——手机自动跳过
        System.out.println();

        // 5. 对照总结：经典 vs 无环 + 真实世界
        //    演示特征：模式边界——经典=编译期全覆盖但依赖成环、扩展波及全线；
        //    无环=运行时 instanceof 分派、依赖不成环、扩展零波及
        System.out.println("【第五步】对照真实世界");
        System.out.println("  - 经典访问者：总接口知道所有元素类型、所有元素知道总接口——互相依赖成环，");
        System.out.println("    新增元素必须改总接口与全部访问者（编译期连环修改），但编译期能强制全覆盖检查");
        System.out.println("  - 无环访问者：接口不依赖任何元素类型，访问者按需实现小接口，元素运行时");
        System.out.println("    instanceof 判断支持与否——新增元素不破坏已有访问者（开闭原则）");
        System.out.println("  - JDK 对照：各类 Listener 的分层接口设计（基接口打标、子接口细分），");
        System.out.println("    如 AWTEvent 的分层监听体系——同一思想：家族标签 + 按能力细分小接口");
        System.out.println("  - 本模块设计：AcyclicVisitor=家族标签（空标记接口），BookVisitor/ComputerVisitor/");
        System.out.println("    PhoneVisitor=按元素类型细分的小接口，Element=元素契约（accept+instanceof 判断）");

        System.out.println("\n==================================================");
        System.out.println("总结：无环访问者=访问者按需实现小接口 + 元素 instanceof 安全分派，新增元素只加不改");
    }
}
