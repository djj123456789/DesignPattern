package com.example.designpattern.anticorruptionlayer;

import java.util.HashMap;
import java.util.Map;

/**
 * 【防腐层模式】(Anti-Corruption Layer，DDD 架构类)——遗留系统：返回格式混乱、字段土话的"脏数据"的外部老系统
 * <p>
 * 角色：外部系统（Legacy System）——防腐层要隔离的对象，防腐层模式三大角色之一。
 * 类结构：LegacySystem 用内存字典模拟遗留数据库，存两条格式完全不同的脏数据串：
 *         一条井号分隔、手机带横杠、日期斜杠格式、城市用土话缩写"沪"；
 *         另一条竖线分隔、性别用土话"f"、日期中文格式、城市土话"浙"。
 *         findLegacyCustomer 原样吐出脏数据，不做任何整理。
 * 设计思路：遗留系统的典型毛病——格式混乱（不同记录分隔符都不一样）、字段土话
 *         （"沪"、"f"这种只有老员工懂的缩写）、类型随意（日期是字符串）。
 *         新系统绝不能直接消费这些数据，否则领域代码里将到处都是 if-else 土话翻译。
 * 适用场景：模拟真实世界的老 CRM、老 ERP 等常年未动的系统（DDD 语境中另一个限界上下文）。
 * 通俗理解：本类就是"海外供货商"——发货包装五花八门（分隔符都不统一）、
 *         标签全是土话（沪、f），海关（防腐层）不拦着，境内就得人人学土话。
 */
public class LegacySystem {

    /** 遗留数据库（内存字典）：客户号 -> 脏数据串 */
    private final Map<String, String> legacyData = new HashMap<String, String>();

    /**
     * 构造遗留系统并预置两条格式各异的脏数据（模拟历史包袱）
     */
    public LegacySystem() {
        // 脏法一：井号分隔、手机带横杠、日期斜杠、城市土话"沪"
        legacyData.put("1001", "1001#张三丰#男#138-0013-8000#2021/03/15#沪");
        // 脏法二：竖线分隔、性别土话"f"、日期中文格式、城市土话"浙"
        legacyData.put("1002", "1002|李四|f|130-2222-3333|2021年5月20日|浙");
    }

    /**
     * 查询遗留客户数据：原样返回脏数据串（不整理、不翻译，这就是遗留系统的现状）
     * @param customerId 客户号
     * @return 脏数据字符串；查不到时返回 null
     */
    public String findLegacyCustomer(String customerId) {
        return legacyData.get(customerId);
    }
}
