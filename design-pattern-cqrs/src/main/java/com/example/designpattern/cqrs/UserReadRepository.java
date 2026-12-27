package com.example.designpattern.cqrs;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 【命令查询职责分离模式】（CQRS，架构类）——读仓库：模拟"读库"，存的是专为查询打造的投影
 * 意图：作为查询侧专属的数据存储，只存读侧模型 UserView 并支持按展示需要筛选。
 * 角色：读仓储（Read Repository），CQRS 数据层按职责拆分的两半之一。
 * 类结构：内部用 Map&lt;Integer, UserView&gt; 模拟读库（如 Elasticsearch / Redis / 只读从库）；
 *         被 UserCommandService 同步投影、被 UserQueryService 查询。
 * 设计思路：读库里的数据已经是"查询想要的形状"（带年龄段字段），查询时无需任何计算；
 *         真实系统中读写两边甚至是异构存储（写 MySQL、读 ES），各自按需选型。
 * 适用场景：真实框架对照——MySQL 从库、Elasticsearch 查询索引、Redis 缓存等读侧存储。
 * 通俗理解：读仓库就是仓库门口的展示区——货架上摆的都是按顾客爱看的格式提前
 *         包装好的商品（投影），顾客来了拿起就走，不用去库房翻原始登记本。
 */
public class UserReadRepository {

    /** 模拟读库：主键 id → 读侧用户视图（真实系统这里可能是 Elasticsearch 或从库） */
    private final Map<Integer, UserView> views = new HashMap<Integer, UserView>();

    /**
     * 保存用户视图到读库：不存在则新增，存在则覆盖（保持与写库一致）
     * @param view 要保存的用户视图
     */
    public void save(UserView view) {
        views.put(view.getId(), view);
    }

    /**
     * 按 id 从读库读取用户视图
     * @param id 用户编号
     * @return 读侧用户视图；不存在时返回 null
     */
    public UserView findById(int id) {
        return views.get(id);
    }

    /**
     * 按年龄段查询用户视图：读库按查询需要存储，因此可以直接按年龄段筛选，无需现算
     * @param ageGroup 年龄段（如"青年"/"老年"）
     * @return 该年龄段的全部用户视图（没有则返回空列表）
     */
    public List<UserView> queryByAgeGroup(String ageGroup) {
        List<UserView> result = new ArrayList<UserView>();
        for (UserView view : views.values()) {
            if (ageGroup.equals(view.getAgeGroup())) {
                result.add(view);
            }
        }
        return result;
    }
}
