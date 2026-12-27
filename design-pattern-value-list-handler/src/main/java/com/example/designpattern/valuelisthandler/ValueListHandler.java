package com.example.designpattern.valuelisthandler;

import java.util.ArrayList;
import java.util.List;

/**
 * 【值列表处理器】(Value List Handler,J2EE 模式)——值列表处理器:绑定数据源,按页迭代取数据并维护游标。
 * <p>
 * 意图:把大结果集的"分页取数"封装成傻瓜式迭代,客户端只需"有没有下一页→取下一页"。
 * 角色:值列表处理器(Value List Handler),值列表处理器三大角色之一。
 * 类结构:构造时绑定 StudentDao;内部维护游标 cursor(下一次取数的起始位置);
 *         hasMore() 判断是否还有数据,getNextElements(pageSize) 返回下一页;
 *         被 ValueListHandlerDemo 的 main 驱动迭代。
 * 设计思路:取数逻辑(起始位置、越界保护、游标推进)全部内聚在本类,
 *         客户端不再接触 DAO 的分页参数,更不会误传越界下标;
 *         真实场景中处理器内部还可加上缓存(一次向数据库多取几页备用),
 *         进一步减少网络往返次数。
 * 适用场景:列表分页、报表导出、批量处理等大结果集逐页消费场景。
 * MyBatis 对照:MyBatis 分页插件/RowBounds 把"当前页、每页条数"翻译成 LIMIT SQL,
 *              本类的 cursor 就相当于 RowBounds 的 offset(偏移量,即跳过的行数)。
 * <p>
 * 通俗理解:自助取号机——你只按"下一页"按钮,它自己记得发到第几号(游标),
 *         每次吐固定张数的号码(一页),发完告诉你"没有了"。
 */
public class ValueListHandler {

    /** 绑定的数据源:分页取数都经它完成(处理器自己不存数据) */
    private final StudentDao dao;

    /** 游标:下一次取数的起始位置(已取过的记录数) */
    private int cursor;

    /**
     * 构造:绑定数据源,游标从 0(第一条)开始。
     * 为什么构造时绑定:处理器只是"取数的管家",数据必须来自某个 DAO;
     * 绑定后客户端连 DAO 都不必持有,只跟处理器打交道。
     * @param dao 提供 fetchPage/getTotal 能力的数据访问对象
     */
    public ValueListHandler(StudentDao dao) {
        this.dao = dao;
        this.cursor = 0;
    }

    /**
     * 判断是否还有下一页数据。
     * @return true 表示游标未走完全部记录,还有数据可取
     */
    public boolean hasMore() {
        return cursor < dao.getTotal();
    }

    /**
     * 取下一页数据:从游标处取至多 pageSize 条,并自动推进游标。
     * 为什么处理器自己推进游标:客户端无需维护"上次取到哪了"这个易错状态,
     * 连续调用即可依次拿到第 1 页、第 2 页……直到 hasMore() 为 false。
     * @param pageSize 每页条数
     * @return 本页学生记录;无更多数据时返回空列表
     */
    public List<Student> getNextElements(int pageSize) {
        if (!hasMore()) {
            return new ArrayList<Student>();          // 已取完:安全返回空列表,而不是报错
        }
        List<Student> page = dao.fetchPage(cursor, pageSize);   // 委托 DAO 按游标取一页
        cursor += page.size();                        // 推进游标:下次从这里继续取(最后不足一页时也正确)
        return page;
    }

    /**
     * 获取当前游标位置:演示时用于展示处理器内部状态。
     * @return 已取过的记录数
     */
    public int getCursor() {
        return cursor;
    }
}
