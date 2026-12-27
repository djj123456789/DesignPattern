package com.example.designpattern.wrapperfacade;

import java.nio.charset.StandardCharsets;

/**
 * 【包装外观模式】(Wrapper Facade，架构类)——演示客户端：先裸调底层 API 踩坑，再走包装外观享福
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 LowLevelApi（底层 API）、DeviceWrapperFacade（包装外观）等模式角色组装起来跑一遍
 * 类结构：WrapperFacadeDemo 扮演编排者：变体一直接裸调 LowLevelApi 三个静态函数
 *         （散乱、易错、错误悄悄溜走）；变体二用 DeviceWrapperFacade 包装外观
 *         （try-with-resources 自动开关、异常明确）；与 LowLevelApi/DeviceWrapperFacade 协作演示。
 * 设计思路：分六步演示——(1) 变体一（反例）：未打开设备就写数据，底层悄悄返回 -1，
 *         不检查返回值错误就被吞掉；(2) 打开设备后写入成功，但调用方忘了关设备——
 *         资源泄漏无人提醒；(3) 手动补关（收拾烂摊子）；(4) 变体二：包装外观构造即开、
 *         send 自动转字节、try-with-resources 语法保证关闭；(5) 关闭后再 send：得到
 *         明确异常而不是沉默的 -1（错误码→异常的翻译）；(6) 对照 JDK 真实框架讲解。
 * 适用场景：教学演示，直观对比"裸调底层函数"与"OO 外观包装"的安全与便利差异。
 * 运行方式：java com.example.designpattern.wrapperfacade.WrapperFacadeDemo
 * 通俗理解：同一台相机两种拍法——老法师（变体一）自己上弦、自己按快门、自己倒片，
 *         顺序错一次就毁一卷；小白（变体二）用傻瓜相机，按一下全自动，怎么都拍不坏。
 */
public class WrapperFacadeDemo {

    /**
     * 程序入口：演示包装外观模式——裸调底层 API 散乱易错，包装外观简洁安全
     *
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 包装外观模式（Wrapper Facade）演示 ==========");
        System.out.println("玩法：同一台设备，先裸调底层三函数踩坑，再用包装外观一键搞定\n");

        // 1. 变体一：裸调底层 API——顺序错了也没人拦
        //    演示特征：底层 API 的毛病之一"顺序易错"——设备没打开就写数据，
        //    底层只悄悄返回 -1（C 风格错误码），调用方不检查返回值，错误就无声溜走
        System.out.println("【第一步】变体一：裸调底层 API（反例）——没开设备就写数据");
        int code = LowLevelApi.writeData(new byte[]{1, 2, 3});
        System.out.println("  >> 写入返回 " + code + "（-1=失败），不检查返回值的话，这次失败就悄悄溜走了\n");

        // 2. 打开设备再写，然后"忘记关闭"
        //    演示特征：底层 API 的毛病之二"资源易漏"——三个函数互不相干，
        //    没有对象来提醒你"用完要关"，忘记 closeDevice 就是资源泄漏
        System.out.println("【第二步】手动打开设备写入，然后忘记关闭（资源泄漏无人提醒）");
        LowLevelApi.openDevice();
        LowLevelApi.writeData("裸调写入的第一条数据".getBytes(StandardCharsets.UTF_8));
        System.out.println("  >> 调用方忘了 closeDevice——底层全局状态就这样泄漏着，没人提醒\n");

        // 3. 手动补关：收拾烂摊子
        //    演示特征：裸调的负担全在调用方——每一步都得自己记得、自己检查
        System.out.println("【第三步】手动补关（裸调的一切都得自己记）");
        LowLevelApi.closeDevice();
        System.out.println();

        // 4. 变体二：包装外观——构造即开、send 一步到位、try-with-resources 自动关闭
        //    演示特征：包装外观三合一——openDevice 收进构造器（顺序不会错）、
        //    String→byte[] 转换收进 send（细节隐身）、closeDevice 收进 close
        //    （try-with-resources：try 块结束无论正常还是异常都会自动调 close）
        System.out.println("【第四步】变体二：包装外观——傻瓜相机，按一下全自动");
        try (DeviceWrapperFacade device = new DeviceWrapperFacade()) {
            device.send("包装外观发送的第一条消息");
            device.send("包装外观发送的第二条消息");
        }   // try 块结束：close() 被语法自动触发，设备必然关闭
        System.out.println("  >> try-with-resources 已自动关闭设备（即使中途抛异常也会关）\n");

        // 5. 关闭后再 send：明确的异常而不是沉默的 -1
        //    演示特征：底层 API 的毛病之三"错误码易漏"被治愈——-1 被翻译成
        //    IllegalStateException，错误想忽略都难（异常会打断流程，返回值不会）
        System.out.println("【第五步】设备关闭后再 send：包装外观给出明确的 Java 异常");
        DeviceWrapperFacade closedDevice = new DeviceWrapperFacade();
        closedDevice.close();   // 手动提前关闭
        try {
            closedDevice.send("这条会失败");
        } catch (IllegalStateException e) {
            System.out.println("  >> 捕获到异常：" + e.getMessage() + "（对照第一步：同样是失败，这次不会被吞掉）\n");
        }

        // 6. 对照真实框架
        //    演示特征：包装外观在 JDK 里遍地都是——把操作系统 C 函数包装成 OO 类
        System.out.println("【第六步】对照真实世界");
        System.out.println("  - JDK Socket：把操作系统 socket 套接字系统调用包装成对象（构造=创建，close=关闭）");
        System.out.println("  - JDK FileChannel：把文件描述符的 open/read/write/close 包装成通道对象");
        System.out.println("  - BufferedReader：把裸 read(byte[]) 包装成“按行读”的友好接口");
        System.out.println("  - Spring JdbcTemplate：把 JDBC“开连接-建语句-关资源”三步曲包装成一句 queryForList");

        System.out.println("\n==================================================");
        System.out.println("总结：包装外观=用 OO 类包住散乱低层函数——顺序安全、错误明确、资源自动关闭");
    }
}
