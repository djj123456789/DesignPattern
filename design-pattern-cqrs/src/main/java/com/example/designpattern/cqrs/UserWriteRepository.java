package com.example.designpattern.cqrs;

import java.util.HashMap;
import java.util.Map;

/**
 * 【命令查询职责分离模式】（CQRS，架构类）——写仓库：模拟"写库"，只服务写操作
 * 意图：作为命令侧专属的数据存储，只接受写入与按 id 读取最新值，不提供复杂查询。
 * 角色：写仓储（Write Repository），CQRS 数据层按职责拆分的两半之一。
 * 类结构：内部用 Map&lt;Integer, User&gt; 模拟写库（如 MySQL 主库）；被 UserCommandService
 *         写入与读取，绝不被查询服务使用。
 * 设计思路：读写分离后，写库只承载"命令要落在哪"的职责，结构简单、写入快；
 *         真实系统中写库通常是关系型数据库主库，读库是专门的从库或搜索引擎。
 * 适用场景：真实框架对照——MySQL 主从架构中的主库（master）角色。
 * 通俗理解：写仓库就是仓库的入库登记处——只管把货收进来、登记造册，
 *         不负责给顾客查货；查货请去门口的展示区（读仓库）。
 */
public class UserWriteRepository {

    /** 模拟写库：主键 id → 写侧用户实体（真实系统这里通常是 MySQL 主库） */
    private final Map<Integer, User> users = new HashMap<Integer, User>();

    /**
     * 保存用户到写库：不存在则新增，存在则覆盖（模拟 upsert 语义）
     * @param user 要保存的用户实体
     */
    public void save(User user) {
        users.put(user.getId(), user);
    }

    /**
     * 按 id 从写库读取用户（仅供命令侧使用：命令修改前要先取到旧值）
     * @param id 用户编号
     * @return 写侧用户实体；不存在时返回 null
     */
    public User findById(int id) {
        return users.get(id);
    }
}
