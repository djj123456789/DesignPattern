package com.example.designpattern.twostepview;

import java.util.Date;

/**
 * 【两步视图模式】（Two Step View，PoEAA 架构模式；白话：排版分两步——先把数据整理成统一的"稿件"，
 * 再由美工把稿件排成网页/报表，换输出格式不用重写数据整理）——数据模型：需要展示的领域数据
 * <p>
 * 职责：承载"用户"的原始领域数据（编号、姓名、生日、邮箱），它只关心数据本身，
 * 完全不知道这些数据最终会以网页还是报表的形式呈现。
 * <p>
 * 角色：领域模型（Domain Model）——模式中"被展示的数据"，是两步视图处理流程的输入。
 * <p>
 * 类结构：四个私有字段 id/name/birthday/email + 对应 getter；本模块中由
 * FirstStageView 读取它整理成逻辑视图，再由 WebRenderer/PdfRenderer 渲染成具体格式。
 * <p>
 * 设计思路：数据模型与展示完全解耦（解除绑定，互不依赖）——User 不保存任何"排版信息"
 * （如颜色、字号、HTML 标签），因此同一份数据可以放心地交给任意渲染器。
 * <p>
 * 适用场景：任何需要"一份数据、多种输出"的系统；对照 Spring MVC 中 Controller 交给视图的
 * Model 数据（Model 只放数据，JSP/Thymeleaf 负责排版）。
 * <p>
 * 通俗理解：新闻记者写的原始素材——只是事实本身（谁、何时、何事），既不是报纸版面也不是网页页面，
 * 排成哪种样子是编辑（渲染器）的事。
 */
public class User {

    /** 编号（主键：唯一标识一条记录的字段） */
    private final int id;

    /** 姓名 */
    private final String name;

    /** 生日（领域层保留原始 Date 类型，格式化成什么样由第一步视图决定） */
    private final Date birthday;

    /** 邮箱 */
    private final String email;

    /**
     * 构造一个用户数据模型
     * @param id 用户编号
     * @param name 姓名
     * @param birthday 生日
     * @param email 邮箱
     */
    public User(int id, String name, Date birthday, String email) {
        this.id = id;
        this.name = name;
        this.birthday = birthday;
        this.email = email;
    }

    /**
     * 获取用户编号
     * @return 编号
     */
    public int getId() {
        return id;
    }

    /**
     * 获取姓名
     * @return 姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 获取生日（原始类型，未经格式化）
     * @return 生日
     */
    public Date getBirthday() {
        return birthday;
    }

    /**
     * 获取邮箱
     * @return 邮箱
     */
    public String getEmail() {
        return email;
    }
}
