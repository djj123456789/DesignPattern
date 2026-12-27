package com.example.designpattern.ambassador;

import java.util.Date;

/**
 * 【大使模式】(Ambassador，云原生架构类)——大使：客户端侧的代理，包办日志、自动重试、耗时统计
 * <p>
 * 角色：大使（Ambassador）——大使模式三大角色之一（核心角色）。
 * 类结构：AmbassadorProxy 持有被代理的 RemoteService、最大重试次数 maxRetries，
 *         以及总调用次数/总耗时两项统计字段；call() 调用前先记日志，随后最多尝试
 *         maxRetries 次，失败自动重试，成功即返回并累计耗时，全部失败则抛出最终异常。
 * 设计思路：把"日志、重试、耗时监控"这些与业务无关的横切关注点（cross-cutting concern，
 *         白话：与具体业务无关、但到处都要做的通用杂务）从客户端剥离，集中到大使身上——
 *         客户端只管发请求，杂务全由大使包办，客户端与远程服务互不直接接触。
 * 适用场景：跨网络调用第三方服务时的重试/日志/监控封装；
 *         对照 K8s 的 Ambassador 模式（如 Envoy 边车替服务处理网络杂务）、
 *         Spring 的 RestTemplate 重试拦截器（在注释中对照，本模块代码只用 JDK）。
 * 通俗理解：本类就是驻外大使馆——本国公民（客户端）在国外办事全经大使馆（大使），
 *         大使馆代跑腿（调远程服务）、处理语言/签证（重试）、记账（日志/耗时统计）等杂务，
 *         公民不用操心"对方关门了怎么办"，大使馆会一趟趟去敲到门开为止（自动重试）。
 */
public class AmbassadorProxy {

    /** 被代理的远程服务（大使替客户端去调它） */
    private final RemoteService remote;

    /** 最大重试次数（含首次尝试，如 3 表示最多调 3 次） */
    private final int maxRetries;

    /** 累计成功调用次数（耗时统计用） */
    private long totalCalls;

    /** 累计调用耗时（毫秒，耗时统计用） */
    private long totalElapsedMillis;

    /**
     * 构造大使（默认最多重试 3 次）
     * @param remote 被代理的远程服务
     */
    public AmbassadorProxy(RemoteService remote) {
        this(remote, 3);
    }

    /**
     * 构造大使（可指定最大重试次数）
     * @param remote     被代理的远程服务
     * @param maxRetries 最大尝试次数（含首次，必须大于 0）
     */
    public AmbassadorProxy(RemoteService remote, int maxRetries) {
        this.remote = remote;
        this.maxRetries = maxRetries;
    }

    /**
     * 以大使身份调用远程服务：调用前记日志，失败自动重试（最多 maxRetries 次），
     * 成功即返回；每次尝试的耗时都被统计，重试耗尽仍失败则抛出最终异常。
     * @param request 请求内容
     * @return 远程服务的应答字符串
     * @throws RuntimeException 重试 maxRetries 次后仍然失败时抛出
     */
    public String call(String request) {
        // 横切关注点一：调用前记日志（谁、什么时候、调了什么）
        System.out.println("【大使】受理请求前自动记日志：请求=" + request + "，时间=" + new Date());
        long start = System.currentTimeMillis();
        RuntimeException lastFailure = null;
        // 横切关注点二：失败自动重试（网络抖动时替客户端多跑几趟）
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                String result = remote.fetchData(request);
                // 横切关注点三：耗时统计（每次调用累计耗时，供监控大盘使用）
                long elapsed = System.currentTimeMillis() - start;
                totalCalls++;
                totalElapsedMillis += elapsed;
                System.out.println("【大使】第 " + attempt + " 次尝试成功，本次耗时 " + elapsed + " ms，返回结果给客户端");
                return result;
            } catch (RuntimeException e) {
                lastFailure = e;
                System.out.println("【大使】第 " + attempt + " 次尝试失败：" + e.getMessage()
                        + " -> 自动重试（还剩 " + (maxRetries - attempt) + " 次机会）");
            }
        }
        // 重试耗尽仍失败：把最终异常抛给客户端（客户端无需自己写重试逻辑）
        totalCalls++;
        totalElapsedMillis += System.currentTimeMillis() - start;
        throw new RuntimeException("重试 " + maxRetries + " 次后仍失败，原因：" + lastFailure.getMessage(), lastFailure);
    }

    /**
     * 查看大使的调用统计（监控数据：总调用次数、总耗时、平均耗时）
     * @return 统计信息字符串
     */
    public String getStats() {
        long average = totalCalls == 0 ? 0 : totalElapsedMillis / totalCalls;
        return "总调用 " + totalCalls + " 次，总耗时 " + totalElapsedMillis + " ms，平均每次 " + average + " ms";
    }
}
