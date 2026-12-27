package com.example.designpattern.reactor;

/**
 * 【反应器模式】(Reactor，并发模式)——演示客户端
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 Reactor（反应器——单线程事件循环，主/从两个变体）、Event（事件——按类型分发）、AcceptEventHandler（接入处理器）、ReadEventHandler（读取处理器）等模式角色组装起来跑一遍
 * 类结构：ReactorDemo 扮演编排者：第一幕用一个反应器搭"单 Reactor 单线程"模型
 *         （对应 Redis 单线程命令循环），第二幕用两个反应器搭"主从 Reactor"模型
 *         （对应 Netty 的 boss/worker 线程组）——同一套 Event/EventHandler 组件，
 *         只改"接线方式"，模型就升级了。
 * 设计思路：分两幕演示——第一幕（单 Reactor）：接入与读取都由一个事件循环线程包办；
 *         第二幕（主从 Reactor）：主反应器只负责"接入"，接入后把读取事件转交从反应器，
 *         各司其职。两幕都会演示"事件处理中派发新事件""未注册类型被丢弃""退出事件优雅停机"
 *         三个模式特征。
 * 适用场景：教学演示，直观对比反应器模式的两大经典变体。
 * 运行方式：java com.example.designpattern.reactor.ReactorDemo
 * 通俗理解：看酒店前台的两套排班——第一幕只有一位全能前台（单反应器），登记入住、
 *         核对资料全包；第二幕是大堂分流（主从）：引导员（主反应器）只管迎接客人并开单，
 *         资料核对交给里屋的资料员（从反应器），互不拖累。
 */
public class ReactorDemo {

    /**
     * 程序入口：两幕演示"注册处理器 → 启动事件循环 → 投递事件 → 按类型分发 → 退出事件停机"
     *
     * @param args 命令行参数（本演示不使用）
     * @throws InterruptedException 主线程 sleep/join 被中断
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 反应器模式(Reactor)演示 ==========");
        System.out.println("核心：单线程事件循环 + 非阻塞 IO，一个线程扛住海量事件\n");

        // ---- 第一幕：单 Reactor 单线程 ----
        System.out.println("【第一幕】变体一：单 Reactor 单线程（对应 Redis 单线程命令循环）");
        // 演示特征：一个反应器 = 一个事件循环线程，接入、读取全部事件都由它包办
        Reactor single = new Reactor("单反应器");
        // 注册两个处理器：接入处理器接到客人后自动派发读取事件（派发目标就是反应器自己，
        // 事件回到自己队列继续循环——"事件处理中派发新事件"的闭环）
        single.registerHandler(Event.TYPE_CONNECT, new AcceptEventHandler("接待员", single));
        single.registerHandler(Event.TYPE_READ, new ReadEventHandler("资料核对员"));
        Thread singleThread = new Thread(single, "Reactor-单线程");
        singleThread.start(); // 演示特征：事件循环单独占一个线程，主线程只负责投递事件

        // 步骤1：投递接入事件
        // 演示特征：dispatch 只入队、立即返回；真正处理由事件循环线程异步完成
        System.out.println("\n步骤1：投递接入事件");
        single.dispatch(new Event(Event.TYPE_CONNECT, "连接1001-客人张三"));
        Thread.sleep(400); // 留时间让事件循环处理：接入 → 接待员自动派发读取 → 资料员读取完成

        // 步骤2：投递读取事件（已接入的连接再次发来数据）
        // 演示特征：同一事件循环按队列顺序逐个处理，处理期间不阻塞投递方
        System.out.println("\n步骤2：投递读取事件");
        single.dispatch(new Event(Event.TYPE_READ, "连接1001 发来：我要一个双人间"));
        Thread.sleep(400);

        // 步骤3：投递一个未注册类型的事件
        // 演示特征：注册表里找不到处理器 → 打印提示并丢弃，事件循环不受影响继续转
        System.out.println("\n步骤3：投递未注册类型的事件");
        single.dispatch(new Event("UNKNOWN", "来路不明的事件"));
        Thread.sleep(300);

        // 步骤4：投递退出事件，优雅停机
        // 演示特征：EXIT 是事件循环约定的停机信号——队列里排在它前面的事件都会处理完才退出
        System.out.println("\n步骤4：投递退出事件");
        single.dispatch(new Event(Event.TYPE_EXIT, "前台打烊"));
        singleThread.join(); // 等事件循环处理完 EXIT、线程自然结束

        // ---- 第二幕：主从 Reactor ----
        System.out.println("\n【第二幕】变体二：主从 Reactor（对应 Netty 的 boss/worker 线程组）");
        // 演示特征：两个反应器各占一个事件循环线程——主反应器(boss)只管接入，
        //          从反应器(worker)只管读取，把"接入"与"处理"拆到两个线程、互不阻塞
        Reactor mainReactor = new Reactor("主反应器(boss)");
        Reactor subReactor = new Reactor("从反应器(worker)");
        // 关键接线：主反应器只注册接入处理器，且它的"后续事件派发目标"指向从反应器——
        // 接入后产生的读取事件自动流向 worker（对应 Netty 中 boss 把新连接注册到 worker 上）
        mainReactor.registerHandler(Event.TYPE_CONNECT,
                new AcceptEventHandler("boss-接入员", subReactor));
        subReactor.registerHandler(Event.TYPE_READ, new ReadEventHandler("worker-资料核对员"));
        Thread bossThread = new Thread(mainReactor, "Reactor-boss");
        Thread workerThread = new Thread(subReactor, "Reactor-worker");
        bossThread.start();
        workerThread.start();

        // 步骤5：向主反应器投递接入事件
        // 演示特征：boss 处理接入后，把 READ 事件投递给 worker——事件在两个循环之间接力
        System.out.println("\n步骤5：向主反应器(boss)投递接入事件");
        mainReactor.dispatch(new Event(Event.TYPE_CONNECT, "连接2001-客人李四"));
        Thread.sleep(500); // boss 接入完成 → 自动派发 READ 给 worker → worker 读取完成

        // 步骤6：向从反应器直接投递读取事件（连接已建立，数据直达 worker）
        System.out.println("\n步骤6：向从反应器(worker)直接投递读取事件");
        subReactor.dispatch(new Event(Event.TYPE_READ, "连接2001 发来：帮我叫一辆出租车"));
        Thread.sleep(400);

        // 步骤7：向两个反应器分别投递退出事件，优雅停机
        // 演示特征：两个事件循环各自收到自己的 EXIT、各自收工，join 保证程序干净退出
        System.out.println("\n步骤7：向两个反应器投递退出事件");
        mainReactor.dispatch(new Event(Event.TYPE_EXIT, "boss 收工"));
        subReactor.dispatch(new Event(Event.TYPE_EXIT, "worker 收工"));
        bossThread.join();
        workerThread.join();

        System.out.println("\n==================================================");
        System.out.println("演示结束：两个变体共用同一套组件、只是接线不同——");
        System.out.println("单 Reactor 一人多岗（Redis 风格），主从 Reactor 分工协作（Netty 风格）");
    }
}
