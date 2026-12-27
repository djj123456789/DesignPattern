package com.example.designpattern.queryobject;

import java.util.ArrayList;
import java.util.List;

/**
 * 【查询对象模式】（Query Object，架构类）——仓库：内存里持有用户集合，按查询对象执行筛选
 * 意图：把"数据放在哪、怎么遍历"的查询逻辑与"按什么条件查"的条件定义彻底分开。
 * 角色：查询执行者（Executor/Repository），查询对象模式中负责执行筛选的一方。
 * 类结构：组合持有 List&lt;User&gt; 内存数据；被 QueryObjectDemo 添加数据后调用
 *         find(Query) 返回命中集合。
 * 设计思路：仓库只认得"查询对象"这一种入口，不关心里面装了几个条件——将来查询对象
 *         怎么扩展（加新条件字段），仓库的遍历逻辑一行都不用改；
 *         查询逻辑集中一处，也便于将来换成数据库实现（替换实现时调用方无感）。
 * 适用场景：内存数据筛选教学；真实框架对照 Spring Data 的 Repository、
 *          JPA 的 EntityManager 等"按条件查询"的入口。
 * 通俗理解：仓库就是人事档案室——它只负责"拿着条件单逐张核对卡片、把命中的挑出来"；
 *         条件单（Query）是另一个人开的，档案室不管单子怎么开，只管照单挑人。
 */
public class UserRepository {

    /** 内存用户表：模拟数据库中的一张用户表 */
    private final List<User> users = new ArrayList<User>();

    /**
     * 添加一个用户到仓库（模拟数据库插入）
     * @param user 要添加的用户
     */
    public void add(User user) {
        users.add(user);
    }

    /**
     * 按查询对象筛选用户：遍历全部数据，逐个用查询对象判断是否命中
     * @param query 查询对象（封装了要满足的条件）
     * @return 命中的用户列表（没命中任何用户时返回空列表，而不是 null）
     */
    public List<User> find(Query query) {
        // 传统 for 循环逐个判断，初学者最容易看清"筛选"的完整过程；
        // 查询逻辑（怎么筛）在本方法、查询条件（筛什么）在 query 对象里——两者解耦
        List<User> result = new ArrayList<User>();
        for (User user : users) {
            if (query.matches(user)) {
                result.add(user);
            }
        }
        return result;
    }

    /**
     * 返回仓库中全部用户（不带任何条件）
     * @return 全部用户列表
     */
    public List<User> findAll() {
        return new ArrayList<User>(users);
    }
}
