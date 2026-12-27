package com.example.designpattern.cqrs;

/**
 * 【命令查询职责分离模式】（CQRS，架构类）——命令服务：处理"改数据"的命令，并把变更同步投影到读库
 * 意图：作为写操作（命令：createUser/updateUserAge）的唯一入口，命令完成后负责刷新读侧投影。
 * 角色：命令服务（Command Service），CQRS 应用层按职责拆分的两半之一。
 * 类结构：组合持有写仓库 UserWriteRepository 与读仓库 UserReadRepository；
 *         被 CqrsDemo 调用执行创建用户与修改年龄两条命令。
 * 设计思路：命令服务是"改数据"的唯一入口，保证写操作集中、可控；
 *         每次命令成功后同步更新读侧投影（本教学示例用同步调用模拟；
 *         真实系统通常通过事件总线/消息队列异步同步——写库先落数据、发事件，
 *         读侧订阅事件再重建投影，最终一致）。
 * 适用场景：真实框架对照 Axon Framework（事件溯源 + CQRS）、微服务里写服务通过
 *          MQ 同步读服务的场景。
 * 通俗理解：命令服务就是仓库的入库管理员——只有他能改登记本（写库），
 *         每次改完顺手把展示区（读库）的牌子也换新；大仓库人手多时，
 *         他会把"牌子该换了"写成纸条（事件）交给别人去换（异步同步）。
 */
public class UserCommandService {

    /** 写仓库：命令落地的目标（模拟写库） */
    private final UserWriteRepository writeRepository;

    /** 读仓库：命令成功后要同步的投影（模拟读库） */
    private final UserReadRepository readRepository;

    /**
     * 构造命令服务：注入写仓库与读仓库
     * @param writeRepository 写仓库
     * @param readRepository  读仓库
     */
    public UserCommandService(UserWriteRepository writeRepository, UserReadRepository readRepository) {
        this.writeRepository = writeRepository;
        this.readRepository = readRepository;
    }

    /**
     * 创建用户命令：写入写库，并同步生成读侧投影
     * @param id   用户编号
     * @param name 姓名
     * @param age  年龄
     * @return 创建成功的写侧用户实体
     */
    public User createUser(int id, String name, int age) {
        User user = new User(id, name, age);
        // 第一步：命令落在写库（写侧模型 User，存原始年龄）
        writeRepository.save(user);
        // 第二步：同步投影到读库（读侧模型 UserView，年龄换算成年龄段）
        // 真实系统里这一步改成"发事件异步同步"，这里同步调用是为了演示直观
        readRepository.save(UserView.from(user));
        return user;
    }

    /**
     * 修改年龄命令：更新写库，并重新投影到读库（读侧年龄段随之重算）
     * @param id     用户编号
     * @param newAge 新的年龄
     */
    public void updateUserAge(int id, int newAge) {
        User user = writeRepository.findById(id);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在，无法执行命令：id=" + id);
        }
        // 第一步：修改写库中的写侧模型
        user.setAge(newAge);
        writeRepository.save(user);
        // 第二步：重新投影——年龄变了，读侧的年龄段也要跟着重算；
        // 注意：读侧只关心"哪个年龄段"，用户从青年变老年，读侧字段从"青年"变成"老年"
        readRepository.save(UserView.from(user));
    }
}
