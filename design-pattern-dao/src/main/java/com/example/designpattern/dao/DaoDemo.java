package com.example.designpattern.dao;

/**
 * 【数据访问对象】(Data Access Object,J2EE 模式)模式演示:
 * 内存 CRUD 全流程,展示数据访问层如何隔离业务逻辑。
 * <p>
 * 类结构:本演示类作为程序入口兼业务层角色,
 * 仅以 StudentDao 接口类型引用 StudentDaoImpl,
 * 与具体存储实现完全解耦。
 * <p>
 * 设计思路:按"查全部 → 按 id 查 → 改 → 删 → 再查全部"的完整流程演示 DAO 的增删改查,
 * 全程只面向接口编程,直观证明业务层对数据源实现零依赖。
 * <p>
 * 适用场景:对应实际开发中 Service 层注入 Mapper/Repository 接口进行 CRUD 的写法;
 * 类似 MyBatis 中 @Autowired 注入 StudentMapper、Spring Data JPA 中注入 StudentRepository。
 * <p>
 * 通俗理解:顾客点菜的一条龙体验——你从头到尾只跟服务员(接口)说话,
 * 不问后厨是谁、食材放哪,点菜、改菜、退菜全部走完,
 * 最后再确认一眼桌上菜对不对(查全部验证结果)。
 * <p>
 * 运行方式:java com.example.designpattern.dao.DaoDemo
 */
public class DaoDemo {

    /**
     * 程序入口:按步骤演示 DAO 模式的完整 CRUD 流程。
     * @param args 命令行参数(本演示未使用)
     */
    public static void main(String[] args) {
        System.out.println("========== 数据访问对象（DAO）演示 ==========");

        // 1. 创建 DAO 实现:构造时已预置 2 条初始数据——业务层只用接口类型,不关心实现细节
        StudentDao dao = new StudentDaoImpl();

        // 2. 查全部:展示 DAO 的查询能力,业务层拿到的就是全部数据
        System.out.println("[查全部]");
        for (Student student : dao.getAllStudents()) {
            System.out.println("  " + student);
        }

        // 3. 按 id 查:展示按主键查询能力,与数据库 SELECT ... WHERE 语义一致
        System.out.println("[按 id=1 查询]");
        System.out.println("  " + dao.getStudent(1));

        // 4. 改:先查后改再更新,模拟业务层"取出实体 → 修改字段 → 提交更新"的典型流程
        System.out.println("[更新 id=2 的学生姓名为 王五]");
        Student student = dao.getStudent(2);
        student.setName("王五");
        dao.updateStudent(student);

        // 5. 删:按主键删除,展示 DAO 的删除能力
        System.out.println("[删除 id=1]");
        dao.deleteStudent(1);

        // 6. 再查全部:验证修改与删除均已生效——业务层完全通过接口操作,不感知内存实现
        System.out.println("[再查全部]");
        for (Student s : dao.getAllStudents()) {
            System.out.println("  " + s);
        }

        // 7.【新增演示】换一种 DAO 实现:新增 DatabaseStudentDao(模拟数据库存储)后,
        // 调用方只把 new 后面的实现类名换掉,增删改查的业务代码一行不改——
        // 演示"换实现不影响调用方"这一 DAO 模式核心价值
        System.out.println("[切换到数据库版 DAO，重复同样的增删改查流程]");
        StudentDao databaseDao = new DatabaseStudentDao();

        // 8.【新增演示】对数据库版 DAO 执行与第 2~6 步完全相同的调用序列:查全部 → 按 id 查 → 改 → 删 → 再查全部,
        // 调用代码一字不差,证明业务层只面向 StudentDao 接口编程、与存储实现彻底解耦
        System.out.println("[数据库版·查全部]");
        for (Student dbStudent : databaseDao.getAllStudents()) {
            System.out.println("  " + dbStudent);
        }

        System.out.println("[数据库版·按 id=2 查询]");
        System.out.println("  " + databaseDao.getStudent(2));

        System.out.println("[数据库版·更新 id=2 的学生姓名为 王五]");
        Student dbTarget = databaseDao.getStudent(2);
        dbTarget.setName("王五");
        databaseDao.updateStudent(dbTarget);

        System.out.println("[数据库版·删除 id=1]");
        databaseDao.deleteStudent(1);

        System.out.println("[数据库版·再查全部]");
        for (Student dbS : databaseDao.getAllStudents()) {
            System.out.println("  " + dbS);
        }

        System.out.println("==================================================");
    }
}
