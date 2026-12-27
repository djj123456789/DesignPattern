package com.example.designpattern.queryobject;

/**
 * 【查询对象模式】（Query Object，架构类）——查询对象：封装一组查询条件，负责判断某个实体是否命中
 * 意图：把"按什么条件查"从"怎么查"中分离出来，条件本身成为可复用、可传递、可组合的对象。
 * 角色：查询对象（Query），查询对象模式的核心角色。
 * 类结构：由查询构建器 QueryBuilder 负责组装产生；被仓库 UserRepository.find(Query) 使用，
 *         其 matches(User) 方法对每个候选实体做命中判断。
 * 设计思路：传统做法把筛选条件散落成方法参数（find(name, minAge, maxAge, city)），
 *         条件一多签名就爆炸（参数爆炸：参数列表越写越长）、还容易传错位；
 *         查询对象把条件收进一个对象里统一传递，条件字段各自独立判断、互不干扰，
 *         同一个 Query 可以对多份数据反复使用。
 * 适用场景：组合筛选（多条件查询）、条件跨层传递（界面层拼好条件传给数据层）、
 *          分布式查询（查询对象可序列化后发给远端）。
 * 与 Specification（规格）模式对比：查询对象偏"结构化条件"——把条件的值集中放在一个对象里；
 *          规格偏"布尔组合"——用 and/or/not 把小条件拼成大条件。两者可结合使用。
 * 通俗理解：查询对象就是一张"筛选条件单"——上面写着"姓名要包含张、年龄 20~40、城市北京"，
 *         拿着这张单子可以反复去不同柜子里挑人；单子（条件）与挑人动作（查询逻辑）是分开的。
 */
public class Query {

    /** 姓名包含条件：命中者姓名必须包含该子串；为 null 或空串表示"不按姓名筛选" */
    private final String nameContains;
    /** 最小年龄条件：命中者年龄不得小于该值；-1 表示"不限最小年龄" */
    private final int minAge;
    /** 最大年龄条件：命中者年龄不得大于该值；-1 表示"不限最大年龄" */
    private final int maxAge;
    /** 城市条件：命中者城市必须完全等于该值；为 null 或空串表示"不按城市筛选" */
    private final String city;

    /**
     * 构造查询对象：一次封装全部条件
     * @param nameContains 姓名包含子串（null 或空串表示不筛选）
     * @param minAge       最小年龄（-1 表示不限）
     * @param maxAge       最大年龄（-1 表示不限）
     * @param city         城市（null 或空串表示不筛选）
     */
    public Query(String nameContains, int minAge, int maxAge, String city) {
        this.nameContains = nameContains;
        this.minAge = minAge;
        this.maxAge = maxAge;
        this.city = city;
    }

    /**
     * 判断某个用户是否命中本查询的全部条件
     * 判断规则：已设置的条件（非空子串/非 -1）必须全部满足才算命中；
     *         未设置的条件一律放行（不参与判断）——这是"条件可组合"的关键：
     *         每个条件独立判断，用多少条件查、条件之间是什么顺序，互不影响。
     * @param user 被判断的候选用户
     * @return true 表示该用户满足全部已设置条件（命中），false 表示不满足
     */
    public boolean matches(User user) {
        if (user == null) {
            return false;
        }
        // 条件一：姓名包含——设置了子串才判断，未设置直接放行
        if (nameContains != null && !nameContains.isEmpty() && !user.getName().contains(nameContains)) {
            return false;
        }
        // 条件二：最小年龄——-1 表示不限，跳过判断
        if (minAge >= 0 && user.getAge() < minAge) {
            return false;
        }
        // 条件三：最大年龄——-1 表示不限，跳过判断
        if (maxAge >= 0 && user.getAge() > maxAge) {
            return false;
        }
        // 条件四：城市——设置了城市才判断，未设置直接放行
        if (city != null && !city.isEmpty() && !city.equals(user.getCity())) {
            return false;
        }
        // 走到这里说明所有已设置条件全部通过，判定命中
        return true;
    }

    /**
     * 把本查询的条件用中文描述出来（便于打印日志、生成缓存 key 等，查询对象的"自我描述"能力）
     * @return 本查询条件的可读描述
     */
    public String describe() {
        StringBuilder sb = new StringBuilder("查询条件[");
        boolean first = true;
        if (nameContains != null && !nameContains.isEmpty()) {
            sb.append("姓名包含'").append(nameContains).append("'");
            first = false;
        }
        if (minAge >= 0) {
            if (!first) {
                sb.append("，");
            }
            sb.append("年龄≥").append(minAge);
            first = false;
        }
        if (maxAge >= 0) {
            if (!first) {
                sb.append("，");
            }
            sb.append("年龄≤").append(maxAge);
            first = false;
        }
        if (city != null && !city.isEmpty()) {
            if (!first) {
                sb.append("，");
            }
            sb.append("城市=").append(city);
            first = false;
        }
        sb.append("]");
        return sb.toString();
    }
}
