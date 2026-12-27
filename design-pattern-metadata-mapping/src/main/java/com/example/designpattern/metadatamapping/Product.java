package com.example.designpattern.metadatamapping;

/**
 * 【元数据映射模式】(Metadata Mapping,PoEAA 架构类)——商品实体:第二个实体,证明映射器"通用、可复用"
 * 角色:实体(Entity)——第二个映射对象,与 User 并列,共同验证映射器通用性。
 * 类结构:sku→sku_code、title→product_title、price→sale_price 三处字段-列对照,
 *         字段类型各不相同(long/String/double),演示反射映射对不同类型字段一视同仁。
 * 设计思路:手动映射方案(ManualUserMapper)每来一个新实体就要重写一套 get/set 对照代码;
 *         元数据映射方案只需给字段贴注解,映射器零改动——"规则进元数据、逻辑通用化"的红利在此兑现。
 * 适用场景:任何"多实体、多列、字段名与列名不一致"的持久层项目;实体越多,通用映射器省下的重复代码越多。
 * 通俗理解:换了一辆新车(新实体)——不需要重新培训司机(重写映射器),
 *         只需在新车的挡杆上贴好标签(注解),老司机按挡位表照开不误。
 */
public class Product {

    /** 商品 SKU 编号(SKU:库存量单位):对应列 sku_code;long 类型与 User 的 int 不同,验证映射器与类型无关 */
    @ColumnMapping("sku_code")
    private long sku;

    /** 商品标题:对应列 product_title */
    @ColumnMapping("product_title")
    private String title;

    /** 商品售价:对应列 sale_price,double 类型 */
    @ColumnMapping("sale_price")
    private double price;

    /**
     * 无参构造:反射创建实例(fromRow)需要它
     */
    public Product() {
    }

    /**
     * 全参构造:一次填好全部字段
     * @param sku 商品 SKU 编号
     * @param title 商品标题
     * @param price 商品售价(元)
     */
    public Product(long sku, String title, double price) {
        this.sku = sku;
        this.title = title;
        this.price = price;
    }

    /**
     * 获取商品 SKU 编号
     * @return 商品 SKU 编号
     */
    public long getSku() {
        return sku;
    }

    /**
     * 设置商品 SKU 编号
     * @param sku 新的商品 SKU 编号
     */
    public void setSku(long sku) {
        this.sku = sku;
    }

    /**
     * 获取商品标题
     * @return 商品标题
     */
    public String getTitle() {
        return title;
    }

    /**
     * 设置商品标题
     * @param title 新的商品标题
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * 获取商品售价
     * @return 商品售价(元)
     */
    public double getPrice() {
        return price;
    }

    /**
     * 设置商品售价
     * @param price 新的商品售价(元)
     */
    public void setPrice(double price) {
        this.price = price;
    }

    /**
     * 重写 toString:便于演示时打印商品实体、比对"往返映射"结果
     * @return 形如 Product[sku=10086, title=机械键盘, price=399.0元] 的字符串
     */
    @Override
    public String toString() {
        return "Product[sku=" + sku + ", title=" + title + ", price=" + price + "元]";
    }
}
