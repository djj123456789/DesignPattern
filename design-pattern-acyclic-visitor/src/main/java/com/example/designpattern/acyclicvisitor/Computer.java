package com.example.designpattern.acyclicvisitor;

/**
 * 【无环访问者模式】(Acyclic Visitor，行为型变体)——具体元素：电脑，只认识"电脑访问者"这一种能力
 * 意图：扮演"体检者"——接受访问者时自己核对：对方是不是 ComputerVisitor？
 *      是就分派 visit(this)，不是就打印跳过信息。
 * 角色：具体元素（ConcreteElement）——访问者模式中被访问的电脑对象。
 * 类结构：持有品牌 brand；实现 Element 接口的 accept()，内部用 instanceof 判断
 *         访问者是否实现 ComputerVisitor 小接口；被客户端与具体访问者协作使用。
 * 设计思路：与 Book 同构——每个元素只认识"自己的那个小接口"，不依赖其他元素类型
 *         也不依赖总接口；当打印访问者（只实现 BookVisitor）来访时，电脑自行
 *         判断对方不支持自己并安全跳过——"访问者只处理自己支持的类型"由此落地。
 * 适用场景：设备资产系统等按类型分派处理的场景。
 * 通俗理解：电脑就是"眼科体检者"——只认眼科证（ComputerVisitor）：
 *         内科医生（只实现 BookVisitor 的访问者）来了，电脑摆摆手：您看不了我。
 */
public class Computer implements Element {

    /** 电脑品牌 */
    private final String brand;

    /**
     * 构造电脑元素
     * @param brand 电脑品牌
     */
    public Computer(String brand) {
        this.brand = brand;
    }

    /**
     * 接受访问者：判断访问者是否实现 ComputerVisitor，支持则分派访问，不支持则安全跳过
     * @param visitor 前来访问的访问者
     */
    @Override
    public void accept(AcyclicVisitor visitor) {
        // instanceof 判断：访问者实现了 ComputerVisitor 小接口才具备"访问电脑"的能力
        if (visitor instanceof ComputerVisitor) {
            ((ComputerVisitor) visitor).visit(this);
        } else {
            // 安全跳过：访问者不关心电脑——无环访问者用"没实现对应小接口"天然表达不支持
            System.out.println("    [电脑] 当前访问者不支持访问电脑，自动跳过（安全忽略）");
        }
    }

    /**
     * 查询电脑品牌
     * @return 电脑品牌
     */
    public String getBrand() {
        return brand;
    }
}
