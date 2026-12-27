package com.example.designpattern.ambassador;

/**
 * 【大使模式】(Ambassador，云原生架构类)——远程服务：模拟"又慢又偶尔掉线"的外部服务
 * <p>
 * 角色：远程服务（Remote Service）——被大使代理包裹的真实服务，大使模式三大角色之一。
 * 类结构：RemoteService 持有两个字段：failRemaining（剩余故障次数，前 N 次调用必失败，
 *         模拟网络抖动）与 delayMillis（每次调用固定耗时，模拟远程慢）；fetchData 先睡
 *         delayMillis 再判断是否失败，用"抛 RuntimeException"模拟远程服务不可用。
 * 设计思路：真实世界里的远程服务（海外接口、第三方 API）天然慢且不稳定，客户端直接调用
 *         就得自己处理重试/超时/日志等杂务。本类把"慢"与"偶尔失败"做成可配置的确定性行为，
 *         让大使的重试与统计演示每一步都可复现（不靠随机数，输出确定）。
 * 适用场景：模拟需要跨网络调用的真实服务，如跨境支付接口、第三方征信查询、海外 CDN 等。
 * 通俗理解：本类就是"驻外机构"——办事又慢又可能临时关门（偶尔失败）；
 *         公民直接上门办事，运气不好就得吃闭门羹，没人替自己跑腿。
 */
public class RemoteService {

    /** 剩余故障次数：前 N 次调用会失败（每次失败后减一），用于确定性模拟"偶尔掉线" */
    private int failRemaining;

    /** 每次调用的模拟耗时（毫秒），用于确定性模拟"远程调用慢" */
    private final long delayMillis;

    /**
     * 构造远程服务
     * @param failRemaining 前 N 次调用模拟失败（N 为 0 表示永远成功）
     * @param delayMillis   每次调用的模拟耗时（毫秒）
     */
    public RemoteService(int failRemaining, long delayMillis) {
        this.failRemaining = failRemaining;
        this.delayMillis = delayMillis;
    }

    /**
     * 调用远程服务：模拟"慢"（固定睡 delayMillis）与"偶尔失败"（前 N 次抛异常）
     * @param request 请求内容
     * @return 远程服务的应答字符串
     * @throws RuntimeException 模拟远程服务暂时不可用（网络抖动）时抛出
     */
    public String fetchData(String request) {
        sleep(delayMillis);
        if (failRemaining > 0) {
            failRemaining--;
            throw new RuntimeException("远程服务暂时不可用（网络抖动）");
        }
        return "【远程服务】应答：" + request + " -> 数据已返回";
    }

    /**
     * 睡指定毫秒数（模拟远程往返耗时）
     * @param millis 睡眠时长（毫秒）
     */
    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            // 被中断说明调用方要停机了，恢复中断标记后直接返回
            Thread.currentThread().interrupt();
        }
    }
}
