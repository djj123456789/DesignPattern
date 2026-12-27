package com.example.designpattern.transferobject;

import java.util.ArrayList;
import java.util.List;

/**
 * 【传输对象模式】（Transfer Object，J2EE 模式）——业务对象：封装对传输对象的批量获取与增删改
 * 意图：封装对传输对象的批量获取与增删改，向客户端提供一次往返取整批数据的能力。
 * 角色：业务对象 BO（Business Object，即处理业务规则、负责数据存取与组装的服务端类）——服务端的数据存取与组装层。
 *
 * 类结构：
 * - 持有 List&lt;StudentVO&gt; 数据集合，模拟服务端底层存储；
 * - 客户端通过本类的 getAllStudents/getStudent/updateStudent/deleteStudent
 *   获取与操作整批/单个传输对象，永远不直接接触底层存储结构。
 *
 * 设计思路：把"批量组装传输对象"的职责收口在业务对象内部，
 * 客户端一次调用即拿到整批 VO，避免逐条远程取数的往返开销；
 * 底层存储结构（这里是 List，实际项目可能是数据库）对客户端完全透明。
 *
 * 适用场景：对应实际架构中的 Service/DAO 层——
 * Spring 项目中把 Entity 批量转换为 DTO 返回给前端的 Service 类，或 EJB 中的 Session Bean。
 *
 * 【通俗理解】外卖打包：饭菜一次性装盒一次送到，而不是一根菜一粒米分开跑腿——
 * 把一堆零散数据装进一个盒子，一次传输全部数据，省去多次来回。
 * StudentBO 就是"外卖商家/打包员"：后厨（底层存储 List，实际项目里是数据库）里有什么食材，
 * 顾客看不到也不关心；打包员负责把食材装盒（把字段组装成 StudentVO）、按单号找菜（getStudent 按 id 定位）、
 * 改单（updateStudent 更新盒子里的内容）、退单（deleteStudent）；
 * 顾客喊一声"要整份"（getAllStudents），打包员就把整批盒饭一次端出，顾客不必一份一份来回取。
 */
public class StudentBO {

    /** 内部存储的学生传输对象列表 */
    private List<StudentVO> students = new ArrayList<StudentVO>();

    /**
     * 构造业务对象：预置三条学生数据，模拟数据库中已有的学生记录
     */
    public StudentBO() {
        // 预置初始数据：模拟服务端数据库中已存在的学生记录
        students.add(new StudentVO(1, "张三"));
        students.add(new StudentVO(2, "李四"));
        students.add(new StudentVO(3, "王五"));
    }

    /**
     * 一次性返回全部学生数据（一次远程往返取整批，正是传输对象模式的核心收益）
     * @return 全部学生传输对象列表
     */
    public List<StudentVO> getAllStudents() {
        // 把整份学生列表"一次装盒、整体返回"（整盒端上桌，而不是一个字段一个字段往外递）：
        // 为什么这样做——所有字段一次打包交付，客户端远程取数只需一次往返，免去逐条、逐字段调用的多次来回开销
        return students;
    }

    /**
     * 按编号返回单个学生
     * @param id 学生编号
     * @return 匹配的学生传输对象；不存在时返回 null
     */
    public StudentVO getStudent(int id) {
        // 遍历内存列表按编号匹配：实际项目中这里是数据库查询
        for (StudentVO vo : students) {
            if (vo.getId() == id) {
                return vo;
            }
        }
        return null;                       // 未找到返回 null
    }

    /**
     * 更新学生数据：按编号定位后仅修改姓名
     * @param student 携带新数据的传输对象（以其中的 id 定位要更新的记录）
     */
    public void updateStudent(StudentVO student) {
        // 先按编号定位目标记录：客户端传来的 VO 可能只携带变更后的字段
        StudentVO target = getStudent(student.getId());
        if (target != null) {
            target.setName(student.getName());
        }
        System.out.println("已更新学号 " + student.getId() + " 的学生数据");
    }

    /**
     * 删除学生数据
     * @param id 要删除的学生编号
     */
    public void deleteStudent(int id) {
        // 正序遍历删除首个匹配项，删到即跳出：避免边遍历边删除引发索引错乱
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId() == id) {
                students.remove(i);
                break;
            }
        }
        System.out.println("已删除学号 " + id + " 的学生数据");
    }
}
