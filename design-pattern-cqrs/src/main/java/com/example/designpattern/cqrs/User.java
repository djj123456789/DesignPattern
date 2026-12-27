package com.example.designpattern.cqrs;

/**
 * 【命令查询职责分离模式】（CQRS，架构类；白话：CQRS = 写数据走一条路，读数据走另一条路，两条路的"账本格式"可以不一样）
 * ——写侧实体：用户，命令操作（增/改）的载体
 * 意图：承载写操作要修改的数据，结构以"好写"为目标设计。
 * 角色：写侧模型（Write Model），CQRS 两套模型之一。
 * 类结构：被 UserCommandService 创建与修改、存入 UserWriteRepository（模拟写库）；
 *         与读侧模型 UserView 结构不同（写侧存 int 年龄，读侧存 String 年龄段）。
 * 设计思路：传统做法读写共用一套模型——写的时候字段要完整，读的时候又常常需要
 *         聚合结果（join、汇总），两边需求互相迁就，模型越改越臃肿；
 *         CQRS 让写侧模型专心服务"命令"（修改数据的操作），字段以原始、完整为准则。
 * 适用场景：读写模型差异大、读写负载不平衡的系统；
 *          Spring 对照：微服务里写服务操作主库（关系型数据库）、读服务查 Elasticsearch。
 * 通俗理解：写侧实体就是仓库入库登记本——只记原始事实（id/姓名/年龄），
 *         怎么记方便入库就怎么记；而门口给顾客看的展示牌（读侧 UserView）格式另说。
 */
public class User {

    /** 用户编号 */
    private final int id;
    /** 姓名 */
    private final String name;
    /** 年龄：命令可以修改它，所以不是 final */
    private int age;

    /**
     * 构造写侧用户实体
     * @param id   用户编号
     * @param name 姓名
     * @param age  年龄
     */
    public User(int id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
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
     * 读取年龄
     * @return 年龄
     */
    public int getAge() {
        return age;
    }

    /**
     * 修改年龄（仅供命令服务调用：写侧模型的变更必须走命令入口）
     * @param age 新的年龄
     */
    public void setAge(int age) {
        this.age = age;
    }
}
