package com.example.designpattern.valuelisthandler;

import java.util.ArrayList;
import java.util.List;

/**
 * 【值列表处理器】(Value List Handler,J2EE 模式)——数据访问对象:模拟数据库层,提供全量取与按页取两种方式。
 * <p>
 * 意图:模拟"数据库里有 25 条学生记录"的数据源,供分页与全量两种取法对比。
 * 角色:数据访问对象(DAO/数据源),值列表处理器三大角色之一。
 * 类结构:内部以 ArrayList 承载 25 条学生数据;提供 fetchAll() 一次性全量取、
 *         fetchPage(start, count) 按起始位置与条数取、getTotal() 返回总条数;
 *         被 ValueListHandler 绑定、被 ValueListHandlerDemo 直接调用做对比。
 * 设计思路:用内存列表模拟数据库表,fetchPage 相当于 SQL 的
 *         "SELECT ... LIMIT start, count"(取第 start 条起的 count 条);
 *         值列表处理器只依赖 fetchPage/getTotal 两个接口,不必知道表在哪、有多大。
 * 适用场景:对应真实 DAO/Mapper 中"全量查询"与"分页查询"两组方法;
 *           MyBatis 的 RowBounds 或分页插件最终也会翻译成类似 fetchPage 的按页 SQL。
 * <p>
 * 通俗理解:档案室——你要么让它把 25 个档案盒一次性全搬到桌上(全量),
 *         要么每次只让它送一页 10 盒(分页),档案室里具体怎么摆你不用管。
 */
public class StudentDao {

    /** 记录总数:模拟数据库表的总行数 */
    public static final int TOTAL = 25;

    /** 内存数据源:模拟数据库表,25 条学生记录 */
    private final List<Student> students;

    /**
     * 构造:生成 25 条学生记录(编号 1~25,分数用固定公式生成保证每次运行结果一致)。
     */
    public StudentDao() {
        students = new ArrayList<Student>();
        for (int i = 1; i <= TOTAL; i++) {
            // 分数取 50 + (i * 7) % 50,落在 50~99 之间,公式固定、结果可复现
            students.add(new Student(i, "学生" + i, 50 + (i * 7) % 50));
        }
    }

    /**
     * 一次性全量取回全部记录(对比用)。
     * 为什么仅作对比:一次性把 25 条(真实场景可能是 25 万条)全部装入客户端内存,
     * 内存占用高、等待时间长,这正是值列表处理器要避免的用法。
     * @return 全部学生记录
     */
    public List<Student> fetchAll() {
        List<Student> all = new ArrayList<Student>();
        all.addAll(students);        // 拷贝一份返回,模拟数据库把全部结果集传给客户端
        return all;
    }

    /**
     * 按页取记录:返回从 start 位置开始的至多 count 条(模拟 LIMIT start, count)。
     * @param start 起始位置(从 0 开始)
     * @param count 期望条数
     * @return 本页学生记录;start 越界时返回空列表
     */
    public List<Student> fetchPage(int start, int count) {
        List<Student> page = new ArrayList<Student>();
        // 越界保护:最后不足一页时只取剩余部分,start 越界时循环不执行、返回空列表
        int end = Math.min(start + count, students.size());
        for (int i = start; i < end; i++) {
            page.add(students.get(i));
        }
        return page;
    }

    /**
     * 获取记录总数:供值列表处理器判断是否还有下一页。
     * @return 总记录条数
     */
    public int getTotal() {
        return students.size();
    }
}
