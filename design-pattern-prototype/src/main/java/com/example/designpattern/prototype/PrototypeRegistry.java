package com.example.designpattern.prototype;

import java.util.HashMap;
import java.util.Map;

/**
 * 【原型模式】（Prototype，创建型）——原型注册表：按 key 登记原型模板，需要新对象时按 key 克隆，客户端无需知道具体类。
 *
 * <p>角色：原型注册表（Prototype Registry），原型模式的可选角色——集中管理一组原型模板，
 * 提供"登记（register）→ 按 key 克隆（getClone）"的存取服务，让客户端与具体原型类解耦。
 *
 * <p>类结构：本类内部持有一个 Map&lt;String, Prototype&gt; 作为注册表；
 * PrototypeDemo 的 main 把 Report 与 DeepReport 两个模板分别登记到不同 key 下，
 * 随后只凭 key 调用 getClone() 克隆出对应类型的新对象——
 * 客户端全程只面对 String key 与抽象原型 Prototype，完全不接触具体类，
 * 也不需要知道某个 key 背后是浅拷贝还是深拷贝实现。
 *
 * <p>设计思路：当系统里原型种类很多时，散落的模板难以管理；
 * 注册表用"先登记、后取用"的方式把模板集中起来，用 key 屏蔽具体类型，
 * 让客户端"要什么拿什么"。注意两点：
 * 一是 getClone 返回的是每次现克隆的新对象，而不是模板本身——
 * 这样每个调用方拿到的都是独立副本，互相之间不会篡改模板状态；
 * 二是 cloneReport 返回 Object，注册表原样返回给调用方，由调用方自行强转成期望的类型。
 *
 * <p>适用场景：原型种类多、需要集中管理模板；客户端希望只凭 key（如配置项、协议号）
 * 获取不同对象，且不想依赖具体类名时；也常与工厂模式结合，替代大量"按类型 new"的分支。
 *
 * <p>通俗理解：复印机旁的"模板档案柜"——把合同模板、报表模板按编号（key）分格放好（register），
 * 谁来复印只要报个编号（getClone），柜子就从对应格子里取出原件现场复印一份新的交给他，
 * 来人既不用知道原件放在哪、也不用认识原件长什么样，拿到的永远是崭新的复印件，
 * 原件始终完好地留在柜子里。
 */
public class PrototypeRegistry {

    /**
     * 注册表存储：key → 原型模板
     * 为什么用 Map：登记与取用都需要"按 key 快速定位到唯一模板"，HashMap 的 O(1) 查找正合适；
     * 这里存的是模板本身，克隆动作发生在 getClone 时，而不是登记时。
     */
    private final Map<String, Prototype> registry = new HashMap<String, Prototype>();

    /**
     * 把一个原型模板登记到注册表中。
     * 职责：把"造好的模板"按业务 key 收纳进注册表，供后续按 key 克隆。
     *
     * @param key       登记用的业务标识（如 "周报"、"月报"），后续凭它取克隆
     * @param prototype 要登记的原型模板（任何实现 Prototype 接口的对象）
     */
    public void register(String key, Prototype prototype) {
        registry.put(key, prototype);
    }

    /**
     * 按 key 克隆一份新对象（不返回模板本身）。
     * 职责：根据 key 找到登记过的模板，调用其 cloneReport() 现场克隆出独立副本，
     * 保证每个调用方拿到的都是新对象，模板不被任何调用方修改。
     *
     * @param key 登记时使用的业务标识
     * @return 对应模板克隆出的新对象；若 key 未登记，抛出 IllegalArgumentException
     */
    public Object getClone(String key) {
        Prototype prototype = registry.get(key);        // 按 key 找到模板：找不到说明 key 未登记，属于调用方传错 key，直接抛异常明确报错
        if (prototype == null) {
            throw new IllegalArgumentException("注册表中不存在 key：" + key);
        }
        return prototype.cloneReport();                 // 现场克隆：每次调用都生成新副本，调用方之间互不影响，也保护模板不被篡改
    }

    /**
     * 查看注册表中已登记的模板数量。
     * 职责：辅助演示——让调用方直观看到注册表里收纳了几种模板。
     *
     * @return 注册表中已登记的模板个数
     */
    public int getRegisteredCount() {
        return registry.size();
    }
}
