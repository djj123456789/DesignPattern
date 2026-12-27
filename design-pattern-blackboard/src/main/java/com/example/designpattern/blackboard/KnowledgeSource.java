package com.example.designpattern.blackboard;

/**
 * 【黑板】（Blackboard，架构类）——知识源接口：专家的统一契约——"你能否贡献"与"请贡献"
 * 角色：知识源（KnowledgeSource），黑板模式三大角色之一（黑板/知识源/控制器）。
 * 类结构：声明 canContribute（判断当前能否贡献）、contribute（执行贡献）与
 *         getName（专家名，演示打印用）三个方法；
 *         被 PrimeFactorExpert 与 SumOfDigitsExpert 两个专家实现。
 * 设计思路：每个知识源只精通自己的一小块领域（只懂自己领域），
 *         通过 canContribute 声明"什么条件下我能出手"——条件不满足（缺少输入数据）
 *         或该领域结果已产出（不需重复求解）时就袖手旁观；
 *         控制器据此调度，专家之间零耦合、可随时增删。
 * 适用场景：AI 语音识别中每个知识源就是一个"专家模块"（声学专家、语言专家等）；
 *         规则引擎中每条规则也可视为知识源。
 * 通俗理解：就像"专家会诊"——每位专家（知识源）都只回答自己科室的问题，
 *         护士（控制器）挨个问"这位病人您能看吗"（canContribute），
 *         能看的专家才上前诊治（contribute），其他专家不越界也不添乱。
 */
public interface KnowledgeSource {

    /**
     * 判断当前黑板状态下，本专家能否做出贡献
     * @param blackboard 黑板（查看所需输入是否齐备、本领域结果是否已产出）
     * @return true 表示本专家可以贡献，false 表示暂不参与
     */
    boolean canContribute(Blackboard blackboard);

    /**
     * 执行贡献：基于黑板上的现有数据求解，并把结果写回黑板
     * @param blackboard 黑板（读取输入、写入结果）
     */
    void contribute(Blackboard blackboard);

    /**
     * 读取专家名称（演示打印用）
     * @return 专家名称
     */
    String getName();
}
