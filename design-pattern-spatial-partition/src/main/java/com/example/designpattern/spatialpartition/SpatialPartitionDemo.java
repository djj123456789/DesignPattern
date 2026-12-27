package com.example.designpattern.spatialpartition;

import java.util.List;

/**
 * 【空间分区模式】(Spatial Partition，游戏编程模式)——演示客户端：地图网格附近查询 vs 暴力遍历
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 Grid（空间分区网格）、Unit（单位）、BruteForceSearcher（暴力遍历器）等模式角色组装起来跑一遍
 * 类结构：SpatialPartitionDemo 扮演编排者：把 10 个单位投放进 5×5 网格（同时登记到暴力
 *         遍历器做对照组），依次演示网格粗查（9 格）、网格精查（距离过滤）、暴力遍历对比、
 *         边角查询对比，并打印"只检查了 N 个格子"的量化证据。
 * 设计思路：演示按"分区查询 → 距离精筛 → 暴力对比 → 边角场景"组织，每一步都用
 *         "检查了多少格子/多少单位"的计数说话，让 O(n) 降到 O(局部) 的收益可量化。
 * 适用场景：教学演示，直观感受空间分区在游戏附近查询中的价值。
 * 运行方式：java com.example.designpattern.spatialpartition.SpatialPartitionDemo
 * 通俗理解：先看网格版"查附近"（只翻自己和邻居共 9 格），再看暴力版"查附近"
 *         （全图 10 个人挨个看），一对比就知道目录索引的威力。
 */
public class SpatialPartitionDemo {

    /**
     * 程序入口：10 个单位散布 5×5 网格 → 网格查附近(只扫 9 格) vs 暴力全遍历对比
     *
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 空间分区模式（Spatial Partition）演示 ==========");
        System.out.println("场景：地图网格——查询\"我附近有哪些人\"只查所在格子及邻居格, 不遍历全世界\n");

        // 1. 建 5×5 网格并投放 10 个单位（同时登记到暴力遍历器做对照组）
        //    演示特征：单位按坐标落入对应格子——"空间 → 格子"的索引关系建立起来
        Grid grid = new Grid();
        BruteForceSearcher brute = new BruteForceSearcher();
        int[][] positions = {{1, 1}, {2, 2}, {2, 3}, {3, 2}, {3, 3}, {4, 4}, {0, 4}, {4, 0}, {0, 0}, {1, 4}};
        String[] names = {"小明", "小红", "小刚", "小丽", "小强", "阿伟", "阿珍", "阿龙", "阿花", "阿牛"};
        System.out.println("【第一幕】5×5 网格投放 10 个单位（格子坐标 0..4）...");
        for (int i = 0; i < positions.length; i++) {
            Unit unit = new Unit(positions[i][0], positions[i][1], names[i]);
            grid.addUnit(unit);
            brute.addUnit(unit);
        }
        System.out.println();

        // 2. 网格粗查：站在 (2,2) 查附近——只翻目标格及周围 8 格, 共 9 格
        //    演示特征：附近查询从 O(n) 全图遍历降到 O(局部) 只扫 9 格, 与全图单位总数无关
        System.out.println("【第二幕】站在 (2,2) 用网格查附近（目标格 + 周围 8 格 = 9 格粗筛）...");
        List<Unit> nearby = grid.queryNearby(2, 2);
        System.out.println("    [结果] 只检查了 " + grid.getLastCheckedCellCount() + " 个格子, 候选 "
                + nearby.size() + " 个单位: " + nearby);

        // 3. 网格精查：加距离过滤（半径 1.0）——先粗筛出候选格, 再按真实距离精筛
        //    演示特征：粗筛(格子)+精筛(距离)两步走, 精确结果依然只翻了 9 格
        System.out.println("\n【第三幕】网格精查：半径 1.0 内的单位（粗筛 + 距离精筛）...");
        List<Unit> precise = grid.queryNearby(2, 2, 1.0);
        System.out.println("    [结果] 只检查了 " + grid.getLastCheckedCellCount() + " 个格子, 半径 1.0 内 "
                + precise.size() + " 个单位: " + precise);

        // 4. 暴力对比：同样查 (2,2) 半径 1.0, 暴力遍历全部 10 个单位
        //    演示特征：暴力法扫过全图每个单位, 扫描量随总人数线性增长——单位越多差距越大
        System.out.println("\n【第四幕】变体对比：暴力全遍历查同样的问题...");
        List<Unit> bruteResult = brute.queryNearby(2, 2, 1.0);
        System.out.println("    [结果] 遍历了全部 " + brute.getLastScannedUnitCount() + " 个单位, 半径 1.0 内 "
                + bruteResult.size() + " 个单位: " + bruteResult);
        System.out.println("    [对比] 网格只翻 9 格(碰 5 个单位) vs 暴力摸遍 10 个单位, 两种查法结果一致——"
                + "单位一多, 扫描量差距指数级拉开");

        // 5. 边角查询：站在角落 (0,0) 查附近——网格只扫 4 个有效格子（越界自动截断）
        //    演示特征：角落场景网格照样只扫局部, 暴力却依然要遍历全部单位
        System.out.println("\n【第五幕】站在角落 (0,0) 查附近（越界格子自动截断）...");
        List<Unit> corner = grid.queryNearby(0, 0);
        System.out.println("    [结果] 只检查了 " + grid.getLastCheckedCellCount() + " 个格子, 候选 "
                + corner.size() + " 个单位: " + corner);
        List<Unit> cornerBrute = brute.queryNearby(0, 0, 1.5);
        System.out.println("    [暴力对照组] 依旧遍历全部 " + brute.getLastScannedUnitCount()
                + " 个单位, 结果 " + cornerBrute);

        System.out.println("\n==================================================");
        System.out.println("总结：把空间切成格子, 附近查询从 O(n) 降到 O(局部)——游戏引擎碰撞检测、Minecraft 区块加载同款思路");
    }
}
