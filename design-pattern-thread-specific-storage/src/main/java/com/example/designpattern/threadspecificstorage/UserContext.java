package com.example.designpattern.threadspecificstorage;

/**
 * 【线程特有存储模式】(Thread-Specific Storage，并发模式)——线程私有储物柜（UserContext）：每线程一份用户信息
 * 职责：用 JDK 的 ThreadLocal 给每个线程准备一个"私有储物柜"，存/取当前线程的用户，互不干扰。
 * 角色：线程特有存储（TSObjectCollection，即 ThreadLocal 容器）——模式的核心：
 *      对外是同一个静态入口（setCurrentUser/getCurrentUser），对内按线程自动分柜存放。
 * 类结构：一个 static final 的 ThreadLocal&lt;User&gt;，initialValue() 返回 null 表示"默认没登录"；
 *      setCurrentUser(User)/getCurrentUser() 是柜子的"存/取"口，clear() 是"清柜"口。
 * 设计思路：多线程共用一个静态字段存"当前用户"，必然互相覆盖（串号）；
 *      ThreadLocal 的原理是"每线程一张 Map"——调用 set 时以当前线程为钥匙，把值放进线程自己的 Map 里，
 *      取的时候也拿自己那把钥匙，自然只拿到自己的东西，完全不用加锁（各存各的，没有争抢）。
 * JDK 对照：Spring Security 的 SecurityContextHolder 默认就是 ThreadLocal 存储——
 *      同一个请求链路（同一条线程）上任何地方都能拿到当前登录用户，且用户之间绝不串；
 *      数据库连接绑定事务（Connection 绑定当前线程）也是同一套路。
 * 适用场景：任何"跟着线程走"的上下文信息：当前登录用户、当前请求、当前事务、链路追踪 ID、
 *      SimpleDateFormat 等非线程安全对象的线程私有副本。
 * 通俗理解：公司更衣室每人一格储物柜（ThreadLocal）——大家都从"储物柜区"（静态入口）进出，
 *      但各有各的钥匙（线程 ID），张三的柜子里绝不会摸出李四的工服（各线程的数据互不串号）。
 */
public final class UserContext {

    /**
     * 线程私有储物柜：static 表示"柜子区"全局只有一处入口，ThreadLocal 表示"每人一格"
     * 说明：initialValue() 给出默认值——新建线程第一次 get() 时若还没 set 过，返回 null（未登录）；
     *      注意默认值不能是共享可变对象（如 new SimpleDateFormat()），否则大家拿到的是同一个，照样串。
     */
    private static final ThreadLocal<User> USER_HOLDER = new ThreadLocal<User>() {
        /**
         * 匿名 ThreadLocal 子类实现：给出每个线程"储物柜"的默认值
         * 说明：该匿名类是 ThreadLocal 的匿名子类，新线程第一次 get() 且尚未 set() 时返回本默认值；
         * 返回 null 表示"默认没有登录用户"。
         *
         * @return 储物柜默认值 null（当前线程还没有登录用户）
         */
        @Override
        protected User initialValue() {
            return null; // 默认：当前线程还没有登录用户
        }
    };

    /** 私有构造：工具类只提供静态方法，禁止 new */
    private UserContext() {
    }

    /**
     * 把用户放进"当前线程自己的储物柜"（哪个线程调用，就放进哪个线程的柜子）
     *
     * @param user 当前线程要持有的用户
     */
    public static void setCurrentUser(User user) {
        USER_HOLDER.set(user); // ThreadLocal 按"当前线程"作为钥匙存放，其他线程看不到也拿不走
    }

    /**
     * 从"当前线程自己的储物柜"取出用户（取出的永远是本线程放进的那个）
     *
     * @return 当前线程此前放入的用户；没放过则为 null（未登录）
     */
    public static User getCurrentUser() {
        return USER_HOLDER.get();
    }

    /**
     * 清空当前线程的储物柜：用完后必须 remove，否则在线程池场景下会内存泄漏
     * 说明：线程池里的线程是复用的——上一次任务放进去的用户若不清理，
     *      会一直赖在柜子里（ThreadLocal 的键值对跟随线程存活），既占内存又可能串到下一次任务。
     */
    public static void clear() {
        USER_HOLDER.remove();
    }
}
