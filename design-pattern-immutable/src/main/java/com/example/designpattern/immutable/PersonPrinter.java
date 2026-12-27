package com.example.designpattern.immutable;

/**
 * 【不可变对象模式】(Immutable，并发模式)——打印者（PersonPrinter）：并发共享读者
 * 职责：扮演"多个线程共享同一个不可变对象"中的读者线程——反复读取 Person 的字段并打印，
 *       验证不加任何锁也不会读到错乱的数据。
 * 角色：读者线程（Reader）——模式价值的验证者：如果对象可变，多个线程同时读写就需要加锁；
 *       因为 Person 不可变，读者可以裸奔（白话：不用任何同步手段）地随便读。
 * 类结构：PersonPrinter 实现 Runnable，持有 Person 引用与读取次数，
 *         run() 中循环打印读取到的字段，并随机小睡让多个线程的输出交错。
 * 设计思路：用"多线程高频读取 + 零同步"来反向证明不可变对象的安全性——
 *         如果这段代码里对象是可变且不加锁的，很可能读到中间状态；
 *         而 Person 不可变，所以输出永远完整一致。
 * 适用场景：演示/验证多线程共享只读数据的安全性；实际项目中日志、监控读取共享配置也是同样道理。
 * 通俗理解：一本印好的书被很多人同时看——谁看都行、同时看也行，反正书上的字不会变，
 *         图书馆不需要给每本书配锁。
 */
public class PersonPrinter implements Runnable {

    /** 共享的不可变 Person：多个 PersonPrinter 线程引用的是同一个对象 */
    private final Person person;

    /** 打印次数：每个线程读多少次 */
    private final int readTimes;

    /**
     * 构造一个读者线程
     *
     * @param person    要反复读取的共享 Person
     * @param readTimes 读取并打印的次数
     */
    public PersonPrinter(Person person, int readTimes) {
        this.person = person;
        this.readTimes = readTimes;
    }

    /**
     * 读者逻辑：反复读取 Person 的全部字段并打印
     * 说明：全程不加 synchronized、不加 volatile、不加锁——不可变对象"共享即安全"。
     */
    @Override
    public void run() {
        for (int i = 1; i <= readTimes; i++) {
            System.out.println("    " + Thread.currentThread().getName() + " 第 " + i
                    + " 次读取：" + person.getName() + "，" + person.getAge() + " 岁，爱好："
                    + person.getHobbies());
            try {
                Thread.sleep(50); // 小睡片刻，让两个线程的输出相互交错
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}
