package com.example.designpattern.bulkhead;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 【舱壁隔离模式】(Bulkhead，并发模式)——舱壁容器（Bulkhead）：按业务分组独立线程池
 * 职责：把任务按业务分组（订单组/用户组……），每组一个独立的小线程池；
 *      某组被慢任务占满时，只堵住自己这组，其他组的任务照常快速响应。
 * 角色：舱壁（Bulkhead）——资源隔离的容器，本模式核心。
 * 类结构：Map&lt;组名, 线程池&gt; 保存各组独立线程池；addCabin() 建舱室、
 *      submit(group, task) 把任务投进对应舱室、shutdown()/awaitTermination() 统一收尾。
 * 设计思路：核心思想是"资源隔离"——把共享线程资源按业务切块私有化。
 *      如果不隔离，慢任务会把公共线程池占满，快任务只能排长队
 *      （这叫级联故障：一个模块变慢拖垮整条链路）。
 *      隔离后，每个舱室像船舱一样互不相通：订单舱进水（慢任务堆积），
 *      用户舱照常快速响应。代价是每个舱室规模小、突发能力弱，需要合理分配线程数。
 * 适用场景：Resilience4j Bulkhead（舱壁限流）、Hystrix 线程池隔离
 *      （每个下游依赖一个独立线程池）、Spring Cloud 网关按路由限流、
 *      微服务按依赖分配连接池。
 * 通俗理解：船舱隔水——船底分成一个个独立密封舱，一个舱撞破进水，
 *      水进不了别的舱，船不会沉；换成软件就是"订单接口挂了，
 *      用户接口绝不能跟着遭殃"。
 */
public class Bulkhead {

    /** 各业务舱室：组名 → 独立线程池（互不相通的小隔间） */
    private final Map<String, ExecutorService> cabins = new HashMap<String, ExecutorService>();

    /**
     * 新建一个舱室：该业务组专属的固定大小线程池
     *
     * @param groupName   业务组名（舱室名）
     * @param threadCount 舱室内线程数（组内最大并发数）
     * @return 舱壁容器自身，便于链式调用（白话：连续点着写）
     */
    public Bulkhead addCabin(String groupName, int threadCount) {
        cabins.put(groupName, Executors.newFixedThreadPool(threadCount));
        return this;
    }

    /**
     * 提交任务到指定舱室：任务只消耗本舱室的线程，与其他舱室无关
     *
     * @param groupName 业务组名（舱室名，必须先 addCabin）
     * @param task      要执行的任务
     */
    public void submit(String groupName, Runnable task) {
        ExecutorService pool = cabins.get(groupName);
        if (pool == null) {
            throw new IllegalArgumentException("未知舱室：" + groupName + "，请先 addCabin");
        }
        pool.execute(task);
    }

    /**
     * 关闭所有舱室并等待全部任务执行完毕（演示收尾用）
     *
     * @param timeoutMillis 每个舱室的最长等待毫秒数
     * @return true=全部舱室在时限内关闭；false=超时
     * @throws InterruptedException 等待期间主线程被中断
     */
    public boolean shutdown(long timeoutMillis) throws InterruptedException {
        for (ExecutorService pool : cabins.values()) {
            pool.shutdown(); // 温和停机：把手上的活干完再关门
        }
        boolean allDone = true;
        for (ExecutorService pool : cabins.values()) {
            allDone &= pool.awaitTermination(timeoutMillis, TimeUnit.MILLISECONDS);
        }
        return allDone;
    }
}
