package com.example.designpattern.lazyinit;

/**
 * 【懒初始化模式】(Lazy Initialization，创建型惯用法)——昂贵资源（ExpensiveResource）：模拟"重型对象"
 * 职责：模拟一个创建成本极高的资源（数据库连接/大文件句柄）——构造时假装"连接服务器/加载文件"
 *       耗时 1 秒；提供查询与关闭方法，让演示能看到"创建一次、长期复用"的全过程。
 * 角色：被懒加载的重型资源（Heavy Resource）——模式要"推迟创建"的对象本身。
 * 类结构：ExpensiveResource 持有一个资源名，构造器里用 Thread.sleep 模拟昂贵初始化，
 *         并打印创建时刻；query() 模拟使用资源，close() 模拟释放资源。
 * 设计思路：把"创建很贵"摆在明面上——1 秒的模拟耗时让"提前创建"与"用时才创建"的差别
 *         可以秒表计量。真实世界里的数据库连接、线程池、大文件解析都符合这个特征：
 *         创建贵、不一定用得上，所以"第一次使用时才创建"才划算。
 * 适用场景：数据库连接、网络连接、线程池、大文件/大集合加载、单例的懒汉式实现等
 *         "创建成本高且可能根本不会被用到"的资源。
 * 通俗理解：一台暖气锅炉——启动烧水要 1 分钟（昂贵初始化），但家里不一定整个夏天都用它；
 *         聪明的做法是冬天第一次觉得冷时才点火（懒初始化），而不是一搬进家就烧着。
 */
public class ExpensiveResource {

    /** 资源名称：打印时标识这个资源 */
    private final String resourceName;

    /**
     * 构造昂贵资源：用 Thread.sleep(1000) 模拟"建立数据库连接"的昂贵初始化过程
     * 构造很贵、且不一定被用到，这正是需要懒初始化的原因。
     *
     * @param resourceName 资源名称（如"数据库连接"）
     */
    public ExpensiveResource(String resourceName) {
        this.resourceName = resourceName;
        System.out.println("    [昂贵初始化开始] 正在建立" + resourceName + "（模拟耗时 1 秒）...");
        try {
            Thread.sleep(1000); // 模拟真实连接的握手、鉴权、加载配置等耗时操作
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("    [昂贵初始化完成] " + resourceName + " 创建成功！");
    }

    /**
     * 使用资源：模拟执行一条数据库查询
     *
     * @param sql 模拟的 SQL 语句（仅用于打印）
     */
    public void query(String sql) {
        System.out.println("    " + resourceName + " 执行查询：" + sql);
    }

    /**
     * 关闭资源：模拟释放连接
     */
    public void close() {
        System.out.println("    " + resourceName + " 已关闭");
    }
}
