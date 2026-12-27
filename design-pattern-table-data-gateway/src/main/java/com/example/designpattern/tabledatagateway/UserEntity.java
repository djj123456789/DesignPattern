package com.example.designpattern.tabledatagateway;

/**
 * 【表数据网关模式】(Table Data Gateway,数据访问类)——变体二(Data Mapper)的实体:纯数据载体,含类型化字段与 getter
 * 角色:实体(Entity/DTO)——Data Mapper 把行数据翻译成的对象
 * 类结构:只含 id/name/age 三个类型化字段与 getter/toString,无任何存取与业务逻辑;
 *         由 UserMapper 从 Map 行数据翻译而来。
 * 设计思路:与网关返回的裸 Map 对比——实体有类型:字段是 int/String,getter 返回明确类型,
 *         属性名写错编译器直接报错(编译期安全);代价是每张表要多写一个实体类和一层映射代码
 *         (这就是 Data Mapper 的职责所在)。
 * 适用场景:领域模型较复杂、希望类型安全的系统(MyBatis resultType 映射的 POJO 即此类)。
 * 通俗理解:网关递给你"手写单据"(Map,看错栏位名就出岔子),Data Mapper 则把单据誊成
 *         "打印表格"(实体,栏目固定、类型明确),誊写过程就是映射。
 */
public class UserEntity {

    /** 主键 */
    private final int id;

    /** 姓名 */
    private final String name;

    /** 年龄 */
    private final int age;

    /**
     * 创建用户实体
     * @param id 主键
     * @param name 姓名
     * @param age 年龄
     */
    public UserEntity(int id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
    }

    /**
     * 获取主键
     * @return id(明确的 int 类型,不需要强转)
     */
    public int getId() {
        return id;
    }

    /**
     * 获取姓名
     * @return name(明确的 String 类型)
     */
    public String getName() {
        return name;
    }

    /**
     * 获取年龄
     * @return age(明确的 int 类型)
     */
    public int getAge() {
        return age;
    }

    /**
     * 实体文字描述(展示用)
     * @return 形如 "UserEntity{id=1, name='张三', age=20}"
     */
    @Override
    public String toString() {
        return "UserEntity{id=" + id + ", name='" + name + "', age=" + age + "}";
    }
}
