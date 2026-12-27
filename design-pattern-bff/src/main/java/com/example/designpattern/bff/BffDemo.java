package com.example.designpattern.bff;

import java.util.List;

/**
 * 【BFF 模式】(Backend for Frontend，云原生架构类)——演示客户端：同一通用后端，两个 BFF 各自裁剪聚合出不同响应
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 UserService/OrderService（通用后端）、MobileBff/WebBff（BFF 专属后端）等模式角色组装起来跑一遍
 * <p>
 * 演示场景：自助餐定制区——手机端用户和网页端用户口味不同，各自配一个专属取餐台（BFF），
 *         后厨（通用后端）不用管前端差异。
 * 类结构：本类为演示入口（编排者），先后直连通用后端（反例对比）、经 MobileBff 拿精简响应、
 *         经 WebBff 拿全量响应，用两次响应的字符数对比凸显 BFF 的裁剪价值。
 * 设计思路：先演示"手机端直连通用后端"被迫接收全量冗余数据的痛点，
 *         再让两个 BFF 对同一后端各取所需，证明"前端差异不进通用后端"这一核心主张。
 * 适用场景：教学演示，直观展示 BFF 的聚合（把多个后端调用的结果拼成一份）与
 *         裁剪（只挑前端需要的字段）两大动作。
 * 运行方式：java com.example.designpattern.bff.BffDemo
 * 通俗理解：看一场自助餐分餐——手机端顾客取到两样菜（昵称 + 最近一单），
 *         网页端顾客端走整桶（全量信息 + 全部订单），后厨只做了一份菜，谁也没多炒。
 */
public class BffDemo {

    /**
     * 程序入口：演示同一后端经两个 BFF 裁剪聚合出不同响应，并与直连后端形成对比
     *
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== BFF 模式（Backend for Frontend）演示 ==========");
        System.out.println("场景：自助餐定制区——手机端、网页端口味不同，各配一个专属取餐台（BFF），后厨不用管前端差异\n");

        // 1. 通用后端（后厨）：同一套用户服务 + 订单服务，不感知任何前端
        //    演示特征：通用后端只提供"一份菜"（全量数据），谁来吃、吃多少它都不管
        UserService userService = new UserService();
        OrderService orderService = new OrderService();
        System.out.println("--- 通用后端（后厨）已就绪：一份全量用户数据 + 一份全量订单数据 ---");

        // 2. 变体一（反例对比）：手机端没有 BFF，直连通用后端
        //    演示特征：直连后端只能拿到"全家桶"——6 个用户字段 + 3 条订单，手机端实际只需要 2 个字段
        System.out.println("\n--- 变体一（反例）：手机端直连通用后端，被迫接收全量冗余数据 ---");
        User user = userService.getUserById(1001L);
        List<Order> orders = orderService.getOrdersByUserId(1001L);
        System.out.println("  直连拿到的用户全字段: id=" + user.getId() + ", 昵称=" + user.getNickname()
                + ", 邮箱=" + user.getEmail() + ", 手机=" + user.getPhone()
                + ", 地址=" + user.getAddress() + ", 注册时间=" + user.getRegisterTime());
        for (Order order : orders) {
            System.out.println("  直连拿到的订单: 订单号=" + order.getOrderId() + ", 商品=" + order.getProductName()
                    + ", 金额=" + order.getPrice() + ", 时间=" + order.getCreatedTime());
        }
        System.out.println("  痛点：手机端只想要昵称 + 最近一单，却被迫接收全部字段——流量浪费、解析变慢、屏幕放不下");

        // 3. 移动端 BFF：聚合（用户服务 + 订单服务拼成一次响应）+ 裁剪（只挑昵称与最近一单）
        //    演示特征：BFF 是"每个前端一个专属后端"，把前端差异挡在通用后端之外
        System.out.println("\n--- 移动端专属 BFF：裁剪聚合出精简响应 ---");
        MobileBff mobileBff = new MobileBff(userService, orderService);
        String mobileResponse = mobileBff.mobileProfile(1001L);
        System.out.println("  移动端收到的响应: " + mobileResponse);
        System.out.println("  响应大小: " + mobileResponse.length() + " 字符");

        // 4. 网页端 BFF：聚合用户全量字段 + 全部订单
        //    演示特征：同一个通用后端，网页端 BFF 按网页端需求聚合出完全不同的全量响应
        System.out.println("\n--- 网页端专属 BFF：聚合出全量响应 ---");
        WebBff webBff = new WebBff(userService, orderService);
        String webResponse = webBff.webProfile(1001L);
        System.out.println("  网页端收到的响应: " + webResponse);
        System.out.println("  响应大小: " + webResponse.length() + " 字符");

        // 5. 对比总结：同一后端、两个 BFF、两种响应——前端差异只进各自 BFF，通用后端零改动
        //    演示特征：手机端省下大量流量（此处省约 X 字符）；后厨（通用后端）从头到尾一行没改
        System.out.println("\n--- 对比：同一通用后端，两个 BFF 输出不同 ---");
        System.out.println("  手机端响应比网页端少 " + (webResponse.length() - mobileResponse.length())
                + " 字符——裁剪省流量的效果一目了然");
        System.out.println("  关键点：前端差异（谁要哪些字段）全部由 BFF 消化，通用后端 UserService/OrderService 零改动");

        // 6. 边界澄清：BFF 与 API 网关的分工
        //    演示特征：网关管"路由"（把请求导流到哪个服务，如 Spring Cloud Gateway 按路径转发），
        //    BFF 管"裁剪聚合"（给某个前端拼装专属数据）——两者经常配合使用但不互相替代
        System.out.println("\n--- 对照讲解：BFF 与 API 网关的分工 ---");
        System.out.println("  API 网关：管路由（请求该去哪个服务）、鉴权、限流，不关心数据长什么样");
        System.out.println("  BFF：管裁剪聚合（给某个前端拼装专属数据），不关心请求从哪条路来");
        System.out.println("  业界对照：淘宝移动端网关（App 专属 BFF）、GraphQL（让前端按需声明字段，与 BFF 目标一致、手段不同）");

        System.out.println("\n==================================================");
    }
}
