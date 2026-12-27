package com.example.designpattern.transferobject;

/**
 * 【传输对象模式】（Transfer Object，J2EE 模式）模式演示：客户端一次调用获取整批学生数据，减少远程往返
 * 意图：演示"一次调用取整批 → 按需修改单个 VO → 再次取整批验证"的典型使用流程。
 *
 * 类结构：
 * - 角色：客户端 Client（演示入口，即调用服务端方法的一方）——只依赖业务对象 StudentBO 与传输对象 StudentVO，
 *   模拟远程调用方，通过整批获取/更新操作与"服务端"交互。
 *
 * 设计思路：全程只需一次整批数据往返即可完成列表展示，
 * 修改也只针对单个 VO 对象，体现传输对象模式"减少远程调用次数、按批传输"的核心价值。
 *
 * 适用场景：模拟前端一次性加载列表数据、修改单条记录后刷新列表的常见交互。
 * 运行方式：java com.example.designpattern.transferobject.TransferObjectDemo
 *
 * 【通俗理解】外卖打包：饭菜一次性装盒一次送到，而不是一根菜一粒米分开跑腿——
 * 把一堆零散数据装进一个盒子，一次传输全部数据，省去多次来回。
 * TransferObjectDemo 演示的就是"一次下单，整盒送到顾客手里"的完整过程：
 * 顾客（客户端）喊一声"来份学生套餐"（getAllStudents 一次调用），打包员（StudentBO）把整盒饭菜（整批 StudentVO）
 * 一次端上桌，而不是为一个字段打一个电话、来回跑好几趟；
 * 顾客想换一道菜，夹出去改一筷子（改单个 VO 再 updateStudent），下一次点单整盒端来的又是新的。
 */
public class TransferObjectDemo {

    /**
     * 程序入口：演示传输对象模式"一次调用取整批数据"的典型使用流程
     * @param args 命令行参数（未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 传输对象（Transfer Object）演示 ==========");

        // 1. 业务对象：模拟远程服务端的数据提供方（客户端不接触底层存储）
        //    （演示特性：客户端只依赖 BO 和 VO 两个入口，服务端内部用什么存储对客户端完全透明）
        StudentBO businessObject = new StudentBO();

        // 2. 客户端一次调用即获取整批学生数据：演示"一次远程往返取代逐条取数"的核心特征
        System.out.println("[客户端一次调用 getAllStudents() 获取整批数据]");
        for (StudentVO vo : businessObject.getAllStudents()) {
            System.out.println("  " + vo);
        }

        // 3. 按编号取单个传输对象并修改：演示对单个 VO 的局部更新
        System.out.println("[更新学号 1 的学生姓名为 赵六]");
        StudentVO student = businessObject.getStudent(1);
        student.setName("赵六");
        businessObject.updateStudent(student);

        // 4. 再次整批获取，验证更新已生效：客户端始终只需整批往返即可刷新视图
        System.out.println("[再次获取整批数据]");
        for (StudentVO vo : businessObject.getAllStudents()) {
            System.out.println("  " + vo);
        }

        // 5.【新增演示】VO 增加地址字段:StudentVO 仅新增 address 字段与 getter/setter(不改已有字段与方法),
        // 整批往返仍是同样的一次 getAllStudents 调用,却多带回整批地址数据——
        // 演示"一次打包更多数据,往返次数不变"的按批传输收益
        System.out.println("[为学号 2 的学生补充地址后，一次调用同时取回姓名与地址]");
        StudentVO voOfNo2 = businessObject.getStudent(2);
        voOfNo2.setAddress("北京市海淀区中关村大街 1 号");
        for (StudentVO vo : businessObject.getAllStudents()) {
            System.out.println("  姓名 = " + vo.getName() + "，地址 = " + vo.getAddress());
        }

        System.out.println("==================================================");
    }
}
