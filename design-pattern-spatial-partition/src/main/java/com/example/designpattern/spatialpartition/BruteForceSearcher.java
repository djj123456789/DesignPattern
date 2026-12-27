package com.example.designpattern.spatialpartition;

import java.util.ArrayList;
import java.util.List;

/**
 * 【空间分区模式】(Spatial Partition，游戏编程模式)——变体对比：暴力遍历（反例），查附近要扫全图所有单位
 * 职责：queryNearby() 不分格子、挨个遍历全部单位算距离——查询成本随单位总数线性增长
 *         （O(n)：n 个单位就要检查 n 次），用来反衬网格分区"只扫局部"的威力。
 * 角色：反例写法——不是模式角色，是拿来与 Grid（网格分区方案）对比的"反面教材"。
 * 类结构：持有全量单位 List，queryNearby(x, y, radius) 遍历所有单位按距离过滤，
 *         并统计本次遍历了多少个单位供对比。
 * 设计思路：故意用最朴素的"遍历所有单位"实现，演示中与网格查询对比"扫描量"——
 *         网格查一次最多翻 9 个格子（局部单位），暴力查一次要摸一遍全部单位；
 *         单位越多，两者差距越大。
 * 适用场景：只用于对比演示；现实中单位数量少（几十个以内）时暴力遍历反而简单够用，
 *         单位成千上万时才必须上空间分区（权衡：分区有格子维护成本）。
 * 通俗理解：没有网格的原始地图——问"附近有谁"，只能把地图上所有人挨个看一遍；
 *         人少无所谓，人一多就累死。
 */
public class BruteForceSearcher {

    /** 全量单位：暴力遍历的扫描对象 */
    private final List<Unit> allUnits = new ArrayList<Unit>();
    /** 最近一次查询遍历过的单位数：供演示对比"扫描量" */
    private int lastScannedUnitCount = 0;

    /**
     * 登记单位（与网格同步登记，保证两种查法面对同一批单位，对比公平）
     *
     * @param unit 要登记的游戏单位
     */
    public void addUnit(Unit unit) {
        allUnits.add(unit);
    }

    /**
     * 暴力查询附近：遍历全部单位，按距离过滤
     *
     * @param x      查询点 x 坐标
     * @param y      查询点 y 坐标
     * @param radius 附近半径
     * @return 半径范围内的单位列表
     */
    public List<Unit> queryNearby(int x, int y, double radius) {
        List<Unit> result = new ArrayList<Unit>();
        lastScannedUnitCount = allUnits.size(); // 记录扫描量：暴力法一个都不落, 全图摸一遍
        for (Unit unit : allUnits) {
            if (unit.distanceTo(x, y) <= radius) {
                result.add(unit);
            }
        }
        return result;
    }

    /**
     * 获取最近一次查询遍历过的单位数（演示对比"扫描量"）
     *
     * @return 最近一次查询遍历过的单位数
     */
    public int getLastScannedUnitCount() {
        return lastScannedUnitCount;
    }
}
