package com.example.designpattern.recordset;

import java.util.ArrayList;
import java.util.List;

/**
 * 【记录集模式】（Record Set，PoEAA 架构模式）模式演示：
 * 构建一张模拟"查询结果"的表格记录集，用 next() 游标逐行按列取数，
 * 再用双向游标变体演示 previous() 回退与倒序遍历。
 * <p>
 * 职责：作为程序入口，演示记录集"游标 + 按列名取值 + 屏蔽底层存储"的核心机制。
 * <p>
 * 角色：客户端（Client）——扮演"使用查询结果的业务程序"。
 * <p>
 * 类结构：本类构建 RecordSet/BidirectionalRecordSet 并遍历取值；
 * 模拟场景是"SELECT 编号, 姓名, 年龄 FROM 用户表"的查询结果。
 * <p>
 * 设计思路：演示按"构建 → 逐行遍历 → 边界判断 → 复位重用 → 变体对比"的顺序展开，
 * 覆盖记录集全部常用操作，并与 JDBC ResultSet 的用法一一对应。
 * <p>
 * 适用场景：理解 JDBC ResultSet、ORM 框架结果集抽象的入门演示。
 * <p>
 * 通俗理解：就像翻看 Excel 表格——光标一行一行往下走，到哪行就取哪行的格子；
 * 双向变体还能往回翻，甚至从最后一行倒着翻回第一行。
 * <p>
 * 运行方式：java com.example.designpattern.recordset.RecordSetDemo
 */
public class RecordSetDemo {

    /**
     * 程序入口：演示构建记录集、游标遍历、边界判断、复位重用、双向游标变体五个环节
     * @param args 命令行参数（本演示未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 记录集（Record Set）演示 ==========");

        // 1. 构建记录集：模拟一次数据库查询的结果（3 行 3 列）
        //    演示特征：查询结果被抽象成"列名列表 + 行列表 + 游标"的表格，
        //    底层是数据库、文件还是内存，对取数方完全透明（屏蔽底层存储）
        System.out.println("[1. 构建记录集（模拟查询结果：3 行 3 列）]");
        List<String> columnNames = new ArrayList<String>();
        columnNames.add("编号");
        columnNames.add("姓名");
        columnNames.add("年龄");

        List<Row> rows = new ArrayList<Row>();
        Row row1 = new Row();
        row1.put("编号", 1);
        row1.put("姓名", "张三");
        row1.put("年龄", 25);
        rows.add(row1);
        Row row2 = new Row();
        row2.put("编号", 2);
        row2.put("姓名", "李四");
        row2.put("年龄", 30);
        rows.add(row2);
        Row row3 = new Row();
        row3.put("编号", 3);
        row3.put("姓名", "王五");
        row3.put("年龄", 28);
        rows.add(row3);

        RecordSet recordSet = new RecordSet(columnNames, rows);
        System.out.println("  列名：" + recordSet.getColumnNames() + "，共 " + recordSet.getRowCount() + " 行");

        // 2. 游标逐行遍历取值：next() 移动游标 + getString/getInt 按列名取当前行值
        //    演示特征：按"列名"而非"列序号"取数，列顺序调整不影响调用方；next() 返回 false 即遍历结束
        System.out.println("\n[2. 游标逐行遍历（next + 按列名取值）]");
        int rowNo = 0;
        while (recordSet.next()) {
            rowNo++;
            System.out.println("  第 " + rowNo + " 行：编号=" + recordSet.getInt("编号")
                    + "，姓名=" + recordSet.getString("姓名")
                    + "，年龄=" + recordSet.getInt("年龄"));
        }
        System.out.println("  next() 返回 false，游标已越过最后一行，遍历结束");

        // 3. isFirst/isLast：遍历过程中标记行位置
        //    演示特征：游标位置状态可查询——isFirst/isLast 让调用方知道"当前是不是边界行"
        //    （真实场景如 UI 据此禁用"上一页/下一页"按钮）
        System.out.println("\n[3. isFirst/isLast 判断行位置（重新从头遍历）]");
        recordSet.reset();
        while (recordSet.next()) {
            String position = (recordSet.isFirst() ? "首行" : "") + (recordSet.isLast() ? "末行" : "");
            System.out.println("  姓名=" + recordSet.getString("姓名")
                    + (position.isEmpty() ? "（中间行）" : "（" + position + "）"));
        }

        // 4. reset() 游标复位：同一份结果集多次消费
        //    演示特征：游标可复位回起点，不用重新"查库"就能再遍历一遍——结果集是数据快照（某一时刻的数据副本）
        System.out.println("\n[4. reset() 复位后再次遍历（同一份结果集反复消费）]");
        recordSet.reset();
        StringBuilder names = new StringBuilder();
        while (recordSet.next()) {
            names.append(recordSet.getString("姓名")).append(" ");
        }
        System.out.println("  第二次遍历取到：" + names.toString().trim());

        // 5. 变体对比：双向游标——previous() 回退
        //    演示特征：BidirectionalRecordSet 在父类基础上新增 previous()/last()，游标可以"往回走"；
        //    单向游标（父类）能力弱但实现简单，双向游标能力全（对照 JDBC ResultSet 的可滚动类型）
        System.out.println("\n[5. 变体对比：双向游标（前进到中间再回退）]");
        BidirectionalRecordSet bidir = new BidirectionalRecordSet(columnNames, rows);
        bidir.next(); // 前进到第 1 行
        bidir.next(); // 前进到第 2 行
        System.out.println("  前进两行后当前行：" + bidir.getString("姓名"));
        bidir.previous(); // 回退到第 1 行
        System.out.println("  previous() 回退一行后：" + bidir.getString("姓名"));

        // 6. 双向游标倒序遍历：last() 跳到末行，再一路 previous() 倒着读
        //    演示特征：双向游标的完整能力——支持从末尾向前遍历，这是单向游标做不到的
        System.out.println("\n[6. 双向游标倒序遍历（last + previous）]");
        List<String> reversed = new ArrayList<String>();
        if (bidir.last()) {
            do {
                reversed.add(bidir.getString("姓名"));
            } while (bidir.previous());
        }
        System.out.println("  倒序取到：" + reversed);

        // 7. 总结
        //    演示特征：记录集把查询结果抽象成"游标表格"，屏蔽底层存储——JDBC ResultSet 就是它的现实化身，
        //    换数据库、换数据源，业务代码只要会 next/get 就能取数
        System.out.println("\n[7. 总结]");
        System.out.println("  记录集 = 列名 + 行数据 + 游标；调用方只与游标和列名打交道，不关心数据来自哪里；");
        System.out.println("  对照现实框架：JDBC ResultSet（next/getString/getInt 即来源于它），ORM 框架在它之上再做对象映射。");

        System.out.println("==================================================");
    }
}
