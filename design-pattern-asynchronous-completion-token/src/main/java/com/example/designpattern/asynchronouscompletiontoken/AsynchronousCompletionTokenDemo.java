package com.example.designpattern.asynchronouscompletiontoken;

/**
 * 【异步完成令牌模式】(Asynchronous Completion Token，并发类)——演示客户端：提交即拿牌，完成后凭牌回调、凭牌取货
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 AsyncOperationManager（异步操作管理器——前台发牌开活）、AsyncToken（完成令牌——关联请求与响应，凭牌回调或取货）、CompletionHandler（完成处理器——令牌完成后统一回调）等模式角色组装起来跑一遍
 * 类结构：AsynchronousCompletionTokenDemo 扮演编排者（发起方）：变体一用"回调式令牌"——
 *         提交三个操作各拿一块牌、主线程转身忙别的、完成时令牌逐个触发回调；
 *         变体二用"查询式令牌"——提交时不留回调、完成后主线程凭牌 awaitResult 取货；
 *         与 AsyncToken/CompletionHandler/AsyncOperationManager 协作演示。
 * 设计思路：分六步演示——(1) 创建管理器（干洗店前台）；(2) 变体一：连续提交 3 个耗时
 *         不同的操作（500/200/800 毫秒），每次 submit 都立即返回一块令牌——"送洗拿牌就走"；
 *         (3) 主线程忙自己的事，不盯后台；(4) awaitAll 等待全部完成，观察令牌逐个触发回调、
 *         先完成的先通知（周报→日报→月报，与提交顺序无关）；(5) 变体二：查询式令牌——
 *         提交不留回调，主线程干点别的后凭牌 awaitResult 阻塞取货；(6) 对照 Promise 与
 *         真实框架讲解令牌的定位。全部线程 join 收工，演示干净退出。
 * 适用场景：教学演示，直观感受"令牌关联请求与响应，配合前摄器使用"。
 * 运行方式：java com.example.designpattern.asynchronouscompletiontoken.AsynchronousCompletionTokenDemo
 * 通俗理解：看干洗店的一天——早上连送三件衣服（提交三操作），各拿一块取衣牌（令牌）：
 *         留了电话的（回调式），洗好店员主动打电话（回调触发）；没留电话的（查询式），
 *         下午自己凭牌子去柜台问（awaitResult）——柜台查牌子说"还没好"就坐下等（wait），
 *         洗好立刻拿货。牌子（令牌）就是连接"送洗"与"取衣"的那根线。
 */
public class AsynchronousCompletionTokenDemo {

