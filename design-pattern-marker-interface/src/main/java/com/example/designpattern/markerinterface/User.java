package com.example.designpattern.markerinterface;

/**
 * 【标记接口模式】（Marker Interface，架构类）——被标记的实体：注册用户，实现 Persistable 获得"可持久化"标签
 * 意图：通过 implements Persistable 声明"我这种对象可以保存"，让框架代码能够识别并处理它。
 * 角色：被标记者（Marked Class），标记接口模式中的"贴了标签的类"。
 * 类结构：实现空的 Persistable 接口；被 PersistenceService.save/saveStrict 识别后执行保存；
 *         与不实现标记接口的 Guest 形成正反对照。
 * 设计思路：User 不需要多写任何方法（接口是空的），只是"报个名"就获得了能力；
 *         能力识别逻辑（谁可以保存）全部集中在 PersistenceService 一处，
 *         新增可持久化类型只需多写一句 implements，服务代码不用改。
 * 适用场景：需要被框架自动识别、批量处理的实体；
 *          JDK 对照：实现 Serializable 的类即可被 ObjectOutputStream 序列化。
 * 通俗理解：User 就是行李上贴了"易碎品"标签的箱子——箱子本身没变，
 *         但整个流程（搬运、安检）都因为这张标签而区别对待它。
 */
public class User implements Persistable {

    /** 用户编号 */
    private final int id;
    /** 用户姓名 */
    private final String name;

    /**
     * 构造注册用户
     * @param id   用户编号
     * @param name 用户姓名
     */
    public User(int id, String name) {
        this.id = id;
        this.name = name;
    }

    /**
     * 读取用户编号
     * @return 用户编号
     */
    public int getId() {
        return id;
    }

    /**
     * 读取用户姓名
     * @return 用户姓名
     */
    public String getName() {
        return name;
    }
}
