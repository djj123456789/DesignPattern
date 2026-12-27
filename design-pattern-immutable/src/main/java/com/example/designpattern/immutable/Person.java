package com.example.designpattern.immutable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 【不可变对象模式】(Immutable，并发模式)——人（Person）：构造后不可修改的对象
 * 职责：封装一个人的姓名、年龄、爱好等数据；对象一旦构造完成，任何字段都无法被改动，
 *       所有"修改"操作都返回一个全新的 Person 对象。
 * 角色：不可变对象（Immutable Object）——模式的主角：状态只读，多个线程共享它时无需任何同步。
 * 类结构：Person 的全部字段为 private final（引用一经构造永不变更），不提供任何 setter；
 *         对外只暴露 getter 和"返回新对象的修改方法"（withXxx）；
 *         对可变的 List 字段做"防御性拷贝"（白话：构造函数里复制一份进来，
 *         getter 返回只读包装），堵住从外部改内容的漏洞。
 * 设计思路：不可变性 = 共享安全。对象状态永远不变，任何线程读到的东西都始终一致，
 *         天然免疫"竞态条件"（白话：多个线程同时读写同一数据导致结果错乱）——
 *         没有写操作，自然就没有读写冲突，锁、volatile 全都不需要。
 * 适用场景：值对象（Value Object）、配置参数、缓存键；Java 的 String / BigDecimal /
 *         包装类型（Integer 等）本身都是这个模式；多线程共享的数据结构首选不可变设计。
 * 通俗理解：身份证上的信息——姓名、出生日期刻上去就再也改不了；要"改年龄"只能重新办一张证
 *         （返回新对象），旧证依然有效。旧证谁拿着都放心，因为上面的字永远不会变。
 */
public final class Person {

    /** 姓名：String 本身就是不可变类，直接持有即安全 */
    private final String name;

    /** 年龄：基本类型 + final，构造后不可能被改 */
    private final int age;

    /** 爱好列表：List 本身是可变的，所以要做防御性拷贝（见构造器与 getter） */
    private final List<String> hobbies;

    /**
     * 构造一个不可变 Person
     * 防御性拷贝：把传入的 hobbies 复制到新的 ArrayList 再包成"只读视图"——
     * 这样即使调用方之后修改自己手里的原列表，也不会影响本对象；
     * 反过来，外部拿到 getHobbies() 后想往里加元素会抛 UnsupportedOperationException。
     *
     * @param name    姓名
     * @param age     年龄
     * @param hobbies 爱好列表（构造时会复制一份，外部后续改动不影响本对象）
     */
    public Person(String name, int age, List<String> hobbies) {
        this.name = name;
        this.age = age;
        // 防御性拷贝（白话：不直接引用别人给的列表，而是抄一份归自己管）
        this.hobbies = Collections.unmodifiableList(new ArrayList<String>(hobbies));
    }

    /**
     * 获取姓名
     *
     * @return 姓名（String 不可变，直接返回即可）
     */
    public String getName() {
        return name;
    }

    /**
     * 获取年龄
     *
     * @return 年龄（基本类型按值返回，天然安全）
     */
    public int getAge() {
        return age;
    }

    /**
     * 获取爱好列表（只读视图）
     * 说明：返回的是不可修改的包装列表，任何修改尝试都会抛 UnsupportedOperationException，
     * 从根上保证"谁拿到都只能看、不能改"。
     *
     * @return 只读的爱好列表
     */
    public List<String> getHobbies() {
        return hobbies;
    }

    /**
     * "修改"年龄：不可变对象的修改 = 返回一个字段不同的新对象，原对象纹丝不动
     * 这是不可变模式最核心的用法——没有 setter，但有 withXxx（带修改值的新副本）。
     *
     * @param newAge 新年龄（将体现在返回的新对象上）
     * @return 一个年龄为新值、其余字段与原对象相同的全新 Person；原对象不受任何影响
     */
    public Person withAge(int newAge) {
        // 复用原对象的 name 与 hobbies（它们本来就不可变，可安全共享），只换 age
        return new Person(this.name, newAge, this.hobbies);
    }

    /**
     * "修改"姓名：同样返回新对象，原对象保持不变
     *
     * @param newName 新姓名
     * @return 姓名为新值的全新 Person；原对象不受任何影响
     */
    public Person withName(String newName) {
        return new Person(newName, this.age, this.hobbies);
    }
}
