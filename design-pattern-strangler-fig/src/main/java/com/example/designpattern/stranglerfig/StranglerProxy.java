package com.example.designpattern.stranglerfig;

import java.util.HashMap;
import java.util.Map;

/**
 * 【绞杀者模式】（Strangler Fig，架构模式）——绞杀者门面：所有请求的唯一入口，按路由表把流量分给新旧系统
 * <p>
 * 职责：拦截所有业务请求（客户端只认门面，不直接接触新旧系统），
 * 查路由表决定每项功能走新系统还是遗留系统；路由表改一项即可迁移一项，随时可回退。
 * <p>
 * 角色：绞杀者门面 / 代理（Strangler Facade / Proxy）——模式的核心角色。
 * <p>
 * 类结构：持有 LegacySystem 与 NewSystem 两个引用，内部一张路由表 Map&lt;String, Boolean&gt;
 * （功能名 → 是否已迁移到新系统）；提供 queryUser / queryOrder（按路由表转发）、
 * migrate / rollback（改路由表）、queryUserByGray（灰度分流变体）、printRouteTable（查看路由表）。
 * <p>
 * 设计思路：用"门面 + 路由表"把新旧系统的切换封装成一次数据修改——
 * 迁移一项功能只需 migrate("order") 改路由表，不用动客户端、不用停服务；
 * 出问题 rollback 改回来即可，风险完全可控（渐进替换的核心保障）。
 * <p>
 * 适用场景：单体老系统微服务化改造、网关层按功能/用户分流（对照 Spring Cloud Gateway 的路由规则、
 * Nginx 按路径转发）、大版本升级时新旧系统并行。
 * <p>
 * 通俗理解：门面就是"总机话务员"——客户永远只打总机，话务员看转接表决定接给老办公室还是新办公室；
 * 哪块业务搬了家，就改转接表上的那一行，客户号码完全不用变。
 */
public class StranglerProxy {

    /** 遗留系统：未迁移功能的后端 */
    private final LegacySystem legacySystem;

    /** 新系统：已迁移功能的后端 */
    private final NewSystem newSystem;

    /** 路由表：功能名 → 是否已迁移到新系统（true=走新系统，false=走遗留系统） */
    private final Map<String, Boolean> routeTable = new HashMap<String, Boolean>();

    /**
     * 构造门面：初始路由表约定"用户功能已迁移、订单功能未迁移"
     * @param legacySystem 遗留系统
     * @param newSystem 新系统
     */
    public StranglerProxy(LegacySystem legacySystem, NewSystem newSystem) {
        this.legacySystem = legacySystem;
        this.newSystem = newSystem;
        routeTable.put("user", true);    // 用户功能：已迁移，走新系统
        routeTable.put("order", false);  // 订单功能：未迁移，仍走遗留系统
    }

    /**
     * 用户查询：查路由表决定转发给新系统还是遗留系统（客户端只认门面这一个入口）
     * @param userId 用户编号
     */
    public void queryUser(int userId) {
        if (isMigrated("user")) {
            System.out.println("  [门面] 路由：用户功能已迁移 → 转发新系统");
            newSystem.queryUser(userId);
        } else {
            System.out.println("  [门面] 路由：用户功能未迁移 → 转发遗留系统");
            legacySystem.queryUser(userId);
        }
    }

    /**
     * 订单查询：同样按路由表转发
     * @param orderId 订单编号
     */
    public void queryOrder(int orderId) {
        if (isMigrated("order")) {
            System.out.println("  [门面] 路由：订单功能已迁移 → 转发新系统");
            newSystem.queryOrder(orderId);
        } else {
            System.out.println("  [门面] 路由：订单功能未迁移 → 转发遗留系统");
            legacySystem.queryOrder(orderId);
        }
    }

    /**
     * 灰度分流变体：同一项功能不整体切换，而是按用户编号把一部分流量先切给新系统
     * （如偶数编号用户走新系统、奇数走旧系统），先小范围验证新系统稳定性，再全量切换。
     * @param userId 用户编号
     */
    public void queryUserByGray(int userId) {
        if (userId % 2 == 0) {
            System.out.println("  [门面] 灰度路由：用户 " + userId + "（编号为偶数）命中灰度名单 → 新系统（灰度流量）");
            newSystem.queryUser(userId);
        } else {
            System.out.println("  [门面] 灰度路由：用户 " + userId + "（编号为奇数）未命中灰度名单 → 遗留系统");
            legacySystem.queryUser(userId);
        }
    }

    /**
     * 迁移一项功能：把路由表对应项改为 true（迁移 = 改一行配置，代码零修改）
     * @param feature 功能名（如 "order"）
     */
    public void migrate(String feature) {
        routeTable.put(feature, true);
        System.out.println("  [门面] 路由表更新：功能[" + feature + "] 已迁移到新系统");
    }

    /**
     * 回退一项功能：把路由表对应项改回 false（新系统出问题随时切回老系统）
     * @param feature 功能名（如 "order"）
     */
    public void rollback(String feature) {
        routeTable.put(feature, false);
        System.out.println("  [门面] 路由表更新：功能[" + feature + "] 已回退到遗留系统");
    }

    /**
     * 查看当前路由表：直观展示"哪些功能在新系统、哪些还在老系统"
     */
    public void printRouteTable() {
        System.out.println("  [门面] 当前路由表：");
        for (Map.Entry<String, Boolean> entry : routeTable.entrySet()) {
            System.out.println("    - 功能[" + entry.getKey() + "]："
                    + (entry.getValue() ? "已迁移 → 新系统" : "未迁移 → 遗留系统"));
        }
    }

    /**
     * 判断某功能是否已迁移
     * @param feature 功能名
     * @return 已迁移返回 true
     */
    private boolean isMigrated(String feature) {
        Boolean migrated = routeTable.get(feature);
        return migrated != null && migrated;
    }
}
