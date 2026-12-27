package com.example.designpattern.anticorruptionlayer;

import java.time.LocalDate;

/**
 * 【防腐层模式】(Anti-Corruption Layer，DDD 架构类)——客户领域模型：翻译后的干净对象，新系统唯一认可的"标准货"
 * <p>
 * 角色：领域模型（Domain Model）——防腐层翻译输出的目标对象，本身不是防腐层的主角，
 *         却是"干净"的评判标准：字段名说人话、格式统一、类型精确。
 * 类结构：Customer 持有客户号/姓名/性别/手机号/注册日期/城市六个字段，全部 final（不可变），
 *         注册日期用类型精确的 LocalDate（而不是遗留系统里的字符串），只提供 getter。
 * 设计思路：领域模型的价值在于"干净"——手机号不带横杠、日期是真日期、城市写全称、
 *         字段名是业务语言；一切"翻译成这副干净样子"的工作都由防腐层负责，
 *         领域服务只认这个模型，永远看不到遗留系统的土话。
 * 适用场景：DDD 项目中限界上下文（Bounded Context，按业务边界划分的子系统）内新写的实体模型。
 * 通俗理解：本类就是"入境标准货物"——海关（防腐层）查验翻译后的货，包装统一、
 *         标签规范、文字标准；境内（新系统）只流通这种标准货。
 */
public class Customer {

    /** 客户号 */
    private final String customerId;

    /** 姓名 */
    private final String name;

    /** 性别（标准值：男/女） */
    private final String gender;

    /** 手机号（标准化：不带横杠） */
    private final String phone;

    /** 注册日期（类型精确的日期，不再是字符串） */
    private final LocalDate registerDate;

    /** 城市（标准全称，不再是缩写土话） */
    private final String city;

    /**
     * 构造一个干净领域对象（全部字段一次给齐，创建后不可修改）
     * @param customerId   客户号
     * @param name         姓名
     * @param gender       性别（男/女）
     * @param phone        手机号（不带横杠）
     * @param registerDate 注册日期
     * @param city         城市全称
     */
    public Customer(String customerId, String name, String gender, String phone,
                    LocalDate registerDate, String city) {
        this.customerId = customerId;
        this.name = name;
        this.gender = gender;
        this.phone = phone;
        this.registerDate = registerDate;
        this.city = city;
    }

    /**
     * 获取客户号
     * @return 客户号
     */
    public String getCustomerId() {
        return customerId;
    }

    /**
     * 获取姓名
     * @return 姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 获取性别
     * @return 性别（男/女）
     */
    public String getGender() {
        return gender;
    }

    /**
     * 获取手机号
     * @return 手机号（不带横杠）
     */
    public String getPhone() {
        return phone;
    }

    /**
     * 获取注册日期
     * @return 注册日期
     */
    public LocalDate getRegisterDate() {
        return registerDate;
    }

    /**
     * 获取城市
     * @return 城市全称
     */
    public String getCity() {
        return city;
    }

    /**
     * 打印干净领域对象的全貌（演示翻译后的标准形态）
     * @return 干净对象的字符串表示
     */
    @Override
    public String toString() {
        return "Customer{客户号='" + customerId + "', 姓名='" + name + "', 性别='" + gender
                + "', 手机号='" + phone + "', 注册日期=" + registerDate + ", 城市='" + city + "'}";
    }
}
