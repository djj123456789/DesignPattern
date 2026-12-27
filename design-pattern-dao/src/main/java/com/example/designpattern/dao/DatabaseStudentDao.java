package com.example.designpattern.dao;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 【数据访问对象】(Data Access Object,J2EE 模式)——DAO 实现类(数据库版),用 Map 模拟数据库表的按主键存取。
 * <p>
 * 类结构:该实现类在本模式中扮演"DAO 实现类"的另一种具体实现角色,
 * 与 StudentDaoImpl 并列实现 StudentDao 接口,
 * 内部以 LinkedHashMap(按插入顺序保持的键值对集合,key 为主键 id)模拟数据库表,
 * 被业务层(DaoDemo)经接口类型间接调用,业务层对其内部结构一无所知。
 * <p>
 * 设计思路:刻意采用与内存版不同的存储结构(按主键直接定位,类比"SELECT ... WHERE id = ?"
 * 走索引查询)与不同的输出文案,模拟"数据库实现";
 * 演示换实现时业务层代码零改动——调用方只认 StudentDao 接口,
 * 存储从内存换到"数据库"只需替换 new 后面的实现类名,这正是 DAO 模式的核心价值。
 * <p>
 * 适用场景:数据访问需要与业务逻辑隔离、存储介质可能迁移(内存→数据库→缓存)的场景;
 * 对应实际框架中的 MyBatis Mapper 实现类、Spring Data JPA 生成的 Repository 代理实现等。
 * <p>
 * 通俗理解:后厨换了一位新厨师——菜单(接口)还是同一张,
 * 新厨师改用蒸箱(Map 按编号定位取食材)而不是冰箱列表(ArrayList)来做菜,
 * 顾客点菜的方式一点不变,前台也完全无感知。
 */
public class DatabaseStudentDao implements StudentDao {

    /** 模拟数据库表:以 Map 按主键 id 定位记录,与内存版 ArrayList 采用不同结构,展示实现可自由替换 */
    private Map<Integer, Student> studentTable;

    /**
     * 构造时模拟"连接数据库并装载已有记录",预置 2 条初始数据,
     * 使演示程序一启动即可进行查询操作。
     */
    public DatabaseStudentDao() {
        // 模拟打开数据库连接并建表:打印一句日志,示意数据来自"数据库"而非内存
        System.out.println("【数据库版】模拟连接数据库，装载学生表数据...");
        // 用 LinkedHashMap 保持插入顺序,让整批查询的输出顺序稳定可预期
        studentTable = new LinkedHashMap<Integer, Student>();
        studentTable.put(1, new Student(1, "张三"));
        studentTable.put(2, new Student(2, "李四"));
    }

    /**
     * 查询全部学生:把表中全部记录包装成列表返回,
     * 调用方拿到的就是数据源当前的全部记录。
     * @return 包含全部学生实体的列表
     */
    @Override
    public List<Student> getAllStudents() {
        // 把 Map 的值集合整体转成列表返回:模拟 "SELECT * FROM student"
        return new ArrayList<Student>(studentTable.values());
    }

    /**
     * 按编号查询单个学生:直接按主键在 Map 中定位,
     * 模拟真实 DAO 中"SELECT ... WHERE id = ?"走主键索引的查询方式。
     * @param id 学生编号
     * @return 匹配的学生实体;未找到时返回 null
     */
    @Override
    public Student getStudent(int id) {
        // 按主键一次定位,无需遍历:与内存版线性遍历形成对比,说明实现细节由实现类自己决定
        return studentTable.get(id);
    }

    /**
     * 更新学生信息:先按主键定位记录,存在才更新姓名,
     * 模拟真实 DAO 中"UPDATE ... SET ... WHERE id = ?"并附带存在性检查。
     * @param student 携带新信息的学生实体
     */
    @Override
    public void updateStudent(Student student) {
        Student target = getStudent(student.getId());
        if (target != null) {
            target.setName(student.getName());
        }
        System.out.println("【数据库版】已更新学号 " + student.getId() + " 的学生记录");
    }

    /**
     * 删除学生:按主键直接从 Map 中移除记录,
     * 模拟真实 DAO 中"DELETE ... WHERE id = ?"的按主键删除。
     * @param id 待删除的学生编号
     */
    @Override
    public void deleteStudent(int id) {
        // 按主键一次删除:Map 按 key 定位,无需像内存版那样遍历查找
        studentTable.remove(id);
        System.out.println("【数据库版】已删除学号 " + id + " 的学生记录");
    }
}
