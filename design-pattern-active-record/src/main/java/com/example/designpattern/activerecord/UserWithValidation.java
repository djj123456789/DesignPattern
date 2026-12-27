package com.example.designpattern.activerecord;

/**
 * 【活动记录】（Active Record，架构类）——变体二：带校验的活动记录（保存前先校验数据合法性）
 * 角色：活动记录（ActiveRecord）的具体变体——在继承的基础上增强行为。
 * 类结构：继承 User，覆写 save()——先做两项校验（姓名非空、年龄在 0~150 之间），
 *         校验通过才调用 super.save() 交给父类完成真正的插入；
 *         被 ActiveRecordDemo 演示"合法数据入库、非法数据被拦下"。
 * 设计思路：继承让"行为增强"变得简单——子类在父类行为前后插入自己的逻辑
 *         （模板方法模式的味道：父类定流程，子类补细节）；
 *         校验放在实体内部的好处是：无论谁调用 save()，校验都不会被绕过
 *         （数据入口只有这一个），保证进库的数据一定合法。
 * 适用场景：Rails 的 validates :name, presence: true 等声明式校验即此思路；
 *         MyBatis-Plus 实体上也可加 @TableField 等约束配合校验框架。
 * 通俗理解：就像"带门禁的档案柜"——普通档案（User）直接往里放（save）；
 *         带校验的档案（UserWithValidation）进柜前要先过安检（校验姓名非空、年龄合法），
 *         不合格的一律拦在柜外。
 */
public class UserWithValidation extends User {

    /**
     * 构造带校验的用户（字段本身先不过滤，等 save() 时统一校验）
     * @param name 用户名称（可能为空，交由 save() 校验拦截）
     * @param age  用户年龄（可能非法，交由 save() 校验拦截）
     */
    public UserWithValidation(String name, int age) {
        super(name, age);
    }

    /**
     * 覆写保存：先校验（姓名非空、年龄 0~150），通过后才交给父类真正入库
     * @throws IllegalArgumentException 姓名为空或年龄不合法时抛出（数据不入库）
     */
    @Override
    public void save() {
        // 校验一：姓名不能为空（含纯空格）
        if (getName() == null || getName().trim().isEmpty()) {
            throw new IllegalArgumentException("校验失败：姓名不能为空");
        }
        // 校验二：年龄必须在 0~150 之间
        if (getAge() < 0 || getAge() > 150) {
            throw new IllegalArgumentException("校验失败：年龄不合法（" + getAge() + "），应在 0~150 之间");
        }
        System.out.println("    [带校验的活动记录] " + getName() + " 校验通过（姓名非空、年龄合法），交给父类保存");
        // 校验全部通过，调用父类 save() 完成真正的插入（行为增强：父类行为 + 前置校验）
        super.save();
    }
}
