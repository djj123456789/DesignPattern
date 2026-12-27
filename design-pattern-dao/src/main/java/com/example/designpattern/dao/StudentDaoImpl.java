package com.example.designpattern.dao;

import java.util.ArrayList;
import java.util.List;

/**
 * 【数据访问对象】(Data Access Object,J2EE 模式)——DAO 实现类(内存版),模拟数据源。
 * <p>
 * 类结构:该实现类在本模式中扮演"DAO 实现类"角色,
 * 实现 StudentDao 接口,内部以 ArrayList 模拟数据库表,
 * 被业务层(DaoDemo)经接口类型间接调用,业务层对其内部结构一无所知。
 * <p>
 * 设计思路:用内存 ArrayList 模拟数据库,演示数据访问层对业务层的完全透明:
 * 将来把本类替换成真正的 JDBC/MyBatis/JPA 实现时,
 * 业务层代码一行都不用改——这正是 DAO 模式"数据访问与业务分离"的核心价值。
 * <p>
 * 适用场景:数据访问需要与业务逻辑隔离、存储介质可能迁移(内存→数据库→缓存)的场景;
 * 对应实际框架中的 MyBatis Mapper 实现类、Spring Data JPA 生成的 Repository 代理实现等。
 * <p>
 * 通俗理解:后厨里具体做菜的那个人——顾客按菜单点菜(调用接口),
 * 后厨现在从冰箱拿现成食材(内存 ArrayList)把菜做出来;
 * 哪天后厨改成从菜市场进货(换成真正的数据库),顾客点菜的方式依旧不变,
 * 这就是"前台点餐,后厨怎么做不用管"。
 */
public class StudentDaoImpl implements StudentDao {

    /** 内存数据源:模拟数据库表,以列表形式承载全部学生记录 */
    private List<Student> students;

    /**
     * 构造时预置 2 条初始数据,模拟数据库中已有的记录,
     * 使演示程序一启动即可进行查询操作。
     */
    public StudentDaoImpl() {
        students = new ArrayList<Student>();
        students.add(new Student(1, "张三"));
        students.add(new Student(2, "李四"));
    }

    /**
     * 查询全部学生:直接返回内存列表,
     * 调用方拿到的就是数据源当前的全部记录。
     * @return 包含全部学生实体的列表
     */
    @Override
    public List<Student> getAllStudents() {
        return students;
    }

    /**
     * 按编号查询单个学生:线性遍历内存列表匹配编号,
     * 模拟真实 DAO 中"SELECT ... WHERE id = ?"的按主键查询。
     * @param id 学生编号
     * @return 匹配的学生实体;未找到时返回 null
     */
    @Override
    public Student getStudent(int id) {
        for (Student student : students) {
            if (student.getId() == id) {
                return student;
            }
        }
        return null;                      // 未找到返回 null,与数据库查询无结果语义一致
    }

    /**
     * 更新学生信息:先按编号定位记录,存在才更新姓名,
     * 模拟真实 DAO 中"UPDATE ... SET ... WHERE id = ?"并附带存在性检查。
     * @param student 携带新信息的学生实体
     */
    @Override
    public void updateStudent(Student student) {
        Student target = getStudent(student.getId());
        if (target != null) {
            target.setName(student.getName());
        }
        System.out.println("已更新学号 " + student.getId() + " 的学生记录");
    }

    /**
     * 删除学生:按编号找到记录后移除,只删第一条匹配项,
     * 模拟真实 DAO 中"DELETE ... WHERE id = ?"的按主键删除。
     * @param id 待删除的学生编号
     */
    @Override
    public void deleteStudent(int id) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId() == id) {
                students.remove(i);
                break;
            }
        }
        System.out.println("已删除学号 " + id + " 的学生记录");
    }
}
