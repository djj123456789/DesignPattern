package com.example.designpattern.reflection;

/**
 * 【反射模式】（Reflection，架构类）——被透视的示例对象：一个普通的商品类，充当反射演示的"照 X 光"对象
 * <p>
 * 说明：本类不是反射模式的角色，只是演示用的"被检查对象"——
 *      反射的目标可以是任意对象，这里用一个业务上常见的商品类，好让初学者把注意力放在反射上。
 * 类结构：包含静态常量、私有字段、公开字段、构造方法、公开方法、私有方法，
 *         字段与方法的"花色"越全，反射透视的输出越能展示类型信息之丰富。
 * 设计思路：故意混入 private 成员——反射的一大能力就是穿透访问控制（私有字段/私有方法也能读、也能调），
 *         本类因此成为展示"运行时动态操作"的绝佳样本。
 * 适用场景：代表任何被框架在运行时检查/操作的对象。
 * Spring 对照：Spring 在启动时就是这样透视你写的每一个 Bean 类——扫描字段注入依赖、
 *         找到 @Autowired 方法执行装配，全部基于反射。
 * 通俗理解：体检台上的"病人"——他就是一个普通人，但 X 光机（反射）能看穿他身体内部结构
 *         （字段、方法），甚至还能刺激特定部位（调用方法）。
 */
public class Product {

    /** 静态常量：反射也能读到（静态成员同样属于类的运行时信息） */
    public static final String CATEGORY = "电子产品";

    /** 公开字段：反射透视输出中会出现的成员之一 */
    public String remark = "热卖中";

    /** 私有字段：编译期外部不可见，但反射可以"透视"并读写它 */
    private String name;

    /** 私有字段：被透视对象的另一个内部状态 */
    private double price;

    /**
     * 创建商品：初始化名称与价格
     * @param name  商品名称
     * @param price 商品价格（元）
     */
    public Product(String name, double price) {
        this.name = name;
        this.price = price;
    }

    /**
     * 公开方法：获取商品名称（演示反射动态调用公开方法）
     * @return 商品名称
     */
    public String getName() {
        return name;
    }

    /**
     * 公开方法：获取商品价格（演示反射动态调用带返回值的方法）
     * @return 商品价格（元）
     */
    public double getPrice() {
        return price;
    }

    /**
     * 私有方法：把价格上调指定幅度——外部无法直接调用，反射 setAccessible 后可动态调用
     * @param percent 上调百分比，如 10 表示上调 10%
     */
    private void raisePrice(double percent) {
        this.price = this.price * (1 + percent / 100);
        System.out.println("    [商品内部] 价格已上调 " + percent + "%，现价 " + this.price + " 元");
    }

    /**
     * 文本化商品信息：便于演示程序打印
     * @return 形如 "商品{名称='手机', 价格=2999.0}" 的描述
     */
    @Override
    public String toString() {
        return "商品{名称='" + name + "', 价格=" + price + "}";
    }
}
