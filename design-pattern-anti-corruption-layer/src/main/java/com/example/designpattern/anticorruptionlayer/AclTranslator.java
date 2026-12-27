package com.example.designpattern.anticorruptionlayer;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 【防腐层模式】(Anti-Corruption Layer，DDD 架构类)——防腐层：把遗留脏数据校验并翻译成干净领域对象
 * <p>
 * 角色：防腐层（Anti-Corruption Layer）——防腐层模式三大角色之一（核心角色）。
 * 类结构：AclTranslator 是唯一的翻译通道，translate 先识别脏数据格式（井号 or 竖线），
 *         再分发到对应私有翻译方法；私有方法内依次做校验（字段数不对直接拦截）、
 *         标准化（手机去横杠、性别土话转标准、城市缩写转全称、字符串日期转 LocalDate），
 *         最终输出干净 Customer。
 * 设计思路：防腐层 = 翻译 + 校验 + 隔离——外部系统的土话、混乱格式在这里被"海关边检"
 *         全部拦住并翻译成境内标准，领域服务从此只与干净对象打交道；
 *         将来遗留系统改格式（比如分隔符从 # 换成 ;），只需改防腐层一处，
 *         领域模型与领域服务一行不动——这就是"隔离"的价值。
 * 适用场景：DDD 中两个限界上下文（按业务边界划分的子系统）之间的集成、
 *         微服务对接遗留系统（老 CRM/ERP）、对接第三方黑盒接口。
 * 通俗理解：本类就是海关边检——外部货物（遗留数据）一律在海关检查翻译成境内标准，
 *         包装不合规（字段数不对）当场拦截，土话标签（沪、f）当场换成标准译名（上海、女），
 *         不让任何外部"土话"混进境内流通。
 */
public class AclTranslator {

    /** 斜杠日期格式解析器（遗留脏法一：2021/03/15） */
    private static final DateTimeFormatter SLASH_DATE = DateTimeFormatter.ofPattern("yyyy/MM/dd");

    /** 中文日期格式解析器（遗留脏法二：2021年5月20日） */
    private static final DateTimeFormatter CHINESE_DATE = DateTimeFormatter.ofPattern("yyyy年M月d日");

    /**
     * 翻译入口：把遗留脏数据翻译成干净领域对象（识别格式 -> 校验 -> 标准化）
     * @param rawLegacyData 遗留系统的脏数据串
     * @return 翻译后的干净 Customer 对象
     * @throws IllegalArgumentException 数据格式无法识别或字段数不对时抛出（脏数据被拦截在防腐层内）
     */
    public Customer translate(String rawLegacyData) {
        System.out.println("【防腐层】收到外部脏数据：" + rawLegacyData);
        Customer customer;
        if (rawLegacyData.contains("#")) {
            customer = translateHashFormat(rawLegacyData);
        } else if (rawLegacyData.contains("|")) {
            customer = translatePipeFormat(rawLegacyData);
        } else {
            throw new IllegalArgumentException("防腐层拦截：无法识别的遗留数据格式");
        }
        System.out.println("【防腐层】翻译完成，输出干净领域对象：" + customer);
        return customer;
    }

    /**
     * 翻译井号格式（脏法一）：# 分隔、手机带横杠、日期斜杠、城市土话缩写
     * @param raw 井号格式脏数据串
     * @return 干净 Customer 对象
     */
    private Customer translateHashFormat(String raw) {
        String[] parts = raw.split("#");
        validateFieldCount(parts, 6);
        String customerId = parts[0];
        String name = parts[1];
        String gender = parts[2];
        String phone = normalizePhone(parts[3]);
        LocalDate registerDate = LocalDate.parse(parts[4], SLASH_DATE);
        String city = translateCityCode(parts[5]);
        return new Customer(customerId, name, gender, phone, registerDate, city);
    }

    /**
     * 翻译竖线格式（脏法二）：| 分隔、性别土话 f、日期中文格式、城市土话缩写
     * @param raw 竖线格式脏数据串
     * @return 干净 Customer 对象
     */
    private Customer translatePipeFormat(String raw) {
        String[] parts = raw.split("\\|");
        validateFieldCount(parts, 6);
        String customerId = parts[0];
        String name = parts[1];
        String gender = translateGender(parts[2]);
        String phone = normalizePhone(parts[3]);
        LocalDate registerDate = LocalDate.parse(parts[4], CHINESE_DATE);
        String city = translateCityCode(parts[5]);
        return new Customer(customerId, name, gender, phone, registerDate, city);
    }

    /**
     * 校验字段数量：脏数据少字段、多字段都在这里被拦截，绝不带病入境
     * @param parts    切分后的字段数组
     * @param expected 期望的字段数量
     */
    private void validateFieldCount(String[] parts, int expected) {
        if (parts.length != expected) {
            throw new IllegalArgumentException("防腐层拦截：字段数不对（期望 " + expected
                    + " 个，实际 " + parts.length + " 个）");
        }
    }

    /**
     * 手机号标准化：去掉横杠，统一成纯数字
     * @param phone 遗留系统里的手机号（可能带横杠）
     * @return 标准化手机号
     */
    private String normalizePhone(String phone) {
        return phone.replace("-", "");
    }

    /**
     * 性别标准化：土话"f"翻译成标准"女"，其余原样保留
     * @param rawGender 遗留系统里的性别土话
     * @return 标准性别（男/女）
     */
    private String translateGender(String rawGender) {
        if ("f".equalsIgnoreCase(rawGender)) {
            return "女";
        }
        return rawGender;
    }

    /**
     * 城市土话翻译：缩写"沪/浙"翻译成标准全称"上海/浙江"
     * @param cityCode 遗留系统里的城市缩写土话
     * @return 城市标准全称
     */
    private String translateCityCode(String cityCode) {
        if ("沪".equals(cityCode)) {
            return "上海";
        }
        if ("浙".equals(cityCode)) {
            return "浙江";
        }
        return cityCode;
    }
}
