package com.example.designpattern.tokenbucket;

/**
 * 【令牌桶限流模式】(Token Bucket，并发模式)——演示客户端
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 TokenBucket（令牌桶限流器——匀速补充 + 容量封顶）、RequestSender（请求发送者——模拟突发流量）、FixedWindowRateLimiter（固定窗口限流器——整批切换的对照）等模式角色组装起来跑一遍
 * 类结构：TokenBucketDemo 扮演编排者：先用一句话说明"无限流"的下场；
 *      再用令牌桶（容量 5、速率 2 个/秒）应对 20 个突发请求，观察
 *      "开场满桶连放 → 之后按速率断续放行"的平滑曲线；
 *      接着用固定窗口限流器做对照（整批切换、突刺问题）；
 *      最后用两个不同速率的桶对比"速率参数决定长期平均放行速度"。
 * 设计思路：请求间隔与补充速率刻意成倍数错开（250ms 来一个、每 500ms 补一个），
 *      使输出呈现"连放一批 → 隔一个放一个"的稳定节奏；
 *      速率对比选用 0.5 个/秒与 3 个/秒两个差异明显的桶，结果一眼可辨。
 * 适用场景：教学演示，直观展示令牌桶"匀速补充 + 容量封顶"的平滑限流特性。
 * 运行方式：java com.example.designpattern.tokenbucket.TokenBucketDemo
 * 通俗理解：看一场景区大门放行实况——一车 20 名游客涌向大门，
 *      售票处篮子里只有 5 个号牌且每 500ms 才补 1 个：先到先得连放一批，
 *      之后大家只能按补号速度一个个进；对比"每小时数人头"的保安式管法
 *      （固定窗口），整点前后人流会失控。
 */
public class TokenBucketDemo {

    /**
     * 程序入口：四步演示令牌桶平滑限流 + 固定窗口对照 + 速率对比
     *
     * @param args 命令行参数（本演示不使用）
     * @throws InterruptedException 主线程 join 被中断
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 令牌桶限流模式(Token Bucket)演示 ==========");
        System.out.println("售票处匀速放号，游客凭号入园：号牌发完就拒绝，把突发流量摊平成匀速流量\n");

        // ---- 第一步：无保护对照 ----
        // 演示特征：没有限流器时，突发流量会瞬间全部打向下游，下游服务压力拉满——
        //          这正是限流器要保护的对象
        System.out.println("【第一步】无保护对照：突发 20 个请求，没有限流器时 20 个瞬间全部直达下游，下游服务压力拉满\n");

        // ---- 第二步：令牌桶限流（容量 5、速率 2 个/秒） ----
        // 演示特征：桶初始满 5 个号牌，开场连续放行（允许小突发）；
        //          之后每 500ms 才补 1 个号牌（2 个/秒），请求每隔 250ms 来一个，
        //          输出呈现"连放一批 → 之后隔一个放一个"的平滑曲线——
        //          平滑突发流量正是令牌桶的核心价值
        System.out.println("【第二步】令牌桶（容量 5、速率 2 个/秒）应对 20 个突发请求（每 250ms 来一个）：");
        Thread sender1 = new Thread(new RequestSender("令牌桶", new TokenBucket(5, 2.0), 20, 250),
                "请求线程1");
        sender1.start();
        sender1.join();

        // ---- 第三步：固定窗口限流器对照 ----
        // 演示特征：窗口 1 秒内最多放 5 个——前 5 个连过、后 10 个全拒；
        //          窗口一切换计数清零，又整批放 5 个：放行是"整批切换"而非匀速平滑，
        //          且窗口交界处可能出现"上一批末尾 + 下一批开头"连成一片的突刺问题
        System.out.println("\n【第三步】对照：固定窗口限流器（每 1 秒窗口最多 5 个）应对 20 个突发请求（每 100ms 来一个）：");
        Thread sender2 = new Thread(new RequestSender("固定窗口", new FixedWindowRateLimiter(5, 1000), 20, 100),
                "请求线程2");
        sender2.start();
        sender2.join();

        // ---- 第四步：不同速率对比 ----
        // 演示特征：同样的 8 个请求，速率 0.5 个/秒的桶（每 2 秒补 1 个号牌）只放 5 个，
        //          速率 3 个/秒的桶放 8 个——速率参数直接决定长期平均放行速度，
        //          这就是限流器"调速率"的含义
        System.out.println("\n【第四步】速率对比：8 个请求（每 250ms 来一个）分别打向速率 0.5 个/秒与 3 个/秒的桶：");
        Thread sender3 = new Thread(new RequestSender("速率0.5/秒桶", new TokenBucket(5, 0.5), 8, 250),
                "请求线程3");
        Thread sender4 = new Thread(new RequestSender("速率3/秒桶", new TokenBucket(5, 3.0), 8, 250),
                "请求线程4");
        sender3.start();
        sender4.start();
        sender3.join();
        sender4.join();

        System.out.println("\n==================================================");
        System.out.println("总结：令牌桶 = 匀速补充 + 容量封顶，既允许小突发又把长期流量压成匀速，保护下游服务；");
        System.out.println("生产对照：Guava RateLimiter.create(2.0) 用法与本节几乎一致，");
        System.out.println("Spring Cloud Gateway 与 Sentinel 的限流也基于此思想。");
    }
}
