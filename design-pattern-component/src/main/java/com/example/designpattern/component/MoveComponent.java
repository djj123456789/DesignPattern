package com.example.designpattern.component;

/**
 * 【组件模式】(Component,架构类)——移动组件:让实体能在地上跑,自带位置与速度数据
 * 角色:具体组件(ConcreteComponent)之一
 * 类结构:实现 Component;持自身专属数据 x(当前位置)、speed(每帧移动格数);
 *         update() 里按速度推进位置并打印。
 * 设计思路:组件自带数据(位置属于移动组件而不是实体),"能跑"这个能力连同它的数据被完整
 *         封装在一个类里;实体挂上它就获得移动能力,摘掉它就站住——能力与数据的边界清晰,
 *         组件之间互不干扰。
 * 适用场景:Unity 里控制移动的脚本组件;ECS 中 MoveComponent(位置+速度)是最典型的示例。
 * 通俗理解:移动组件就是给乐高小人装上的"双腿"积木——腿里自带步频(速度)和所处位置(坐标),
 *         装到哪个小人身上哪个小人就会跑。
 */
public class MoveComponent implements Component {

    /** 当前位置(组件自己的数据,不属于实体) */
    private int x;

    /** 每帧移动格数(速度) */
    private final int speed;

    /**
     * 创建移动组件
     * @param speed 每帧移动格数
     */
    public MoveComponent(int speed) {
        this.x = 0;
        this.speed = speed;
    }

    /**
     * 获取当前位置
     * @return 位置(格)
     */
    public int getX() {
        return x;
    }

    /**
     * 更新移动:按速度推进一格位置
     * @param entity 宿主实体(本组件暂时只用它打印名字)
     */
    @Override
    public void update(Entity entity) {
        int before = x;
        x += speed;
        System.out.println("    [移动] 实体[" + entity.getName() + "] 跑动:位置 " + before + " → " + x);
    }
}
