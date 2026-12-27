package com.example.designpattern.layers;

import java.util.HashMap;
import java.util.Map;

/**
 * 【分层架构模式】（Layers，架构类）——数据访问层：只负责数据的存取（读写"数据库"），不掺和业务规则与界面输出
 * <p>
 * 意图：把系统按职责纵向切成若干层，每层只依赖紧邻的下一层（不允许跨层调用），
 *      让职责清晰、各层可独立替换，是绝大多数企业应用的基础骨架。
 * 角色：数据访问层（Data Access Layer）——三层架构的最底层，唯一接触数据存储的层。
 * 类结构：被业务层 BusinessLayer 持有并调用 findBalance()/saveBalance()；
 *         本层不认识表现层与业务层（依赖只向下、不向上），用 Map 模拟"数据库"。
 * 设计思路：把"数据库细节"（这里用内存 Map 模拟）封死在本层，对外只暴露业务无关的
 *         存取原语（查余额、存余额）；将来换成真数据库，只需替换本层实现，上层零改动。
 * 适用场景：任何需要统一数据存取入口的系统。
 * Spring 对照：Spring 项目中的 DAO/Repository 层（如 MyBatis 的 Mapper、JPA 的 Repository）
 *         就是本层角色的工业实现——Controller 与 Service 都禁止直接写 SQL，必须经它存取。
 * 通俗理解：写字楼里的"档案室"——只有档案管理员能进库房拿档案（存取数据），
 *         楼上办业务的（业务层）只把要存要取的档案交给管理员，自己从不进库房乱翻。
 */
public class DataAccessLayer {

    /** 模拟数据库：用户名 → 账户余额（元），数据只存在本层 */
    private final Map<String, Double> database = new HashMap<String, Double>();

    /**
     * 创建数据访问层：预置两条模拟数据（相当于建库并插入初始记录）
     */
    public DataAccessLayer() {
        database.put("张三", 1000.0);
        database.put("李四", 500.0);
    }

    /**
     * 查询余额：从模拟数据库中按用户名读取余额
     * @param user 用户名
     * @return 账户余额（元）；用户不存在时返回 0.0
     */
    public double findBalance(String user) {
        Double balance = database.get(user);
        double result = (balance == null) ? 0.0 : balance.doubleValue();
        System.out.println("      [数据层] 查库：用户「" + user + "」余额 " + result + " 元");
        return result;
    }

    /**
     * 保存余额：把新的余额写回模拟数据库
     * @param user     用户名
     * @param balance  新的账户余额（元）
     */
    public void saveBalance(String user, double balance) {
        database.put(user, Double.valueOf(balance));
        System.out.println("      [数据层] 写库：用户「" + user + "」余额更新为 " + balance + " 元");
    }
}
