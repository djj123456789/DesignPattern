package com.example.designpattern.cqrs;

import java.util.List;

/**
 * 【命令查询职责分离模式】（CQRS，架构类）——查询服务：只读读库，为展示提供数据
 * 意图：作为读操作（查询：findViewById/queryByAgeGroup）的唯一入口，绝不修改任何数据。
 * 角色：查询服务（Query Service），CQRS 应用层按职责拆分的两半之一。
 * 类结构：组合持有读仓库 UserReadRepository；被 CqrsDemo 调用查询单个用户与按年龄段筛选。
 * 设计思路：查询服务只依赖读库、只提供读方法，天然无副作用（调用不会改数据）；
 *         因为读侧模型已经"预加工"好（带年龄段），查询方法可以非常薄、非常快。
 * 适用场景：页面渲染、报表、搜索等纯读场景；
 *          Spring 对照：微服务里独立的查询服务（读服务）查询 Elasticsearch/从库。
 * 通俗理解：查询服务就是展示区导购——只负责从货架上拿货（读库）给顾客看，
 *         绝不动货架背后的登记本（写库）；货架上没有的，如实说没有（返回 null）。
 */
public class UserQueryService {

    /** 读仓库：查询数据的唯一来源（模拟读库） */
    private final UserReadRepository readRepository;

    /**
     * 构造查询服务：注入读仓库
     * @param readRepository 读仓库
     */
    public UserQueryService(UserReadRepository readRepository) {
        this.readRepository = readRepository;
    }

    /**
     * 按 id 查询用户视图
     * @param id 用户编号
     * @return 读侧用户视图；不存在时返回 null（查询侧只读，返回 null 表示"没有"，不产生任何副作用）
     */
    public UserView findViewById(int id) {
        return readRepository.findById(id);
    }

    /**
     * 按年龄段查询用户视图列表
     * @param ageGroup 年龄段（如"青年"/"老年"）
     * @return 该年龄段的全部用户视图（没有则返回空列表）
     */
    public List<UserView> queryByAgeGroup(String ageGroup) {
        return readRepository.queryByAgeGroup(ageGroup);
    }
}
