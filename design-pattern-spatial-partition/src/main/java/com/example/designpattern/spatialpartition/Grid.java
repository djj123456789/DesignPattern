package com.example.designpattern.spatialpartition;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 【空间分区模式】(Spatial Partition，游戏编程模式)——空间网格：把空间切成格子, 附近查询只扫局部
 * 职责：addUnit() 把单位放进对应格子；queryNearby(x, y) 只检查目标格及其周围 8 格（至多 9 格），
 *      返回候选单位；queryNearby(x, y, radius) 再按真实距离过滤出半径内的单位；
 *      记录每次查询实际检查的格子数，供演示打印"只检查了 N 个格子"。
 * 角色：空间网格（Grid）——模式的核心：空间索引（像书的目录, 让你不用翻遍全书就能定位内容）。
 * 类结构：内部用 Map&lt;Integer, Map&lt;Integer, List&lt;Unit&gt;&gt;&gt;（x 坐标 → y 坐标 → 该格单位列表）
 *         存单位；被 SpatialPartitionDemo 投放单位与查询附近。
 * 设计思路：把"全图遍历"换成"按格子直取"——查询点在哪格，就只翻那格和周围 8 格，
 *         单位再多也不怕（查询成本与格子密度有关、与全图单位总数无关），
 *         这就是空间分区把附近查询从 O(n)（n=全图单位数, 暴力遍历要检查 n 次）降到
 *         O(局部) 的关键；格子里找到的只是"候选集"，真正精确的"附近"再按距离过滤
 *         （粗筛 + 精筛两步走，先大幅缩小范围、再精确计算）。
 * 适用场景：游戏引擎碰撞检测、Minecraft 区块加载、地图附近玩家查询。对照：Minecraft 把
 *         世界切成 16×16 区块（chunk：地图上的一块方形区域）只加载玩家附近的区块；
 *         Unity/UE 引擎的空间哈希（把空间坐标算成格子编号）做碰撞检测。
 * 通俗理解：地图网格——问"我附近有哪些人"时，不翻遍全世界，只查我站的那格和周围 8 格；
 *         就像查字典先翻目录定位到那一页，而不是从第一页开始逐页找。
 */
public class Grid {

    /** 网格边长：5×5（x、y 取值 0..4），越界格子自动跳过 */
    private static final int GRID_SIZE = 5;
    /** x 坐标 → (y 坐标 → 该格内的单位列表)：空间索引的数据结构 */
    private final Map<Integer, Map<Integer, List<Unit>>> cells = new HashMap<Integer, Map<Integer, List<Unit>>>();
    /** 最近一次查询检查过的格子数：供演示打印"只检查了 N 个格子" */
    private int lastCheckedCellCount = 0;

    /**
     * 投放单位：按坐标把单位放进对应格子
     *
     * @param unit 要投放的游戏单位
     */
    public void addUnit(Unit unit) {
        Map<Integer, List<Unit>> column = cells.get(unit.getX());
        if (column == null) {
            column = new HashMap<Integer, List<Unit>>();
            cells.put(unit.getX(), column);
        }
        List<Unit> cell = column.get(unit.getY());
        if (cell == null) {
            cell = new ArrayList<Unit>();
            column.put(unit.getY(), cell);
        }
        cell.add(unit);
        System.out.println("    [网格] " + unit + " 落入格子 (" + unit.getX() + "," + unit.getY() + ")");
    }

    /**
     * 查询附近（粗筛版）：返回目标格及周围 8 格内的全部单位
     *
     * @param x 查询点 x 坐标
     * @param y 查询点 y 坐标
     * @return 目标格及周围 8 格内的候选单位列表
     */
    public List<Unit> queryNearby(int x, int y) {
        // 不限制距离：半径给到最大，等价于"只粗筛、不精筛"
        return queryNearby(x, y, Double.MAX_VALUE);
    }

    /**
     * 查询附近（精筛版）：先扫目标格及周围 8 格（粗筛），再按真实距离过滤（精筛）
     * 职责：空间分区的核心查询——只检查局部格子，绝不遍历全图。
     *
     * @param x      查询点 x 坐标
     * @param y      查询点 y 坐标
     * @param radius 附近半径（距离 ≤ radius 才算"附近"）
     * @return 半径范围内的单位列表
     */
    public List<Unit> queryNearby(int x, int y, double radius) {
        List<Unit> result = new ArrayList<Unit>();
        int checked = 0;
        // 只扫目标格及周围 8 格（3×3 邻域），越界格子自动截断——查询成本与全图单位总数无关
        for (int dx = x - 1; dx <= x + 1; dx++) {
            for (int dy = y - 1; dy <= y + 1; dy++) {
                if (dx < 0 || dy < 0 || dx >= GRID_SIZE || dy >= GRID_SIZE) {
                    continue;
                }
                checked++;
                Map<Integer, List<Unit>> column = cells.get(dx);
                if (column == null) {
                    continue;
                }
                List<Unit> cell = column.get(dy);
                if (cell == null) {
                    continue;
                }
                for (Unit unit : cell) {
                    // 精筛：候选格内的单位再按真实距离过滤（粗筛 + 精筛两步走）
                    if (unit.distanceTo(x, y) <= radius) {
                        result.add(unit);
                    }
                }
            }
        }
        lastCheckedCellCount = checked;
        return result;
    }

    /**
     * 获取最近一次查询检查过的格子数（演示打印"只检查了 N 个格子"）
     *
     * @return 最近一次查询检查过的格子数
     */
    public int getLastCheckedCellCount() {
        return lastCheckedCellCount;
    }

    /**
     * 获取网格边长
     *
     * @return 网格边长
     */
    public static int getGridSize() {
        return GRID_SIZE;
    }
}
