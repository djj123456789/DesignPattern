package com.example.designpattern.command;

/**
 * 【命令模式】（Command，行为型）——演示客户端
 * 职责：组装命令模式四角色（客户端/调用者/命令/接收者），演示多槽位遥控器控制电灯并支持撤销。
 * 角色：客户端（Client），负责创建接收者与命令、把命令绑定到调用者并发出请求。
 * 类结构：创建两个接收者（客厅灯、卧室灯）与两对具体命令（LightOnCommand /
 *         LightOffCommand），通过 RemoteControl.setCommand(...) 把命令绑定到调用者
 *         的槽位上；之后的所有操作只面向调用者（pressOn/pressOff/pressUndo），
 *         客户端与接收者之间隔着调用者与命令两层，互不直接接触。
 * 设计思路：演示"发起者—调用者—命令—接收者"完整链路——main 只管创建并绑定，
 *         按下按钮后具体由哪个命令转发给哪个接收者执行，客户端完全不用参与；
 *         同时演示多槽位（同一调用者承载多组命令）与撤销（undo 最近一次操作）。
 * 适用场景：作为模式的演示/教学入口，也可作为真实业务中"控制面板类调用方"的
 *         参考示例。
 * 运行方式：java com.example.designpattern.command.CommandDemo
 * 通俗理解：本类就是"拿着遥控器的人"——他把开灯/关灯的指令纸（命令）分别塞进
 *         遥控器（调用者）的两个按键槽里，然后只管按按钮、按撤销，灯泡（接收者）
 *         的事从头到尾不劳他动手。将来遥控器要控制电视、空调，他也只需多准备
 *         几张新指令纸塞进空槽位，按键和遥控器都不用重新造。
 */
public class CommandDemo {

    /**
     * 演示入口：绑定多槽位命令，演示按键执行、空槽位提示与撤销操作。
     *
     * @param args 命令行参数（本演示未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 命令模式（Command）演示 ==========");

        // 1. 创建接收者：客厅灯与卧室灯（真正干活的业务对象）
        Light livingRoomLight = new Light();
        Light bedRoomLight = new Light();

        // 2. 创建具体命令：把"开/关"动作分别封装成命令对象，构造时注入接收者
        // 演示特征：命令持有接收者引用，客户端只面对命令，不直接操作接收者
        Command livingOn = new LightOnCommand(livingRoomLight);
        Command livingOff = new LightOffCommand(livingRoomLight);
        Command bedOn = new LightOnCommand(bedRoomLight);
        Command bedOff = new LightOffCommand(bedRoomLight);

        // 3. 创建调用者：多槽位遥控器，并把命令绑定到槽位
        // 演示特征：调用者（Invoker）只认识 Command 接口，不认识具体命令与接收者
        RemoteControl remote = new RemoteControl();
        remote.setCommand(0, livingOn, livingOff); // 槽位 0：客厅灯
        remote.setCommand(1, bedOn, bedOff);       // 槽位 1：卧室灯

        // 4. 按下槽位 0 的"开"键 → 客厅灯打开
        System.out.println("按下槽位 0 的开启键（客厅灯）：");
        remote.pressOn(0);
        // 5. 按下槽位 1 的"开"键 → 卧室灯打开
        System.out.println("按下槽位 1 的开启键（卧室灯）：");
        remote.pressOn(1);
        // 6. 按下槽位 0 的"关"键 → 客厅灯关闭
        System.out.println("按下槽位 0 的关闭键（客厅灯）：");
        remote.pressOff(0);
        // 7. 按下"撤销"键 → 撤销最近一次操作（关客厅灯），客厅灯重新打开
        // 演示特征：调用者统一提供撤销入口，具体"怎么撤销"由命令自己定义
        System.out.println("按下撤销键：");
        remote.pressUndo();
        // 8. 再次按下"撤销"键 → 撤销历史已清空，提示没有可撤销的命令
        System.out.println("再次按下撤销键：");
        remote.pressUndo();
        // 9. 按下未绑定命令的空槽位 → 调用者提示无法执行
        // 演示特征：多槽位调用者允许部分槽位空置，不影响已绑定槽位的正常使用
        System.out.println("按下槽位 2 的开启键（空槽位）：");
        remote.pressOn(2);

        System.out.println("==================================================");
    }
}
