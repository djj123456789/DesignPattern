package com.example.designpattern.delegation;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;

/**
 * 【委派模式】（Delegation，架构类）——被委派者变体二：文件打印机，把内容打印（写入）到文件
 * 意图：提供打印能力的另一种真实实现，演示"同一接口可以有完全不同的委派目标"。
 * 角色：被委派者（Delegate，真正执行任务的对象），委派模式两大角色之一。
 * 类结构：与 RealPrinter 一样实现 Printer 接口，但"打印"的落点从设备换成磁盘文件；
 *         与 RealPrinter 地位平等、互不感知，可被 DelegatingPrinter 随时换用。
 * 设计思路：与 RealPrinter 形成两种实现变体的对比——调用方（委派者/客户端）看到的
 *         始终是同一个 print(String) 方法，背后是出纸还是写文件完全由运行时注入的
 *         目标对象决定，这就是"面向接口编程 + 组合"带来的替换自由度。
 * 适用场景：日志落盘、导出报表、审计留痕等需要把输出持久化到文件的场景。
 * 通俗理解：文件打印机就是另一台"机器"——同样接任务（print），但产品不是纸而是
 *         磁盘上的文件；前台（委派者）不用知道机房里哪台机器在干，换机器对它无感。
 */
public class FilePrinter implements Printer {

    /** 输出文件路径：打印内容就写到这个文件里 */
    private final String filePath;

    /**
     * 构造文件打印机：指定输出文件路径
     * @param filePath 输出文件的路径（相对当前工作目录或绝对路径均可）
     */
    public FilePrinter(String filePath) {
        this.filePath = filePath;
    }

    /**
     * 打印内容：把内容写入文件（追加模式，多次打印依次追加）
     * @param content 要打印的文本内容
     */
    @Override
    public void print(String content) {
        // try-with-resources（带资源的 try：小括号里声明的资源用完后自动关闭）自动关闭流；
        // FileOutputStream 的第二个参数 true 表示追加写入，不覆盖已有内容
        try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(filePath, true), "UTF-8")) {
            writer.write(content);
            writer.write("\r\n");
            writer.flush();
            System.out.println("[文件打印机] 内容已写入文件：" + filePath);
        } catch (IOException e) {
            // 文件写入失败时打印错误，不让异常中断演示
            System.out.println("[文件打印机] 写入文件失败：" + e.getMessage());
        }
    }
}
