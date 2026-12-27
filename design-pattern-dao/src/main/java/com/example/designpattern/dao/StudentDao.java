package com.example.designpattern.dao;

import java.util.List;

/**
 * 【数据访问对象】(Data Access Object,J2EE 模式)——数据访问接口,定义对数据源的增删改查契约。
 * <p>
 * 类结构:该接口在本模式中扮演"数据访问接口 DAO"角色,
 * 由 StudentDaoImpl 实现,被业务层(DaoDemo)以接口类型引用并调用,
 * 位于业务逻辑与具体数据源之间,是两者解耦的契约层。
 * <p>
 * 设计思路:业务层只面向接口编程,完全不知道数据来自数据库、内存还是缓存;
 * 换存储实现只需替换实现类,业务代码零改动,
 * 解决了业务逻辑与数据访问代码纠缠在一起、难以测试和替换的痛点。
 * <p>
 * 适用场景:需要将业务逻辑与持久化细节分离的任何应用;
 * 对应实际框架中的 MyBatis Mapper 接口、Spring Data JPA 的 Repository 接口、
 * J2EE 中的 DAO 接口设计等。
 * <p>
 * 通俗理解:餐厅的菜单(接口,即约定"必须提供哪些菜"的合同)——你只对服务员说
 * "来碗面、加个蛋"(调用接口方法),至于后厨用铁锅还是蒸箱做出来
 * (数据来自数据库还是内存),你完全不用管;
 * 哪天换了厨师(换实现类),你点菜的方式也一点不变。
 */
public interface StudentDao {

    /**
     * 查询全部学生:返回数据源中所有学生记录。
     * @return 包含全部学生实体的列表
     */
    List<Student> getAllStudents();

    /**
     * 按编号查询单个学生。
     * @param id 学生编号
     * @return 匹配的学生实体,不存在时返回 null
     */
    Student getStudent(int id);

    /**
     * 更新学生信息:按传入实体的编号定位记录并更新其内容。
     * @param student 携带新信息的学生实体
     */
    void updateStudent(Student student);

    /**
     * 按编号删除学生。
     * @param id 待删除的学生编号
     */
    void deleteStudent(int id);
}
