package com.example.designpattern.cqrs;

/**
 * 【命令查询职责分离模式】（CQRS，架构类）——读侧模型：用户视图，专门为查询展示打造的投影
 * 意图：承载查询要返回的数据，结构以"好读"为目标设计，与写侧模型不必一致。
 * 角色：读侧模型（Read Model，也叫投影：把原始数据按查询需要"投影"成另一种形状），CQRS 两套模型之一。
 * 类结构：被 UserCommandService 在写操作后同步生成、存入 UserReadRepository（模拟读库）；
 *         被 UserQueryService 读取返回给调用方。
 * 设计思路：读侧不存原始年龄（int），而是预先算好"年龄段"（String）——把计算前置到写入时，
 *         查询侧按年龄段筛选就不用现算，查询更快；这就是"读写模型按各自需求分别设计"的典型例子。
 * 适用场景：列表页/详情页/报表等查询展示；真实框架对照 Elasticsearch 索引（专为查询建的结构）、
 *          MySQL 读写分离中的只读从库。
 * 通俗理解：读侧模型就是仓库门口的展示牌——顾客只关心"这人是青年还是老年"（年龄段），
 *         没人关心具体出生年月；展示牌按顾客想看的格式提前做好，看一眼就走，不用现场算。
 */
public class UserView {

    /** 用户编号 */
    private final int id;
    /** 姓名 */
    private final String name;
    /** 年龄段：未成年/青年/中年/老年（查询展示专用字段，写侧模型里没有） */
    private final String ageGroup;

    /**
     * 构造读侧用户视图
     * @param id       用户编号
     * @param name     姓名
     * @param ageGroup 年龄段
     */
    public UserView(int id, String name, String ageGroup) {
        this.id = id;
        this.name = name;
        this.ageGroup = ageGroup;
    }

    /**
     * 读取用户编号
     * @return 用户编号
     */
    public int getId() {
        return id;
    }

    /**
     * 读取姓名
     * @return 姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 读取年龄段
     * @return 年龄段（未成年/青年/中年/老年）
     */
    public String getAgeGroup() {
        return ageGroup;
    }

    /**
     * 根据写侧实体生成读侧投影：把"年龄数字"换算成"年龄段文字"（投影动作）
     * @param user 写侧用户实体
     * @return 对应的读侧用户视图
     */
    public static UserView from(User user) {
        return new UserView(user.getId(), user.getName(), ageGroupOf(user.getAge()));
    }

    /**
     * 年龄段换算业务规则：把具体年龄归入年龄段
     * @param age 年龄
     * @return 年龄段文字：未成年/青年/中年/老年
     */
    public static String ageGroupOf(int age) {
        if (age < 18) {
            return "未成年";
        }
        if (age < 40) {
            return "青年";
        }
        if (age < 60) {
            return "中年";
        }
        return "老年";
    }
}
