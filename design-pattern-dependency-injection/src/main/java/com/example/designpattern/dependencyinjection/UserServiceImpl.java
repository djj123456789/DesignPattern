package com.example.designpattern.dependencyinjection;

/**
 * 【依赖注入】（Dependency Injection，架构类）——变体一：构造器注入（手动注入）的业务实现
 * 角色：被注入方（依赖的消费者），采用"构造器注入"方式获取依赖。
 * 类结构：依赖字段 private final UserRepository repository，通过构造器一次传入；
 *         由 DependencyInjectionDemo 手动 new UserRepositoryImpl 后经构造器传入。
 * 设计思路：构造器注入是 Spring 官方最推荐的注入方式——
 *         1. private final 保证依赖不可变、天然线程安全；
 *         2. 依赖缺失时编译期直接报错（new UserServiceImpl() 少参数无法通过编译），
 *            依赖完整性问题提前到编译期暴露；
 *         3. 依赖关系一目了然（看构造器签名就知道这个类需要哪些依赖）。
 *         缺点：依赖多了构造器参数变长，且不支持循环依赖（A 依赖 B、B 又依赖 A 的死结）。
 * 适用场景：Spring 构造器注入（@Autowired 加在构造器上，或仅有一个构造器时自动注入）；
 *         Google Guice 也以构造器注入为默认推荐。
 * 通俗理解：就像"入职时把工位配齐"——人一报到（对象一创建），电脑、工牌（依赖）
 *         一次性全给到位，缺一样人根本进不了门（编译期报错），之后谁也换不掉（final 不可变）。
 */
public class UserServiceImpl implements UserService {

    /** 依赖字段：接口类型 + private final——依赖在构造时一次性传入，之后不可更换（构造器注入的典型特征） */
    private final UserRepository repository;

    /**
     * 构造器注入入口：创建本对象时，必须把 UserRepository 依赖传进来
     * @param repository 存储层依赖（接口类型，面向接口编程）
     */
    public UserServiceImpl(UserRepository repository) {
        this.repository = repository;
    }

    /**
     * 注册用户：执行简要业务逻辑后委托存储层保存
     * @param user 待注册的用户实体
     */
    @Override
    public void register(User user) {
        System.out.println("    [业务层·构造注入] 校验并登记 " + user + "（依赖在构造时已注入，随取随用）");
        repository.save(user);
    }
}
