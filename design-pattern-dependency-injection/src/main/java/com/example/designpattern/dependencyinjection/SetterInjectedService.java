package com.example.designpattern.dependencyinjection;

/**
 * 【依赖注入】（Dependency Injection，架构类）——变体三：setter 注入的业务实现
 * 角色：被注入方（依赖的消费者），采用"setter 注入"方式获取依赖。
 * 类结构：依赖字段 repository 可变（非 final），通过公开的 setRepository() 方法
 *         在对象创建之后补入；由 DependencyInjectionDemo 先 new 出对象再调用 setter。
 * 设计思路：setter 注入适合"依赖可选、运行期可能更换"的场景——
 *         对象可以先创建，依赖后补；缺点是依赖不是强制的，
 *         忘了调用 setter 就会在使用时抛 NullPointerException（NPE，空指针异常：
 *         对空引用调用方法导致的运行时错误），且依赖可能被中途篡改。
 * 适用场景：Spring 中 @Autowired 加在 setter 方法上的注入方式；可选依赖注入。
 * 通俗理解：就像"人到工位后自己打电话领电脑"——人（对象）先上岗，
 *         发现缺电脑（依赖）再打电话让后勤送来（调用 setter）；
 *         万一忘了打电话，要用电脑干活时才抓瞎（NPE）。
 */
public class SetterInjectedService implements UserService {

    /** 依赖字段：可变（非 final），通过 setter 在对象创建后补入（setter 注入的典型特征） */
    private UserRepository repository;

    /**
     * setter 注入入口：对象创建后，由外部通过本方法把依赖补进来
     * @param repository 存储层依赖（接口类型，面向接口编程）
     */
    public void setRepository(UserRepository repository) {
        System.out.println("    [业务层·setter 注入] 依赖通过 setter 补入：" + repository.getClass().getSimpleName());
        this.repository = repository;
    }

    /**
     * 注册用户：执行业务逻辑前先检查依赖是否已通过 setter 补入
     * @param user 待注册的用户实体
     * @throws IllegalStateException 忘记调用 setRepository 时抛出（setter 注入的固有风险）
     */
    @Override
    public void register(User user) {
        if (repository == null) {
            throw new IllegalStateException("依赖未注入：请先调用 setRepository(...)（setter 注入容易忘记补依赖）");
        }
        System.out.println("    [业务层·setter 注入] 校验并登记 " + user + "（依赖在对象创建后才补入）");
        repository.save(user);
    }
}
