package com.example.designpattern.webservicebroker;

/**
 * 【Web 服务代理模式】(Web Service Broker，J2EE 模式)——内部服务：模拟景区票务系统，只懂"内部格式"的数据
 * 职责：提供门票查询能力，但接口、数据格式都是景区自己定义的内部格式
 *      （以"|"分隔的原始字段串），不面向游客、不做任何协议包装。
 * 角色：内部服务（InternalService）——被代理的"后端系统"：真实干活的人，但大门不对游客开放。
 * 类结构：本模块中只被 WebServiceBroker（旅行社代理）调用，游客（WebClient）永远接触不到它；
 *         变体对比中 DirectCallClient 绕过代理直接调用它，用来演示"直连内部服务"的坏处。
 * 设计思路：把"业务能力"与"对外协议"拆开——内部服务只负责业务（查票、出票），
 *         协议转换、参数校验、安全隔离等"对外接待"的杂事全部交给代理；内部系统可以
 *         按自己的节奏演化（改字段、换实现），只要代理层跟着适配，外部调用方毫无感知。
 * 适用场景：现实中的景区票务系统、银行核心系统、老系统（遗留系统：运行多年、接口老旧但
 *         离不开的系统）等都是典型"内部服务"——能力很强，但接口格式陈旧、不对外，
 *         需要一层代理翻译成标准协议（如 SOAP Web 服务、REST 接口）再对外提供。
 *         对照：Spring WS（Spring 官方的 Web 服务框架）用 @Endpoint 把业务方法暴露成
 *         SOAP 接口，背后调用的正是这类内部业务逻辑。
 * 通俗理解：景区售票处——票在景区手里，但售票处不直接面对游客（内部格式只有内部人看得懂），
 *         由旅行社把"景区话"翻译成"游客话"。
 */
public class InternalService {

    /**
     * 查询门票（内部接口：入参出参都是景区自己的内部约定，不对外）
     * 模拟规则：景区名为"已停业景区"时模拟内部系统故障（抛内部异常，异常信息含内部细节）；
     *         其余景区正常返回内部格式字符串（OK|景区|票种|票价|余量）。
     *
     * @param scenic     景区名
     * @param ticketType 票种
     * @return 内部格式的查询结果（"|"分隔的原始字段串）
     * @throws IllegalStateException 当景区为"已停业景区"时，模拟内部系统故障
     */
    public String queryTicket(String scenic, String ticketType) {
        // 模拟内部系统故障：真实系统里这里可能是数据库挂了、依赖系统超时等，异常信息只有内部人才看得懂
        if ("已停业景区".equals(scenic)) {
            throw new IllegalStateException("内部错误:票务数据库连接失败(SCN-5001, scenic=" + scenic + ")");
        }
        // 内部格式：OK|景区|票种|票价|余量——这种"内部话"只有景区自己人认识，游客看不懂也不需要懂
        return "OK|" + scenic + "|" + ticketType + "|120|剩余999";
    }
}
