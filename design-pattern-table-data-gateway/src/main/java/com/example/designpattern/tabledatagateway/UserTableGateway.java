package com.example.designpattern.tabledatagateway;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 【表数据网关模式】(Table Data Gateway,数据访问类)——user 表网关:每张数据库表配一个"专用服务窗口",SQL 都封装在窗口里
 * 角色:表网关(Table Gateway)——一张表的所有存取入口
 * 类结构:内部持有模拟数据库(静态 List<Map<String,Object>> 充当 user 表);对外提供
 *         insert(Map)/update(Map)/findById(int)/findAll()/delete(int) 五个行数据操作;
 *         被 TableDataGatewayDemo 演示全 CRUD,被 UserMapper(Data Mapper 变体)复用取行。
 * 设计思路:每表一个网关,SQL(存取细节)集中管理——业务代码只跟网关打交道,永远不见 SQL,
 *         改表结构/换数据库只动网关一个类;行数据用 Map<String,Object>(键值对:列名→值)表达,
 *         网关不把行映射成实体对象——这就是它与 Data Mapper 的核心区别:网关层无类型、
 *         无领域概念,Domain 层(领域层)独立演进;网关方法都做防御性拷贝(进出各复制一份),
 *         防止调用方偷偷改坏"表"里的数据。
 * 适用场景:简单 CRUD 应用、报表/脚本类系统;Spring 中 JdbcTemplate 的每表 DAO
 *         (DAO:数据访问对象,每个 DAO 负责一张表的 SQL)就是典型的表数据网关实践。
 * 通俗理解:银行每张业务表配一个"专用服务窗口"——存钱取钱改信息都去对应窗口,
 *         窗口里怎么办手续(写 SQL)客户完全不用知道;递给你的永远是一张"单据"(Map 行数据)。
 */
public class UserTableGateway {

    /** 列名常量:集中定义,避免各处手写 "id" 字符串写错(如 "naem")编译器也发现不了 */
    public static final String COL_ID = "id";
    public static final String COL_NAME = "name";
    public static final String COL_AGE = "age";

    /** 模拟 user 表:静态列表扮演数据库表(静态 = 所有网关实例共享同一张表) */
    private static final List<Map<String, Object>> USER_TABLE = new ArrayList<Map<String, Object>>();

    /** 自增主键计数器:模拟数据库的 AUTO_INCREMENT */
    private static int nextId = 1;

    /**
     * 插入一行新数据
     * @param row 行数据(列名→值),id 可不填(自动分配自增主键)
     * @param String 行数据 Map 的键类型为 String(即列名都是字符串)
     * @return 插入后的行数据副本(含自动分配的 id)
     */
    public Map<String, Object> insert(Map<String, Object> row) {
        Map<String, Object> copy = new HashMap<String, Object>(row);
        if (copy.get(COL_ID) == null) {
            copy.put(COL_ID, nextId++);   // 模拟数据库自增主键
        }
        USER_TABLE.add(copy);
        return new HashMap<String, Object>(copy);   // 返回副本:调用方改不到表里的数据(防御性拷贝)
    }

    /**
     * 按主键更新一行
     * @param row 行数据,必须含 id(定位要改的行),其余列为新值
     * @param String 行数据 Map 的键类型为 String(即列名都是字符串)
     * @return 更新后的行副本;找不到该 id 返回 null
     */
    public Map<String, Object> update(Map<String, Object> row) {
        Object id = row.get(COL_ID);
        for (Map<String, Object> existing : USER_TABLE) {
            if (id != null && id.equals(existing.get(COL_ID))) {
                existing.putAll(row);   // 用新值覆盖旧值
                return new HashMap<String, Object>(existing);
            }
        }
        return null;
    }

    /**
     * 按主键查一行
     * @param id 主键
     * @return 行数据副本;不存在返回 null
     */
    public Map<String, Object> findById(int id) {
        for (Map<String, Object> row : USER_TABLE) {
            if (row.get(COL_ID).equals(id)) {
                return new HashMap<String, Object>(row);
            }
        }
        return null;
    }

    /**
     * 查全表所有行
     * @return 全部行数据(每行一个独立副本)
     */
    public List<Map<String, Object>> findAll() {
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        for (Map<String, Object> row : USER_TABLE) {
            result.add(new HashMap<String, Object>(row));
        }
        return result;
    }

    /**
     * 删除一行
     * @param id 主键
     * @return 删除成功返回 true,不存在返回 false
     */
    public boolean delete(int id) {
        for (Map<String, Object> row : USER_TABLE) {
            if (row.get(COL_ID).equals(id)) {
                USER_TABLE.remove(row);
                return true;
            }
        }
        return false;
    }
}
