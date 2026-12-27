package com.example.designpattern.valuelisthandler;

import java.util.List;

/**
 * 【值列表处理器】(Value List Handler,J2EE 模式)模式演示:25 条记录按每页 10 条迭代取用,对比一次性全量取。
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 StudentDao（数据源）、ValueListHandler（值列表处理器）
 *         与 Student（数据对象）等模式角色组装起来跑一遍。
 * <p>
 * 演示场景:数据库有 25 条学生记录,客户端按页(每页 10 条)迭代消费,
 *           避免像 fetchAll 那样一次把全部记录装进内存。
 * 类结构:本类为演示入口(客户端 Client),协作对象为 StudentDao(数据源)、
 *         ValueListHandler(值列表处理器)、Student(数据对象)。
 * 设计思路:先演示分页迭代(3 页:10+10+5),再演示 fetchAll 一次性取 25 条,
 *         用"客户端任一时刻持有的对象数"量化对比内存压力,
 *         点明大结果集下分页可减少内存占用与网络往返。
 * 适用场景:对照 MyBatis 分页插件/RowBounds 的分页查询写法。
 * 通俗理解:翻电话本——一次只翻一页看 10 个名字,而不是把整本抄下来摆桌上。
 * 运行方式:java com.example.designpattern.valuelisthandler.ValueListHandlerDemo
 */
public class ValueListHandlerDemo {

    /**
     * 程序入口:演示分页迭代取数与一次性全量取数的对比。
     * @param args 命令行参数(本演示未使用)
     */
    public static void main(String[] args) {
        System.out.println("========== 值列表处理器（Value List Handler）演示 ==========");

        // 1. 创建数据源(25 条)并绑定值列表处理器
        //    演示特征:处理器构造时绑定 DAO,之后客户端只跟处理器打交道,不再持有 DAO
        StudentDao dao = new StudentDao();
        ValueListHandler handler = new ValueListHandler(dao);
        System.out.println("--- 1. 数据源共 " + StudentDao.TOTAL + " 条记录,值列表处理器已绑定 ---");

        // 2. 分页迭代:每页 10 条,while 循环取到没有为止
        //    演示特征:客户端只问"还有没有(hasMore)→取下一页(getNextElements)",
        //    取数细节(游标位置、越界保护)全被处理器屏蔽
        System.out.println("--- 2. 分页迭代取数(每页 10 条) ---");
        int pageNo = 1;
        while (handler.hasMore()) {                       // 只要还有数据就继续取下一页
            List<Student> page = handler.getNextElements(10);
            System.out.println("  [第 " + pageNo + " 页] 取到 " + page.size() + " 条,游标推进到 " + handler.getCursor());
            for (Student student : page) {
                System.out.println("    " + student);
            }
            pageNo++;
        }

        // 3. 取尽之后
        //    演示特征:hasMore() 返回 false 终止循环;
        //    再调 getNextElements 不报错,而是安全返回空列表
        System.out.println("--- 3. 取尽之后再取 ---");
        System.out.println("  hasMore()?" + handler.hasMore());
        List<Student> empty = handler.getNextElements(10);
        System.out.println("  再取一页得到 " + empty.size() + " 条(安全返回空列表,不报错)");

        // 4. 对比:一次性全量取
        //    演示特征辨析:fetchAll 把 25 条同时装入客户端内存;
        //    分页方式任一时刻只装 1 页(最多 10 条),其余 15 条仍在数据库侧
        System.out.println("--- 4. 对比:一次性全量取 ---");
        List<Student> all = dao.fetchAll();
        System.out.println("  fetchAll() 一次取回 " + all.size() + " 条,客户端同时持有 " + all.size() + " 个对象;");
        System.out.println("  分页方式客户端任一时刻最多持有 10 个对象(1 页),其余记录仍在数据库侧;");

        // 5. 收益总结
        //    演示特征辨析:大结果集下分页可减少内存占用与网络往返
        System.out.println("--- 5. 值列表处理器的收益 ---");
        System.out.println("  1) 减少内存占用:25 条只是演示,真实场景 25 万条全量装入内存会直接拖垮客户端;");
        System.out.println("  2) 减少网络往返:真实实现可在处理器内加缓存,一次取多页备用,远程调用次数锐减;");
        System.out.println("  3) 对应 MyBatis 分页插件/RowBounds:把游标翻译成 LIMIT offset, count 按页查询。");

        System.out.println("==================================================");
    }
}
