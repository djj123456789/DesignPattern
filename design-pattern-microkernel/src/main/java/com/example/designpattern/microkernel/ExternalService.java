package com.example.designpattern.microkernel;

/**
 * 【微内核模式】(Microkernel，架构模式)——外部服务：挂在微内核之外的业务功能插件，实现具体业务
 * 意图：内核只保留最基础的调度与注册能力，其余业务功能（浏览器、播放器、日志、告警……）
 *      全部做成外部服务（插件），通过统一契约挂到内核上，按名调度。
 * 角色：外部服务（ExternalService）——微内核模式中"插件"的统一契约（接口）。
 * 类结构：被具体服务 LogService（日志服务）/AlertService（告警服务）/ReportService（报表服务）/
 *         FaultyService（故障服务）实现；被微内核 Microkernel 按名注册与调度。
 * 设计思路：内核只面向本接口编程（只依赖接口类型），完全不认识具体服务类——
 *         这就是"内核稳定最小化"的根基：任何新功能只要实现本接口，就能注册进内核被调度。
 * 适用场景：所有可插拔的业务功能——操作系统里的浏览器/播放器、IDE 里的插件、应用里的各类处理服务。
 * 通俗理解：本接口就是"插座标准"——不管是电风扇还是电视机（外部服务），只要插头符合国标
 *         （实现 execute 方法），就能插进同一个插座（注册进内核）通电（被内核调度）。
 */
public interface ExternalService {

    /**
     * 执行本服务提供的业务功能
     * @param argument 业务参数（调度方传入，由各服务自行解释）
     */
    void execute(String argument);
}
