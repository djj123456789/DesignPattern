package com.example.designpattern.threadspecificstorage;

/**
 * 【线程特有存储模式】(Thread-Specific Storage，并发模式)——业务服务（BusinessService）：业务处理者
 * 职责：模拟真正的业务逻辑——从 UserContext 取出"当前线程的用户"办理业务；
 *      业务代码完全不知道"用户从哪来"，只知道"用当前线程的用户"。
 * 角色：具体逻辑（TSObject）——使用线程特有存储的消费者：与 UserContext 协作，绝不关心线程细节。
 * 类结构：process(businessName) 方法：取当前线程用户 → 打印线程名 + 用户 + 业务名；
 *      用户为 null 时按"游客"处理（防御未登录场景）。
 * 设计思路：业务方法与"当前用户"的绑定是隐式的——同一份 process 代码，
 *      张三线程调用就拿张三办业务、李四线程调用就拿李四办业务；
 *      这正是线程特有存储的威力：参数表不用到处传"用户"（白话：不用人手一份用户名单），上下文跟着线程走。
 * 适用场景：分层架构中的 Service 层——Controller 在线程入口放入登录用户，
 *      任何深层的 Service/DAO 都能直接取到，不用层层传参。
 * 通俗理解：银行柜员（BusinessService）办业务时不问"你是谁"——柜台窗口（线程）早就绑定好了
 *      当前客户（线程里存的用户），换一个窗口（换线程）自然就是另一位客户，不会搞混。
 */
public class BusinessService {

    /**
     * 处理一笔业务：使用"当前线程自己的用户"
     *
     * @param businessName 业务名称（仅用于打印）
     */
    public void process(String businessName) {
        String threadName = Thread.currentThread().getName();
        User user = UserContext.getCurrentUser(); // 直接取当前线程的用户，不需要参数传递
        if (user == null) {
            // 防御：当前线程没登录过用户（如主线程/陌生线程），按游客处理，绝不报错串号
            System.out.println("  [" + threadName + "] 办理「" + businessName + "」：当前线程无登录用户，按游客处理");
        } else {
            System.out.println("  [" + threadName + "] 办理「" + businessName + "」：" + user + " 的业务，办理成功");
        }
    }
}
