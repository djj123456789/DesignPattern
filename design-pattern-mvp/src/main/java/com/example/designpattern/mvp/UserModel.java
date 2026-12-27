package com.example.designpattern.mvp;

import java.util.HashMap;
import java.util.Map;

/**
 * 【模型-视图-表现器模式】（MVP，架构类）——模型：持有用户数据与业务逻辑（年龄分组、等级计算）
 * 意图：作为数据与业务逻辑的家，不接触任何界面细节。
 * 角色：模型（Model），MVP 三大角色之一。
 * 类结构：内部 Map&lt;Integer, User&gt; 模拟用户表；被表现器 UserPresenter 调取数据与业务计算；
 *         被 ConsoleUserView 通过表现器间接看到结果——模型不认识视图。
 * 设计思路：业务逻辑（年龄段、等级）全部收在模型层，表现器不做业务、视图更不做——
 *         同一套业务规则换界面（网页/手机/控制台）都能复用；
 *         模型不知道表现器和视图的存在，属于"最稳定的一层"。
 * 适用场景：任何需要业务规则（等级/折扣/状态换算）与界面分离的功能；
 *          Spring 对照：Service 层承载业务逻辑，是 Spring 应用的模型层。
 * 通俗理解：模型就是后厨——菜谱（业务规则）都在后厨，食材（数据）也归后厨管；
 *         服务员（表现器）来报菜名取菜，从不会替后厨决定这道菜该怎么做。
 */
public class UserModel {

    /** 模拟用户表：id → 用户实体 */
    private final Map<Integer, User> users = new HashMap<Integer, User>();

    /**
     * 构造模型并预置演示数据（3 个不同年龄段的用户，便于展示不同等级）
     */
    public UserModel() {
        users.put(1, new User(1, "张三", 25));
        users.put(2, new User(2, "李四", 45));
        users.put(3, new User(3, "王大爷", 62));
    }

    /**
     * 按 id 查询用户（供表现器调用，视图不直接调本方法）
     * @param id 用户编号
     * @return 用户实体；不存在时返回 null
     */
    public User findUserById(int id) {
        return users.get(id);
    }

    /**
     * 业务逻辑一：年龄段分组——把具体年龄归入年龄段（业务规则放在模型层）
     * @param age 年龄
     * @return 年龄段文字：未成年/青年/中年/老年
     */
    public String ageGroupOf(int age) {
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

    /**
     * 业务逻辑二：会员等级计算——按年龄定等级（同样是模型层的业务规则）
     * @param age 年龄
     * @return 会员等级：青铜/白银/黄金/钻石
     */
    public String levelOf(int age) {
        if (age < 18) {
            return "青铜";
        }
        if (age < 40) {
            return "白银";
        }
        if (age < 60) {
            return "黄金";
        }
        return "钻石";
    }
}
