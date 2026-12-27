package com.example.designpattern.viewhelper;

/**
 * 【视图助手】(View Helper,J2EE 模式)——数据模型:学生及其各科成绩,视图要展示的原始数据。
 * <p>
 * 意图:作为视图层要渲染的业务数据载体,只存数据、不含任何加工逻辑。
 * 角色:数据模型(Model/数据对象),视图助手三大角色之一。
 * 类结构:被视图助手 StudentHelper.prepareView(...) 读取加工,
 *         被 ViewHelperDemo 的 main 创建后交给助手。
 * 设计思路:模型只负责"装数据",加工(算总分/平均分/等级)全部交给视图助手,
 *         保证职责单一:数据、加工、渲染三者各归其位,谁变了都不牵连别人。
 * 适用场景:成绩单、订单详情、报表等任何"原始数据需要加工后才能展示"的场景;
 *           对应实际框架中的实体类/DTO。
 * <p>
 * 通俗理解:一张空白成绩表——上面只写原始分数,总分平均分这些"算出来的格子"先空着,
 *         等助手(StudentHelper)来填。
 */
public class Student {

    /** 学生姓名 */
    private final String name;

    /** 各科成绩:按固定顺序存放 语文/数学/英语 三科 */
    private final int[] scores;

    /**
     * 构造:一次给定姓名与三科成绩。
     * @param name 学生姓名
     * @param chinese 语文成绩
     * @param math 数学成绩
     * @param english 英语成绩
     */
    public Student(String name, int chinese, int math, int english) {
        this.name = name;
        this.scores = new int[] { chinese, math, english };   // 固定三科,顺序为 语文/数学/英语
    }

    /**
     * 获取学生姓名。
     * @return 姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 获取各科成绩数组。
     * @return 长度为 3 的数组,下标 0/1/2 对应 语文/数学/英语
     */
    public int[] getScores() {
        return scores;
    }

    /**
     * 重写 toString:便于演示打印原始数据,与助手加工后的结果形成对比。
     * @return 形如 Student[name=张三, scores=[95, 92, 90]] 的字符串
     */
    @Override
    public String toString() {
        return "Student[name=" + name + ", scores=[" + scores[0] + ", " + scores[1] + ", " + scores[2] + "]]";
    }
}
