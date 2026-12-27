package com.example.designpattern.spatialpartition;

/**
 * 【空间分区模式】(Spatial Partition，游戏编程模式)——游戏单位：有坐标的游戏对象
 * 职责：携带位置（x, y）与名称，是网格分区与附近查询的数据对象。
 * 角色：单位（Unit）——模式的操作对象：放进格子、被附近查询命中。
 * 类结构：被 Grid.addUnit() 放进对应格子，被 Grid.queryNearby()/BruteForceSearcher
 *         查询返回；本模块中由 SpatialPartitionDemo 投放 10 个单位演示查询。
 * 设计思路：单位只带"位置 + 名字"两个最小属性，演示聚焦在"空间查询"本身——
 *         现实游戏单位（玩家、NPC：非玩家角色、怪物）可能带血量、阵营等属性，
 *         空间查询逻辑并不关心这些。
 * 适用场景：游戏中的玩家/怪物/NPC、地图上的商店、LBS（基于位置的服务）中的
 *         POI（兴趣点：地图上的一个有意义的地点）。
 * 通俗理解：地图上的小人——站在某个格子里，有名有姓；"附近有谁"的查询就是在找这些小人。
 */
public class Unit {

    /** x 坐标（格子的列） */
    private final int x;
    /** y 坐标（格子的行） */
    private final int y;
    /** 单位名称 */
    private final String name;

    /**
     * 构造游戏单位
     *
     * @param x    格子 x 坐标
     * @param y    格子 y 坐标
     * @param name 单位名称
     */
    public Unit(int x, int y, String name) {
        this.x = x;
        this.y = y;
        this.name = name;
    }

    /**
     * 获取 x 坐标
     *
     * @return 格子 x 坐标
     */
    public int getX() {
        return x;
    }

    /**
     * 获取 y 坐标
     *
     * @return 格子 y 坐标
     */
    public int getY() {
        return y;
    }

    /**
     * 获取单位名称
     *
     * @return 单位名称
     */
    public String getName() {
        return name;
    }

    /**
     * 计算本单位到某点的欧几里得距离（勾股定理：直角边平方和开根号）
     *
     * @param x 目标点 x 坐标
     * @param y 目标点 y 坐标
     * @return 两点之间的直线距离
     */
    public double distanceTo(int x, int y) {
        int dx = this.x - x;
        int dy = this.y - y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    /**
     * 可读形式：演示打印用
     *
     * @return "名字(x,y)" 形式的字符串
     */
    @Override
    public String toString() {
        return name + "(" + x + "," + y + ")";
    }
}
