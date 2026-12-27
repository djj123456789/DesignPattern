package com.example.designpattern.identitymap;

/**
 * 【身份映射】（Identity Map，架构类）——对照变体：无身份映射的朴素查找器（每次查库、每次新对象）
 * 角色：查找器（Finder），作为"没有身份映射"的反面参照。
 * 类结构：只持有 MockDatabase，findById 直接查库、不做任何缓存；
 *         被 IdentityMapDemo 用作对照组，凸显身份映射的两个价值——
 *         少查库（性能）与同一实例（身份一致）。
 * 设计思路：没有身份映射时，每次 findById 都真实查库，
 *         且数据库每次"装载"都构造新对象——同一 id 查询两次会得到两个内容相同
 *         但身份（内存地址）不同的对象；内容相同不代表身份相同，
 *         业务代码若依赖对象身份（如修改后依赖引用传递）就会产生隐蔽 bug。
 * 适用场景：对照生产环境中"每次查询都 new 新对象"的朴素实现，
 *         以及那些绕开一级缓存直接发 SQL 的查询路径。
 * 通俗理解：就像"没有登记本的接待员"——访客问一次，他就打电话核实一次（每次查库），
 *         哪怕同一个人问两遍；而且每次核实都从资料里复印一份新简历（新对象），
 *         同一访客手里有两份内容一样但纸张不同的简历（身份不同）。
 */
public class NaiveUserFinder {

    /** 真实数据源：模拟数据库 */
    private final MockDatabase database;

    /**
     * 构造朴素查找器：绑定一个模拟数据库
     * @param database 真实数据源（模拟数据库）
     */
    public NaiveUserFinder(MockDatabase database) {
        this.database = database;
    }

    /**
     * 按主键查找实体：不做任何缓存，每次都直接查库
     * @param id 实体主键
     * @return 数据库新装载出的实体实例（每次都是新对象），未找到返回 null
     */
    public User findById(int id) {
        System.out.println("  朴素查找器：不查缓存，直接查询数据库");
        return database.findById(id);
    }
}
