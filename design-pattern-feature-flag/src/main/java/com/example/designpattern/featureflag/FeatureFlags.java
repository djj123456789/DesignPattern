package com.example.designpattern.featureflag;

import java.util.HashMap;
import java.util.Map;

/**
 * 【特性开关模式】（Feature Flag，架构类；白话：特性开关 = 给新功能装一个"随时可开可关"的电源开关）
 * ——配置中心：集中存放所有开关状态，支持运行时动态修改
 * 意图：把"新功能上线/下线"从"发版改代码"变成"改一个开关值"，让功能灰度可控、随时回滚。
 * 角色：配置中心（Config Store），特性开关模式中存放开关状态的角色。
 * 类结构：内部用 Map&lt;String, Boolean&gt; 保存"开关名 → 开/关"；被 FeatureToggleService
 *         查询、被 FeatureFlagDemo 运行时动态修改。
 * 设计思路：开关与业务代码分离——业务代码只负责"问开关"，开关值存在哪、怎么改，
 *         业务完全不用管；开关集中管理后，同一个开关可以被多个服务同时读取，
 *         一次修改全局生效。
 * 适用场景：新功能灰度上线、紧急降级；真实框架对照 Spring Cloud Config（远程配置中心）、
 *          Nacos、Apollo，以及专门的特性开关平台 Togglz、LaunchDarkly。
 * 通俗理解：本类就是机房里的总电闸箱——每个新功能一路电，闸刀（Map 里的布尔值）
 *         拉上（true）功能通电、拉下（false）功能断电；改闸刀不用改机器本身。
 */
public class FeatureFlags {

    /** 开关表：开关名 → 是否开启（true 开启 / false 关闭） */
    private final Map<String, Boolean> flags = new HashMap<String, Boolean>();

    /**
     * 设置开关状态：开或关，运行时随时可改
     * @param key     开关名（如 "new_payment"）
     * @param enabled true 表示开启，false 表示关闭
     */
    public void setEnabled(String key, boolean enabled) {
        // 直接覆盖写：同一个开关反复设置，最后一次生效——这就是"运行时动态切换"的实现
        flags.put(key, enabled);
    }

    /**
     * 查询开关状态：没设置过的开关一律视为关闭（默认关闭是安全惯例：新功能默认不生效）
     * @param key 开关名
     * @return true 表示开启；未设置过或设置为 false 都返回 false
     */
    public boolean isEnabled(String key) {
        Boolean value = flags.get(key);
        // 默认关闭（fail-safe：宁可新功能不生效，也不能让未经允许的功能跑起来）
        return value != null && value;
    }
}