    /**
     * 程序入口：演示异步完成令牌模式——提交即拿牌、完成后凭牌回调、凭牌查询取结果
     *
     * @param args 命令行参数（本演示不使用）
     * @throws InterruptedException 主线程等待后台操作完成时被中断
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 异步完成令牌模式（Asynchronous Completion Token）演示 ==========");
        System.out.println("玩法：送洗拿牌（submit 返回令牌）→ 转身忙别的 → 完成后凭牌通知（回调）或凭牌取货（查询）\n");

        // 1. 创建异步操作管理器（干洗店前台：负责发牌、开活、凭牌通知）
        //    演示特征：发起流程收拢到一处——调用方只跟管理器打交道，线程/状态全在管理器内部
        System.out.println("【第一步】异步操作管理器上岗（前台就位，开始收活）");
        AsyncOperationManager manager = new AsyncOperationManager();
        System.out.println();

        // 2. 变体一：回调式令牌——连续提交 3 个操作，每次 submit 都立即返回一块令牌
        //    演示特征：提交即返回、令牌关联请求与响应——主线程拿到牌就走，一个锁都没碰、
        //    一次都没等；每块牌上刻着"操作名 + 完成回调"（lambda 表达式：无名的回调实现，
        //    参数 token 就是令牌本身，result 就是操作产出）
        System.out.println("【第二步】变体一：回调式令牌——连送三件“衣服”，各拿一块取衣牌");
        AsyncToken token1 = manager.submit("生成日报", 500L, (token, result) ->
                System.out.println("      [令牌回调] 操作「" + token.getOperationName() + "」完成，凭牌取回：" + result));
        System.out.println("  >> 提交「生成日报」(耗时 500ms) 立即返回，拿到令牌 1（留了电话：完成时回调打印）");
        AsyncToken token2 = manager.submit("生成周报", 200L, (token, result) ->
                System.out.println("      [令牌回调] 操作「" + token.getOperationName() + "」完成，凭牌取回：" + result));
        System.out.println("  >> 提交「生成周报」(耗时 200ms) 立即返回，拿到令牌 2");
        AsyncToken token3 = manager.submit("生成月报", 800L, (token, result) ->
                System.out.println("      [令牌回调] 操作「" + token.getOperationName() + "」完成，凭牌取回：" + result));
        System.out.println("  >> 提交「生成月报」(耗时 800ms) 立即返回，拿到令牌 3");
        System.out.println("  >> 三次提交全部立即返回——这就是“送洗拿牌就走”，主线程零阻塞\n");

        // 3. 主线程继续干别的：完全不盯后台操作
        //    演示特征：异步的收益——提交完就自由了，3 个操作在后台各干各的
        System.out.println("【第三步】主线程继续干别的（写代码、开会、喝茶……）");
        Thread.sleep(100L);     // 主线程忙自己的（此时 3 个操作都还在路上）
        System.out.println("  >> 3 个操作正在后台并行执行，主线程不用盯\n");

        // 4. 等待全部完成：令牌逐个触发回调
        //    演示特征：完成后凭牌通知——观察回调顺序：周报(200ms)先完成先回调，
        //    再日报(500ms)、最后月报(800ms)——完成顺序与提交顺序无关，
        //    令牌把"迟到的结果"和"当初的请求"重新对上号
        System.out.println("【第四步】等待全部操作完成（令牌逐个触发回调）……");
        manager.awaitAll();
        System.out.println("  >> 全部凭牌通知完毕：先完成的先回调（周报→日报→月报），与提交顺序无关");
        System.out.println("  >> 收工核对：令牌1 完成状态 = " + token1.isCompleted()
                + "，令牌2 = " + token2.isCompleted() + "，令牌3 = " + token3.isCompleted() + "\n");

        // 5. 变体二：查询式令牌——提交时不留回调，完成后主线程凭牌取货
        //    演示特征：令牌偏完成回调、Promise 偏取值凭证，而查询式令牌正是两者的中间地带——
        //    令牌不主动叫人（没留电话），而是把结果存好等人凭牌来查
        System.out.println("【第五步】变体二：查询式令牌——不留电话（无回调），自己凭牌去柜台查");
        AsyncToken pollingToken = manager.submit("清洗礼服", 600L, null);
        System.out.println("  >> 提交完毕拿到令牌，立刻查一下：isCompleted = " + pollingToken.isCompleted() + "（还在路上）");
        System.out.println("  >> 主线程先去忙 300ms……");
        Thread.sleep(300L);
        System.out.println("  >> 再查：isCompleted = " + pollingToken.isCompleted() + "（还没好，继续等）");
        System.out.println("  >> 凭牌 awaitResult 阻塞等待（没洗好就坐下睡，洗好立刻叫醒拿货）……");
        Object result = pollingToken.awaitResult();     // 阻塞式取货：未完成就 wait 睡觉，不烧 CPU
        System.out.println("  >> 凭牌取回：" + result + "\n");

        // 6. 对照讲解：令牌 vs Promise、真实框架
        //    演示特征：模式定位——令牌强调"完成后凭牌回调"（偏通知），
        //    Promise/Future 强调"拿着凭证随时取值"（偏凭证），两者常配合出现
        System.out.println("【第六步】对照真实世界");
        System.out.println("  - Windows IOCP：每次异步 IO 投递绑定 OVERLAPPED 结构（令牌），完成通知里原样带回");
        System.out.println("  - Netty ChannelPromise：写操作返回 Promise，写完或写失败时凭它通知监听器");
        System.out.println("  - 令牌 vs Promise：令牌偏“完成回调”（洗好打电话叫你），Promise 偏“取值凭证”（凭票取货），");
        System.out.println("    本模块查询式令牌用 awaitResult 实现了 Promise 的取值那一半——两者是一家人");
        System.out.println("  - 配合前摄器（本项目 proactor 模块）：前摄器分发完成事件时，就是凭令牌找到对应回调");

        System.out.println("\n==================================================");
        System.out.println("总结：异步完成令牌=提交即发牌、完成凭牌通知；主线程零阻塞，请求与响应永不失联");
    }
}
