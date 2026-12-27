package com.example.designpattern.wrapperfacade;

import java.nio.charset.StandardCharsets;

/**
 * 【包装外观模式】(Wrapper Facade，架构类)——设备包装外观：把三个散函数包装成一个"拍照"按钮式的 OO 类
 * 意图：把底层 openDevice/writeData/closeDevice 三个易错函数收进一个对象——
 *      构造时自动打开设备、send() 内部自动转字节并检查错误（失败抛异常而不是返回 -1）、
 *      close() 自动关闭；还顺手实现 AutoCloseable 支持 try-with-resources。
 * 角色：包装外观（Wrapper Facade）——模式的核心角色，低层函数与高层调用方之间的"翻译官+管家"。
 * 类结构：implements AutoCloseable（自动关闭能力：配合 try-with-resources 语法，
 *         try 块结束时自动调用 close()）；构造器里调 openDevice()（打开动作收进对象生命周期），
 *         send(String) 把字符串转成 byte[] 后调 writeData（返回值 -1 时抛出异常，把
 *         C 错误码翻译成 Java 异常），close() 调 closeDevice()；被 WrapperFacadeDemo 调用。
 * 设计思路：包装外观解决底层 API 的三类毛病——(1) 顺序易错：构造即打开，对象一出生
 *         就处于可用状态；(2) 错误码易漏：-1 被翻译成 IllegalStateException，错误
 *         想忽略都难；(3) 资源易漏：AutoCloseable + try-with-resources 让"关闭"由语法保证。
 *         所有底层细节（字节转换、状态维护）对调用方完全隐身，只剩 send/close 两个动作。
 * 适用场景（真实框架对照）：JDK 到处都是包装外观——Socket 包装操作系统的 socket 套接字
 *         系统调用、FileChannel 包装文件描述符的 open/read/write/close、
 *         BufferedReader 包装裸 read 提供按行读；Spring 的 JdbcTemplate 包装 JDBC 的
 *         Connection/Statement/ResultSet 三步曲（打开-执行-关闭）也是同一套路。
 * 通俗理解：傻瓜相机——老式相机的上弦、光圈、倒片三旋钮（底层函数）被装进一个壳，
 *         壳上只剩一个"拍照"按钮（send）；按一下，壳内部自动完成全部步骤，
 *         拍完还自动倒片（close）；你要做的只有一件事：按下按钮。
 */
public class DeviceWrapperFacade implements AutoCloseable {

    /**
     * 创建包装外观并立即打开设备：构造即开——对象一出生就处于可用状态，
     * 调用方不可能"忘了先打开设备"（顺序错误被消灭在构造器里）
     */
    public DeviceWrapperFacade() {
        LowLevelApi.openDevice();   // 打开动作收进对象生命周期：对象存在 = 设备已开
        System.out.println("  [包装外观] 设备已就绪（openDevice 在构造器里自动完成，调用方不用管）");
    }

    /**
     * 发送一条文本数据：内部把 String 转成 byte[] 后调底层 writeData，
     * 底层返回 -1（设备异常）时翻译成明确的 Java 异常
     *
     * @param message 要发送的文本
     * @throws IllegalStateException 底层写入失败（返回 -1）时抛出——把 C 错误码翻译成异常
     */
    public void send(String message) {
        byte[] bytes = message.getBytes(StandardCharsets.UTF_8);   // 字符串→字节：转换细节对调用方隐身
        int written = LowLevelApi.writeData(bytes);                // 委托底层函数
        if (written < 0) {
            // 错误码→异常：底层 C 风格"返回 -1"在此被翻译成谁都无法忽视的 Java 异常
            throw new IllegalStateException("设备写入失败（底层返回 " + written + "）");
        }
        System.out.println("  [包装外观] 发送成功：" + message + "（" + written + " 字节）");
    }

    /**
     * 关闭设备（实现 AutoCloseable）：供 try-with-resources 语法自动调用——
     * try 块正常结束或抛异常，都会执行到这里，关闭动作由语法保证、永不遗漏
     */
    @Override
    public void close() {
        LowLevelApi.closeDevice();  // 关闭动作同样收进对象生命周期：对象用完 = 设备已关
        System.out.println("  [包装外观] 设备已关闭（close 由 try-with-resources 自动触发）");
    }
}
