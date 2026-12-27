package com.example.designpattern.tabledatagateway;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 【表数据网关模式】(Table Data Gateway,数据访问类)——变体二(Data Mapper):把行数据翻译成类型化实体
 * 角色:数据映射器(Data Mapper)——网关与领域对象之间的翻译层
 * 类结构:组合 UserTableGateway 获取行数据(Map),再翻译成 UserEntity 返回;
 *         自身不直接碰模拟数据库,存取细节仍由网关统一负责——两者分层协作。
 * 设计思路:Data Mapper 是表数据网关的自然演进:网关管存取、Mapper 管翻译(映射),
 *         上层代码拿到的是有类型的实体而非裸 Map——类型安全;翻译逻辑集中在一处,
 *         列名→字段的对应关系只写一次,表结构变化时只需改这一处映射。
 * 适用场景:MyBatis 的 resultMap(把 SQL 结果列映射到 POJO 字段)即 Data Mapper 思想。
 * 通俗理解:网关是"窗口",Mapper 是窗口里的"翻译员"——你递上编号(主键),翻译员去窗口
 *         取回手写单据,再誊成打印表格(实体)交给你。
 */
public class UserMapper {

    /** 底层表网关(数据来源,翻译员只找它取单据) */
    private final UserTableGateway gateway;

    /**
     * 创建映射器
     * @param gateway 底层表网关(数据来源)
     */
    public UserMapper(UserTableGateway gateway) {
        this.gateway = gateway;
    }

    /**
     * 按主键查实体
     * @param id 主键
     * @return 类型化实体;不存在返回 null
     */
    public UserEntity findEntityById(int id) {
        Map<String, Object> row = gateway.findById(id);
        return row == null ? null : mapToEntity(row);
    }

    /**
     * 查全表实体
     * @return 全部实体
     */
    public List<UserEntity> findAllEntities() {
        List<UserEntity> entities = new ArrayList<UserEntity>();
        for (Map<String, Object> row : gateway.findAll()) {
            entities.add(mapToEntity(row));
        }
        return entities;
    }

    /**
     * 行数据 → 实体:列名到字段的翻译(映射)集中在这一处
     * @param row 行数据(Map)
     * @return 翻译后的实体
     */
    private UserEntity mapToEntity(Map<String, Object> row) {
        // 从 Map 取出的 Object 必须强转成具体类型——这份强转工作正是 Mapper 存在的意义
        return new UserEntity((Integer) row.get(UserTableGateway.COL_ID),
                (String) row.get(UserTableGateway.COL_NAME),
                (Integer) row.get(UserTableGateway.COL_AGE));
    }
}
