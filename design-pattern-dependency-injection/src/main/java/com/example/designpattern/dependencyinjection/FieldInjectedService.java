package com.example.designpattern.dependencyinjection;

/**
 * 【依赖注入】（Dependency Injection，架构类）——变体二：容器自动字段注入的业务实现
 * 角色：被注入方（依赖的消费者），采用"字段注入"方式，由 MiniContainer 扫描 @Inject 注解自动注入。
 * 类结构：依赖字段 repository 上标注自定义注解 @Inject，字段不加 private final
 *         （容器要在对象创建后用反射给它赋值）；由 DependencyInjectionDemo 通过
 *         MiniContainer.create() 自动实例化并注入。
 * 设计思路：字段注入是 Spring 中最常见的写法（@Autowired 直接加在字段上）——
 *         写法最简洁，无需写构造器和 setter；但依赖由容器悄悄塞入，
 *         离开容器手动 new 出来时依赖是 null（本类 register 中做了 null 防御），
 *         且依赖关系不如构造器签名直观，故 Spring 官方更推荐构造器注入。
 * 适用场景：Spring 中 @Autowired 直接加在字段上的 Service 实现。
 * 通俗理解：就像"人到工位后，后勤把电脑直接放到桌上"——人（对象）不用伸手，
 *         后勤（容器）看到桌上贴的"缺电脑"标签（@Inject 注解），自动把电脑（依赖）放好。
 */
public class FieldInjectedService implements UserService {

    /** 依赖字段：加 @Inject 注解，声明"这个字段的值请容器帮我注入"（字段注入） */
    @Inject
    private UserRepository repository;

    /**
     * 无参构造：容器反射实例化时调用，此时依赖尚未注入（repository 还是 null）
     * 设计考量：打印一句话，让演示能看出"对象创建"与"依赖注入"是先后两个动作。
     */
    public FieldInjectedService() {
        System.out.println("    [业务层·字段注入] FieldInjectedService 被实例化（此刻依赖还是 null，等待容器注入）");
    }

    /**
     * 注册用户：执行业务逻辑前先防御性检查依赖是否已注入
     * @param user 待注册的用户实体
     * @throws IllegalStateException 依赖未注入时抛出（手动 new 而未交给容器时会发生）
     */
    @Override
    public void register(User user) {
        if (repository == null) {
            throw new IllegalStateException("依赖未注入：请通过 MiniContainer 创建本对象，而不是手动 new");
        }
        System.out.println("    [业务层·字段注入] 校验并登记 " + user + "（依赖由容器自动注入，业务代码完全无感知）");
        repository.save(user);
    }
}
