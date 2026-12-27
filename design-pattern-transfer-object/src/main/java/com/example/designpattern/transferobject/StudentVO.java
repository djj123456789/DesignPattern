package com.example.designpattern.transferobject;

import java.io.Serializable;

/**
 * 【传输对象模式】（Transfer Object，J2EE 模式；J2EE：Java 企业级开发平台标准，规定服务端组件的通用规范）
 * ——传输对象/VO（Value Object，值对象，只装数据不装逻辑的"数据袋子"）：一次调用承载整批学生数据跨层传输
 * 意图：一次调用承载整批学生数据在远程层与业务层之间传递，减少往返次数。
 * 角色：传输对象 TransferObject/VO——纯数据载体。
 * 实现 Serializable：允许对象跨网络/进程边界传输（序列化：把对象转换成可在网络上传送的字节流，接收端再还原成对象）。
 *
 * 类结构：
 * - 纯数据载体（字段 + getter/setter），由业务对象 StudentBO 持有、批量生产并返回给客户端；
 * - 客户端只读取或修改它的数据，位于分层架构中"服务端业务对象 ↔ 客户端"之间的数据传输层。
 *
 * 设计思路：把多笔数据打包进一个可序列化的对象，一次远程调用（客户端调用另一台服务器上的方法，数据必须打包传输）即可传整批，
 * 避免客户端逐条、逐属性调用 getter 造成多次远程往返；
 * 实现 Serializable 使对象可跨 JVM/网络传输，解决"分布式场景下按属性逐次取数开销巨大"的痛点。
 *
 * 适用场景：分布式系统、前后端分离项目中跨层/跨进程的数据传递；
 * 对应 Java EE 的 VO/DTO（DTO：Data Transfer Object，数据传输对象，与 VO 同义的常见叫法）、
 * Spring 中 Controller 返回前端的 DTO、RPC（远程过程调用，Remote Procedure Call）框架的请求/响应对象。
 *
 * 【通俗理解】外卖打包：饭菜一次性装盒一次送到，而不是一根菜一粒米分开跑腿——
 * 把一堆零散数据装进一个盒子，一次传输全部数据，省去多次来回。
 * StudentVO 就是那个"外卖盒"：把学号、姓名这些零散数据一次性装好封盒，
 * 无论送到客户端、服务端还是网络的另一端，都是整盒端上桌——收货方打开盒子（调 getter）即取即用；
 * 想改哪样菜（某个字段），也只需在盒子里换掉它（调 setter），盒子本身的样式（类结构）始终不变。
 */
public class StudentVO implements Serializable {

    /** 序列化版本号：保证跨进程反序列化兼容 */
    private static final long serialVersionUID = 1L;

    /** 学生编号 */
    private int id;

    /** 学生姓名 */
    private String name;

    /** 学生地址(扩展字段):让一次传输打包更多数据,而往返次数不变 */
    private String address;

    /**
     * 构造学生传输对象：一次传入整条学生记录的全部字段
     * @param id   学生编号
     * @param name 学生姓名
     */
    public StudentVO(int id, String name) {
        this.id = id;
        this.name = name;
    }

    /**
     * 读取学生编号
     * @return 学生编号
     */
    public int getId() {
        return id;
    }

    /**
     * 修改学生编号
     * @param id 新的学生编号
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * 读取学生姓名
     * @return 学生姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 修改学生姓名
     * @param name 新的学生姓名
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 读取学生地址(扩展字段)
     * @return 学生地址,未设置时为 null
     */
    public String getAddress() {
        return address;
    }

    /**
     * 修改学生地址(扩展字段):字段扩展只新增读写方法,不改动已有字段与方法行为
     * @param address 新的学生地址
     */
    public void setAddress(String address) {
        this.address = address;
    }

    /**
     * 字符串化：便于客户端打印/记录整批数据
     * @return 形如 StudentVO[id=1, name=张三] 的描述
     */
    @Override
    public String toString() {
        return "StudentVO[id=" + id + ", name=" + name + "]";
    }
}
