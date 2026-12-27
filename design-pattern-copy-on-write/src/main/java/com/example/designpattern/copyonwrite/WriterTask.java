package com.example.designpattern.copyonwrite;

/**
 * 【写时复制模式】(Copy-On-Write，并发模式)——写者线程（WriterTask）：换名单的老师
 * 职责：连续 2 次向名单 add 新同学，每次写都是"复制整表 + 追加 + 替换引用"，
 *      并在写入前后打印旧名单与新名单，把写时复制的过程演出来。
 * 角色：写者（Writer）——唯一改数据的一方，写时复制、整表替换。
 * 类结构：实现 Runnable，持有列表与新同学名字数组；两次写入之间间隔 300ms。
 * 设计思路：写者每次 add 都重抄一份名单——旧名单原样保留（读者手里的照片不受影响），
 *      新名单上墙瞬间完成（一步替换 volatile 引用），任何时刻抬头的人都看到完整名单，
 *      不会看到"写了一半"的名单。
 * 适用场景：配置变更发布、名单更新、元数据刷新等低频写方。
 * 通俗理解：老师拿着一张新抄好的名单走到公告栏前，把旧名单整张揭下、
 *      新名单整张贴上——过程中旧名单完整无缺，正在看的家长自然不受影响。
 */
public class WriterTask implements Runnable {

    /** 要加入名单的新同学 */
    private static final String[] NEW_STUDENTS = {"赵六", "钱七"};

    /** 两次写入之间的间隔（毫秒）：模拟老师抄名单的时间 */
    private static final long WRITE_MILLIS = 300L;

    /** 要修改的名单 */
    private final CopyOnWriteList<String> list;

    /**
     * 构造写者线程
     *
     * @param list 要修改的名单
     */
    public WriterTask(CopyOnWriteList<String> list) {
        this.list = list;
    }

    /**
     * 线程执行体：逐个加入新同学，每次 add 都是"复制整表 + 替换引用"
     */
    @Override
    public void run() {
        String name = Thread.currentThread().getName();
        try {
            for (int i = 0; i < NEW_STUDENTS.length; i++) {
                System.out.println("    [写者] " + name + " 要加入 " + NEW_STUDENTS[i]
                        + "：旧名单 " + list + "（" + list.size() + " 人）");
                list.add(NEW_STUDENTS[i]); // 写时复制：重抄一份多 1 人的新名单，整张替换
                System.out.println("    [写者] 新名单已上墙：" + list + "（" + list.size()
                        + " 人，旧名单原样未动）");
                Thread.sleep(WRITE_MILLIS); // 模拟抄名单的时间
            }
            System.out.println("    [写者] " + name + " 换名单任务完成");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
        }
    }
}
