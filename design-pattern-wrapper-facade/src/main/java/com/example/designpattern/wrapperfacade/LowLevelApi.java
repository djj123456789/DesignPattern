package com.example.designpattern.wrapperfacade;

/**
 * 【包装外观模式】(Wrapper Facade，架构类)——底层 C 风格 API（模拟）：三个散乱的独立函数，顺序、返回值全靠调用方自己盯
 * 意图：扮演被包装的"底层"——像操作系统提供的 C 函数库那样：打开设备、写数据、
 *      关闭设备是三个互不相干的散函数（散函数：各自独立、没有对象组织的函数），
 *      调用顺序、返回值检查、忘记关闭，每一个坑都得调用方自己踩。
 * 角色：底层函数库（Low-level Functions）——被包装的不可移植、易出错的原始 API。
 * 类结构：全部是静态方法（模拟 C 风格的过程式函数，C 语言没有类，函数都是一条条散着的）：
 *         openDevice() 打开设备、writeData(byte[]) 写数据（失败返回 -1，C 风格的错误码而非异常）、
 *         closeDevice() 关闭设备；内部用 opened 状态模拟真实设备（未打开就写会失败）；
 *         被 DeviceWrapperFacade 包装、被 WrapperFacadeDemo 直接裸调对照。
 * 设计思路：故意设计成 C 库的毛病：错误靠返回值传递（-1），不检查也不会报错；
 *         开关状态是全局的，两次 open 或忘 close 都不会有人提醒——
 *         这些坑正是包装外观要填的。static 方法模拟"散落的函数"，没有对象来替你管理状态。
 * 适用场景（真实框架对照）：Java 眼中的操作系统 C 函数库——文件描述符（fd：操作系统
 *         给打开文件发的号码牌）的 open/read/write/close、套接字（Socket：网络通信端点）
 *         的 socket/connect/send/recv，全是"散函数+错误码"的原始形态；
 *         JDK 的 FileChannel/Socket 正是把它们包装成 OO 类的产物。
 * 通俗理解：一台"傻瓜相机的前身"——老式相机三个旋钮：上弦（openDevice）、按快门
 *         （writeData）、倒片（closeDevice），顺序错了、忘了倒片，胶卷全毁还没人提醒。
 */
public final class LowLevelApi {

    /** 设备打开状态（模拟底层全局状态：像 C 库里全局变量那样，谁都能改、没人守护） */
    private static boolean opened = false;

    /** 私有构造：底层 C 风格 API 没有对象概念，全是静态函数，禁止实例化 */
    private LowLevelApi() {
    }

    /**
     * 打开设备（底层函数）：把设备置为打开状态（模拟 C 的 open() 系统调用）
     */
    public static void openDevice() {
        opened = true;
        System.out.println("  [底层API] openDevice()：设备已打开（模拟操作系统系统调用）");
    }

    /**
     * 写数据（底层函数）：设备未打开时返回 -1（C 风格错误码），成功返回写入字节数
     * 为什么返回 -1 而不是抛异常：模拟 C 库"错误靠返回值传递"的毛病——
     *         调用方不检查返回值，错误就悄悄溜过去，谁也不知道。
     *
     * @param data 要写入的字节数组
     * @return 成功=写入字节数；失败=-1（设备未打开）
     */
    public static int writeData(byte[] data) {
        if (!opened) {
            return -1;  // C 风格错误码：设备没打开，悄悄返回 -1，不检查就发现不了
        }
        System.out.println("  [底层API] writeData()：写入 " + data.length + " 字节成功");
        return data.length;
    }

    /**
     * 关闭设备（底层函数）：把设备置为关闭状态（模拟 C 的 close() 系统调用）
     */
    public static void closeDevice() {
        opened = false;
        System.out.println("  [底层API] closeDevice()：设备已关闭");
    }
}
