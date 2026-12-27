package com.example.designpattern.featureflag;

/**
 * 【特性开关模式】（Feature Flag，架构类）——开关服务：业务代码查询开关的统一入口
 * 意图：把"问开关"封装成稳定的服务接口，业务代码不直接接触开关存储细节。
 * 角色：开关查询服务（Toggle Service），特性开关模式中供业务读取开关的一方。
 * 类结构：组合持有 FeatureFlags 配置中心；被 FeatureFlagDemo 通过 isEnabled(String)
 *         查询开关、决定走新旧哪条支付路径。
 * 设计思路：业务侧只依赖"开关服务"这一个稳定接口，不依赖开关的存储结构——
 *         将来开关从本地 Map 迁移到远程配置中心（Spring Cloud Config/Nacos），
 *         只要 FeatureFlags 内部实现跟着换，业务代码一行不用改。
 * 适用场景：所有需要按开关分流的功能；真实框架对照 Spring Boot 的
 *          @ConditionalOnProperty、Togglz 的 FeatureManager、LaunchDarkly 的 SDK。
 * 通俗理解：本类就是传达室值班员——各部门（业务代码）想确认"新功能开没开"，
 *         不用自己跑到机房看闸刀，打个电话问值班员（isEnabled）就行；
 *         闸刀搬了家（开关换存储），电话号码（接口）不变。
 */
public class FeatureToggleService {

    /** 组合持有的开关配置中心：开关状态的真身在这里 */
    private final FeatureFlags flags;

    /**
     * 构造开关服务：绑定一个配置中心
     * @param flags 开关配置中心对象
     */
    public FeatureToggleService(FeatureFlags flags) {
        this.flags = flags;
    }

    /**
     * 查询指定开关是否开启（业务代码做路由判断的统一入口）
     * @param key 开关名
     * @return true 表示开关开启，false 表示关闭（含未设置）
     */
    public boolean isEnabled(String key) {
        // 委托（转发）给配置中心查询：开关服务本身不存状态，只提供稳定入口
        return flags.isEnabled(key);
    }
}
