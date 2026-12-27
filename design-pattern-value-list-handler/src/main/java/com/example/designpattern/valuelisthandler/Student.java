package com.example.designpattern.valuelisthandler;

/**
 * 【值列表处理器】(Value List Handler,J2EE 模式)——数据对象:学生记录,大结果集中的一行数据。
 * <p>
 * 意图:作为查询结果的最小数据单元,在分页过程中被逐页取出与消费。
 * 角色:数据对象(Value Object/数据载体),值列表处理器三大角色之一。
 * 类结构:被 StudentDao 持有(25 条数据源元素)、被 ValueListHandler 按页返回、
 *         被 ValueListHandlerDemo 的 main 逐页消费。
 * 设计思路:数据对象只装数据(学号、姓名、分数),大小固定;
 *         分页遍历时客户端任一时刻只需持有"一页"数量的对象,
 *         而不是把全部记录的对象都堆在内存里。
 * 适用场景:对应实际框架中的实体/DTO,以及 MyBatis RowBounds 分页查询返回的每一行记录。
 * <p>
 * 通俗理解:通讯录里的一行——学号、姓名、分数三个格子,分页翻看时一次只看一页的格子。
 */
public class Student {

    /** 学生编号 */
    private final int id;

    /** 学生姓名 */
    private final String name;

    /** 学生分数 */
    private final int score;

    /**
     * 构造:一次给定完整的一行数据。
     * @param id 学生编号
     * @param name 学生姓名
     * @param score 学生分数
     */
    public Student(int id, String name, int score) {
        this.id = id;
        this.name = name;
        this.score = score;
    }

    /**
     * 获取学生编号。
     * @return 学生编号
     */
    public int getId() {
        return id;
    }

    /**
     * 获取学生姓名。
     * @return 学生姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 获取学生分数。
     * @return 学生分数
     */
    public int getScore() {
        return score;
    }

    /**
     * 重写 toString:便于演示打印每行记录。
     * @return 形如 Student[id=1, name=学生1, score=57] 的字符串
     */
    @Override
    public String toString() {
        return "Student[id=" + id + ", name=" + name + ", score=" + score + "]";
    }
}
