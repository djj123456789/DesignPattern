package com.example.designpattern.roleobject;

/**
 * 【角色对象模式】（Role Object，架构类）——具体角色：借阅者，持有核心对象，提供借书/还书行为
 * 意图：把“一个人”与“一个人在各种场合扮演的角色”分开，领域行为装进角色马甲，动态挂到核心对象上。
 * 角色：具体角色（ConcreteRole）——借阅者马甲。
 * 类结构：实现 Role，持有 CustomerCore 引用（构造器注入核心）；提供 borrowBook/returnBook 两个领域行为；
 *         由 Customer.addRole 挂载，被 RoleObjectDemo 通过 getRole(BorrowerRole.class) 取出使用。
 * 设计思路：借书的全部行为（借/还）封装在借阅者角色类里，核心对象 CustomerCore 一行借书代码都没有——
 *         图书馆场景的行为放进“读者”马甲，投资场景的行为放进“投资者”马甲，各马甲互不干扰（单一职责：一个类只干一件事）。
 * 适用场景：图书馆借阅系统里的读者建模；所有“借还类”行为集合。
 * 通俗理解：同一人（核心）在图书馆时披上“读者马甲”（借阅者角色）——借书、还书全靠这件马甲；
 *         出了图书馆，这件马甲一脱，借书行为就不属于他了。
 */
public class BorrowerRole implements Role {

    /** 角色围绕的核心对象：借书的是“张三”这个人（核心），而不是一个孤立的角色 */
    private final CustomerCore core;

    /**
     * 创建借阅者角色并绑定核心对象（角色必须挂在某个人身上）
     * @param core 核心对象（客户身份证）
     */
    public BorrowerRole(CustomerCore core) {
        this.core = core;
    }

    /**
     * 获取角色名称
     * @return "借阅者"
     */
    @Override
    public String getRoleName() {
        return "借阅者";
    }

    /**
     * 借书（借阅者角色专属行为）
     * @param bookName 书名
     */
    public void borrowBook(String bookName) {
        System.out.println("  [借阅者角色] " + core + " 借阅《" + bookName + "》成功（借书行为由借阅者角色提供，核心类没有借书方法）");
    }

    /**
     * 还书（借阅者角色专属行为）
     * @param bookName 书名
     */
    public void returnBook(String bookName) {
        System.out.println("  [借阅者角色] " + core + " 归还《" + bookName + "》成功");
    }
}
