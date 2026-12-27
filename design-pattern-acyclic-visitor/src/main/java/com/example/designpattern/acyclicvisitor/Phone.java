package com.example.designpattern.acyclicvisitor;

/**
 * 【无环访问者模式】(Acyclic Visitor，行为型变体)——具体元素：手机，演示"新增元素类型"的新元素
 * 意图：作为演示中途"新增加"的元素类型——用于证明无环访问者的核心卖点：
 *      新增元素只需新写元素类 + 新写小接口（PhoneVisitor），已有接口、
 *      已有元素、已有访问者一行不改。
 * 角色：具体元素（ConcreteElement）——访问者模式中被访问的手机对象。
 * 类结构：持有型号 model；实现 Element 接口的 accept()，内部用 instanceof 判断
 *         访问者是否实现 PhoneVisitor 小接口；被客户端与具体访问者协作使用。
 * 设计思路：对照经典访问者——经典方案里新增元素必须改"总访问者接口"（加 visit(Phone)），
 *         所有访问者实现类被迫跟着改（编译期连环修改）；无环方案里本类只认识
 *         PhoneVisitor 小接口，其他一切照旧——开闭原则（对扩展开放、对修改关闭）。
 * 适用场景：元素类型持续演进的系统（新设备、新单据类型不断上线）。
 * 通俗理解：手机就是新开的"手机体检科"的体检者——科室新开、新证新发
 *         （Phone + PhoneVisitor），老医生、老科室、老证件全都原封不动。
 */
public class Phone implements Element {

    /** 手机型号 */
    private final String model;

    /**
     * 构造手机元素
     * @param model 手机型号
     */
    public Phone(String model) {
        this.model = model;
    }

    /**
     * 接受访问者：判断访问者是否实现 PhoneVisitor，支持则分派访问，不支持则安全跳过
     * @param visitor 前来访问的访问者
     */
    @Override
    public void accept(AcyclicVisitor visitor) {
        // instanceof 判断：访问者实现了 PhoneVisitor 小接口才具备"访问手机"的能力
        if (visitor instanceof PhoneVisitor) {
            ((PhoneVisitor) visitor).visit(this);
        } else {
            // 安全跳过：旧访问者没实现手机小接口——新增元素对旧访问者完全无感
            System.out.println("    [手机] 当前访问者不支持访问手机，自动跳过（安全忽略）");
        }
    }

    /**
     * 查询手机型号
     * @return 手机型号
     */
    public String getModel() {
        return model;
    }
}
