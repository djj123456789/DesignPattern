package com.example.designpattern.dependencyinjection;

/**
 * 【依赖注入】（Dependency Injection，架构类）——存储层接口（依赖的"契约"）：定义用户的存取行为
 * 角色：被依赖的抽象（依赖注入模式中"依赖"的接口形式）。
 * 类结构：被 UserRepositoryImpl 实现；被 UserServiceImpl/FieldInjectedService/
 *         SetterInjectedService 以"接口类型"引用——业务层只认识接口，不认识具体实现。
 * 设计思路：把依赖声明成接口，注入时注入的是"实现类对象"但引用类型是接口，
 *         业务对象与存储实现解耦（面向接口编程：写代码时只依赖接口约定、不依赖具体实现）——
 *         将来换存储实现，业务对象一行不改。
 * 适用场景：Spring 中 UserMapper/UserRepository 等持久层接口即此形态；
 *         MyBatis 的 Mapper 接口、Spring Data JPA 的 Repository 接口都是典型的注入目标。
 * 通俗理解：就像电源插座的标准接口——电器（业务层）只认插座接口，
 *         后面接的是火电、水电还是发电机（存储实现），电器根本不用知道。
 */
public interface UserRepository {

    /**
     * 保存用户（由实现类负责分配 id 并存入存储介质）
     * @param user 待保存的用户实体
     */
    void save(User user);

    /**
     * 按 id 查询用户
     * @param id 用户 id（由 save 时自动分配）
     * @return 命中的用户实体，未找到返回 null
     */
    User findById(int id);
}
