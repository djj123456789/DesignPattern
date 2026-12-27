package com.example.designpattern.threadspecificstorage;

/**
 * 【线程特有存储模式】(Thread-Specific Storage，并发模式)——客户端线程（ClientThread）：模拟"带用户办事"的线程
 * 职责：模拟两个用户各自开一条线程办理业务：先把"自己的用户"存进储物柜，
 *      忙一会儿别的，再取出用户办业务——验证取出的是不是自己。
 * 角色：客户端线程（ClientThread）——存储的使用者：同时演示"存-取-用"三段式。
 * 类结构：threadName（线程名）、user（本线程要存的用户）、busyMillis（存完忙多久再取）、
 *      useThreadLocal（true=用 UserContext 正解柜子 / false=用 SharedUserContext 反例公共柜）；
 *      run() 按"存 → 忙 → 取并核对 → 办业务"四步走。
 * 设计思路：两个线程故意错开节奏（B 在 A 存完但还没取时写入），制造"最容易串号"的交错时序；
 *      用同一个 ClientThread 类配不同柜子，对比结果一目了然：公共柜必然串号，私有柜必然正确。
 * 适用场景：教学演示：用最刁钻的时序考验两种存储方案的隔离性。
 * 通俗理解：两个同事错峰用更衣室——张三先存好外套去接水（忙一会儿），李四随后进来存外套；
 *      张三回来取外套——公共衣帽架拿到的已是李四的（串号），每人一格储物柜拿到的才是自己的。
 */
public class ClientThread implements Runnable {

    /** 线程名字：打印时区分"谁在存取" */
    private final String threadName;

    /** 本线程要存/取的用户（私有数据） */
    private final User user;

    /** 存入后"忙别的"的毫秒数：制造交错时序，暴露串号风险 */
    private final long busyMillis;

    /** true=用 UserContext（ThreadLocal 正解）；false=用 SharedUserContext（静态字段反例） */
    private final boolean useThreadLocal;

    /** 业务服务：取出用户后办业务用（仅在正解场景调用） */
    private final BusinessService service = new BusinessService();

    /**
     * 构造一个客户端线程
     *
     * @param threadName     线程名（仅用于打印）
     * @param user           本线程要存入的用户
     * @param busyMillis     存入后忙多久再取（毫秒）
     * @param useThreadLocal true=ThreadLocal 正解；false=静态字段反例
     */
    public ClientThread(String threadName, User user, long busyMillis, boolean useThreadLocal) {
        this.threadName = threadName;
        this.user = user;
        this.busyMillis = busyMillis;
        this.useThreadLocal = useThreadLocal;
    }

    /**
     * 线程逻辑：存 → 忙 → 取并核对 → 办业务
     * 说明：存入与取出之间故意隔一段时间（sleep），让另一线程有机会插进来写，
     *      从而把"共享存储是否串号"这个问题摆在台面上检验。
     */
    @Override
    public void run() {
        // 第一步：把"自己的用户"放进储物柜
        if (useThreadLocal) {
            UserContext.setCurrentUser(user);       // 正解：放进当前线程私有柜
        } else {
            SharedUserContext.setCurrentUser(user); // 反例：挂到公共衣帽架
        }
        System.out.println("[" + threadName + "] 把 " + user + " 放进储物柜");

        // 第二步：忙别的（sleep 模拟办理其他杂事，留出被另一线程"插柜"的时间窗）
        try {
            Thread.sleep(busyMillis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断：恢复中断标志（并发编程的礼貌做法），提前收工
            return;
        }

        // 第三步：取出来核对——是不是当初自己放进去的那个？
        User mine = useThreadLocal ? UserContext.getCurrentUser() : SharedUserContext.getCurrentUser();
        if (mine == user) {
            System.out.println("[" + threadName + "] 取出的正是自己放入的 " + mine + "——互不串号");
        } else {
            System.out.println("[" + threadName + "] 糟了！取出的是 " + mine + "，不是自己放入的 " + user + "——串号了！");
        }

        // 第四步：办业务（正解场景）：业务代码直接取"当前线程的用户"，无需层层传参
        if (useThreadLocal) {
            service.process("查询本月工资");
            UserContext.clear(); // 用完清柜：防止线程池复用线程时串到下一次任务（内存泄漏防护）
        }
    }
}
