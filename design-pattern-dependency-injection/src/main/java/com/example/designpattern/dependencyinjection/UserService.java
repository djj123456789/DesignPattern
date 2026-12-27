package com.example.designpattern.dependencyinjection;

/**
 * 【依赖注入】（Dependency Injection，架构类）——业务层接口（被注入方）：定义用户注册业务
 * 角色：被注入方（依赖的消费者），依赖注入模式的核心角色之一。
 * 类结构：被 UserServiceImpl（构造注入）/FieldInjectedService（容器字段注入）/
 *         SetterInjectedService（setter 注入）三个变体实现——同一个接口，
 *         演示三种不同的"依赖补给方式"。
 * 设计思路：业务接口只声明"做什么"（register），不声明"依赖怎么来"；
 *         依赖的获取方式完全交给实现类选择（构造器收、字段等容器、setter 收），
 *         这就是依赖注入的灵活性——装配方式可变，业务契约不变。
 * 适用场景：Spring 中 Service 接口即此形态，注入方式（构造/setter/字段）由实现类决定。
 * 通俗理解：就像"办理业务"的窗口——顾客只关心"能办"（register），
 *         至于窗口后面的电脑（依赖）是领导配的、自己领的还是后勤送的，顾客不需要知道。
 */
public interface UserService {

    /**
     * 注册用户：完成业务逻辑后调用存储层保存
     * @param user 待注册的用户实体
     */
    void register(User user);
}
