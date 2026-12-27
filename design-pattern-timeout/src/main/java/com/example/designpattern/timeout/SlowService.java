package com.example.designpattern.timeout;

/**
 * 【超时模式】（Timeout，架构类）——慢服务：模拟响应很慢的远程服务，处理请求前先“发呆”一段时间
 * 意图：任何跨服务调用都要设置超时时间（最多等多久），超时立即放弃并取消任务，
 *      防止线程无限等待、堆积成雪崩（一个服务变慢拖垮全部调用方）。
 * 角色：慢服务（SlowService）——被调用方，故意放慢响应速度，充当演示中的“拖后腿角色”。
 * 类结构：handle(String, long) 接收请求与延迟时长，内部 Thread.sleep（毫秒级睡眠）模拟网络/计算耗时后返回结果；
 *         被 TimeoutExecutor 通过 Callable（有返回值的任务）提交执行；也被演示客户端 TimeoutDemo
 *         直接调用（变体对比：不设超时的后果）。
 * 设计思路：真实环境中的远程调用（HTTP/RPC/数据库查询）耗时不固定，慢的时候可能几秒几十秒；
 *         演示中用 sleep 精确控制“任务跑多久”，才能稳定复现“快任务正常返回、慢任务触发超时”两种结果；
 *         sleep 可被中断（取消任务时正是靠中断打断它）——这模拟了真实场景中“取消请求”的机制。
 * 适用场景：模拟任何不可控耗时的下游服务（第三方接口、数据库、缓存）。
 * Spring 对照：Hystrix/Resilience4j 的超时熔断保护的就是这种“慢服务”——超时后快速失败并熔断，
 *             不让调用线程干等；现实中的数据库慢查询、第三方接口抖动，本质都是本类的“慢”。
 * 通俗理解：餐厅后厨的“慢菜窗口”——有的菜 3 分钟出锅（快任务），有的菜 10 分钟都上不来（慢任务）；
 *         顾客（调用方）立了规矩：超过 10 分钟就催菜走人（超时），绝不无限等。
 */
public class SlowService {

    /**
     * 处理请求：先“发呆”delayMs 毫秒（模拟网络传输/计算耗时），再返回处理结果
     * @param input   请求内容（如任务名称）
     * @param delayMs 模拟耗时（毫秒），调用方通过它控制本服务的“快慢”
     * @return 处理结果字符串
     * @throws InterruptedException 发呆（sleep）被中断时抛出——超时取消任务时正是靠中断打断它
     */
    public String handle(String input, long delayMs) throws InterruptedException {
        System.out.println("    [慢服务] 开始处理：「" + input + "」，预计耗时 " + delayMs + " ms...");
        Thread.sleep(delayMs); // 模拟耗时：真实场景是慢 SQL/第三方接口卡顿；被 cancel(true) 中断时会立刻抛出中断异常停止“发呆”
        return "【慢服务】处理完成：「" + input + "」，耗时 " + delayMs + " ms";
    }
}
