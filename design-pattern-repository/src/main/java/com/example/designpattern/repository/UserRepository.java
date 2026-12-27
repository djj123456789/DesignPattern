package com.example.designpattern.repository;

import java.util.List;

/**
 * 【仓储模式】（Repository，架构/持久层常用模式）——用户仓储接口：像集合一样的持久层入口
 * <p>
 * 职责：定义客户端存取用户的统一入口，把"集合 + 查询逻辑"抽象成一套与具体存储无关的方法。
 * <p>
 * 角色：仓储接口（Repository）——本模式的核心角色，客户端唯一依赖的抽象。
 * <p>
 * 类结构：本接口刻意设计成"像集合一样的接口"——
 * add 对应集合的增、remove 对应集合的删、findXxx 对应"带条件的取"，
 * 客户端只面对这套接口，不关心数据实际存在 ArrayList、数据库还是缓存里。
 * <p>
 * 设计思路：把"在集合上反复写 for 循环找数据"的查询逻辑从客户端搬进仓储对象内部，
 * 客户端只描述"我要什么"（按 id 查、按名字查……），不关心"怎么找"（遍历还是 SQL）；
 * 换存储实现（内存换成数据库）时客户端一行都不用改——
 * 这正是仓储模式"持久层细节封装"的核心价值。
 * <p>
 * 适用场景：业务层需要与数据存储解耦、存储介质可能迁移（内存 → 数据库 → 缓存）的场景；
 * 对应 Spring Data JPA 的 Repository 接口、MyBatis 的 Mapper 接口等。
 * <p>
 * 通俗理解：图书馆借书处的"统一服务窗口"——读者只对窗口说"我要《三国演义》"（findByName），
 * 至于管理员是翻书架找还是查电脑找（查询逻辑），读者完全不关心；
 * 哪天图书馆换成全自动机器（换成数据库），读者对窗口说话的方式还是不变。
 */
public interface UserRepository {

    /**
     * 新增用户：把实体加入仓储（对应集合的 add 操作）
     * @param user 待新增的用户实体
     */
    void add(User user);

    /**
     * 按主键删除用户：移除指定编号的用户（对应集合的 remove 操作）
     * @param id 待删除的用户编号
     * @return 删除成功返回 true；不存在该编号返回 false
     */
    boolean remove(int id);

    /**
     * 按主键查询用户：查找指定编号的用户（对应"拿着钥匙直接取"）
     * @param id 用户编号
     * @return 匹配的用户实体；不存在返回 null
     */
    User findById(int id);

    /**
     * 按姓名查询用户：查找所有同名用户（查询条件是一个普通字段）
     * @param name 用户姓名
     * @return 匹配的用户实体列表；没有匹配返回空列表
     */
    List<User> findByName(String name);

    /**
     * 按年龄条件查询用户：查找年龄大于指定值的全部用户（演示"带条件的查询"）
     * @param age 年龄下限（不含）
     * @return 年龄大于该值的用户实体列表；没有匹配返回空列表
     */
    List<User> findByAgeGreaterThan(int age);

    /**
     * 查询全部用户：返回仓储中的全部实体（对应"遍历整个集合"）
     * @return 全部用户实体列表
     */
    List<User> findAll();
}
