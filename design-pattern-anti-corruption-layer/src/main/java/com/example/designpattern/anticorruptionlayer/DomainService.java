package com.example.designpattern.anticorruptionlayer;

/**
 * 【防腐层模式】(Anti-Corruption Layer，DDD 架构类)——领域服务：只认识干净领域对象，绝不直接接触遗留系统
 * <p>
 * 角色：领域服务（Domain Service）——新系统的业务方，防腐层模式三大角色之一。
 * 类结构：DomainService 的方法签名只接受 Customer（干净领域对象），体内只用
 *         标准字段名（getName/getCity/getPhone/getRegisterDate）执行业务，
 *         代码里不出现任何遗留系统的土话或脏格式处理。
 * 设计思路：领域服务代表"新系统"，它若直接消费遗留数据，土话就会顺着代码蔓延，
 *         最终整个领域都被污染（这就是"腐蚀"的由来）；防腐层把脏数据在门口翻译干净，
 *         领域服务才能心无旁骛地只写业务。防腐层与适配器的区别：
 *         适配器强调"接口形状转换"（把一个接口适配成另一个接口），
 *         防腐层强调"隔离与翻译"（把外部土话翻译成领域语言，并挡住外部变化）。
 * 适用场景：DDD 项目中新建系统的核心业务服务（开户、授信、下单等）。
 * 通俗理解：本类就是境内收货的商家——只签收标准货（干净对象），
 *         从不过问货物在海关（防腐层）经过了什么检查翻译，更不需要学海外供货商的土话。
 */
public class DomainService {

    /**
     * 为新客户创建账户：只消费干净领域对象，全流程使用标准字段
     * @param customer 防腐层翻译后的干净领域对象
     */
    public void onboardCustomer(Customer customer) {
        System.out.println("【领域服务】为新客户创建账户：姓名=" + customer.getName()
                + "，性别=" + customer.getGender()
                + "，城市=" + customer.getCity()
                + "，手机=" + customer.getPhone()
                + "，注册日期=" + customer.getRegisterDate()
                + "（注意：领域服务全程只见干净字段，零土话、零脏格式处理）");
    }
}
