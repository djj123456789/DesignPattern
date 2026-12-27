package com.example.designpattern.markerinterface;

/**
 * 【标记接口模式】（Marker Interface，架构类）——持久化服务：只保存带"可持久化"标签的对象
 * 意图：用标记接口识别对象是否允许保存，把"能不能存"的规则集中一处。
 * 角色：标记识别者（Marker Checker），标记接口模式中读取标签的一方。
 * 类结构：提供 save(Object) 与 saveStrict(Persistable) 两种保存入口（两种识别变体）；
 *         被 MarkerInterfaceDemo 演示——User 保存成功、Guest 被拒绝。
 * 设计思路：变体一 save(Object) 用 instanceof 做运行时检查（运行时：程序运行起来之后）；
 *         变体二 saveStrict(Persistable) 把检查提前到编译期——参数类型直接限定为
 *         标记接口，传 Guest 根本编译不过（编译期：代码还没运行、翻译成字节码的阶段就检查）。
 *         两种变体说明标记接口同时握有两道防线。
 * 适用场景：框架层对外提供的"只收某种能力对象"的 API；
 *          JDK 对照：ObjectOutputStream.writeObject 只接受 Serializable 对象。
 * 通俗理解：本类就是行李传送带入口的安检员——变体一是"搬起来先看一眼标签"（运行时检查），
 *         变体二是"没贴标签的箱子压根进不了传送带"（编译期检查），两道关都把没标签的挡住。
 */
public class PersistenceService {

    /**
     * 保存入口（变体一：运行时 instanceof 检查）
     * 思路：参数声明为最宽泛的 Object，任何对象都能传进来，
     *      是否允许保存由方法体内的 instanceof（判断对象是不是某个类型的运算符）在运行时把关。
     * @param obj 要尝试保存的任意对象
     */
    public void save(Object obj) {
        // instanceof 运行时检查：对象实现过 Persistable 接口才给保存
        if (obj instanceof Persistable) {
            System.out.println("[save] 通过检查：'" + describe(obj) + "' 带有 Persistable 标记，保存成功（模拟写入数据库）");
        } else {
            System.out.println("[save] 检查不通过：'" + describe(obj) + "' 没有 Persistable 标记，拒绝保存（运行时拦截）");
        }
    }

    /**
     * 保存入口（变体二：编译期类型检查）
     * 思路：参数类型直接声明为标记接口 Persistable——编译器保证传进来的
     *      一定是实现了该接口的对象，方法体内连 instanceof 都不用写；
     *      想传 Guest 会在编译阶段就报错（编译期拦截），运行时根本没有"传错"的可能。
     * @param persistable 已经实现 Persistable 标记接口的对象（类型上保证可持久化）
     */
    public void saveStrict(Persistable persistable) {
        // 无需任何运行时判断：参数类型 Persistable 已经由编译器把过关，
        // 能走到这里的对象必然带标签——这就是标记接口"编译期类型检查"的价值
        System.out.println("[saveStrict] 编译期已把关：'" + describe(persistable) + "' 是 Persistable 类型，保存成功（模拟写入数据库）");
    }

    /**
     * 生成对象的可读描述（教学演示用，真实框架中通常直接调用对象的 toString）
     * @param obj 要描述的对象
     * @return 对象的简要描述文字
     */
    private String describe(Object obj) {
        if (obj instanceof User) {
            User user = (User) obj;
            return "用户 id=" + user.getId() + "，姓名=" + user.getName();
        }
        if (obj instanceof Guest) {
            return "访客 昵称=" + ((Guest) obj).getNickname();
        }
        return String.valueOf(obj);
    }
}
