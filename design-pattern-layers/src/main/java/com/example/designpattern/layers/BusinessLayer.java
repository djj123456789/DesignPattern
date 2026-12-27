package com.example.designpattern.layers;

/**
 * 【分层架构模式】（Layers，架构类）——业务层：承载业务规则与流程编排（校验、计算、组合调用），是系统的"大脑"
 * <p>
 * 意图：把系统按职责纵向切成若干层，每层只依赖紧邻的下一层（不允许跨层调用），
 *      让职责清晰、各层可独立替换，是绝大多数企业应用的基础骨架。
 * 角色：业务层（Business Layer）——三层架构的中间层，只管业务规则，不管界面和数据存取细节。
 * 类结构：持有数据访问层 DataAccessLayer 的引用（只依赖下一层）；
 *         被表现层 PresentationLayer 持有并调用；自身不感知表现层（依赖只向下、不向上）。
 * 设计思路：业务规则（如"存款金额必须为正"）集中写在本层，表现层只负责收发请求，
 *         数据层只负责存取——非法请求在本层就被拦截，根本到不了数据层，规则不会散落各处。
 * 适用场景：任何有业务规则、需要编排多个数据操作的系统。
 * Spring 对照：Spring 项目中的 Service 层就是本层角色的工业实现——Controller（表现层）
 *         调用 Service（业务层）做校验与编排，Service 再调 DAO（数据层）存取，
 *         且事务（一组操作要么全成要么全不成）通常也声明在本层。
 * 通俗理解：写字楼里的"业务部门"——客户（表现层）把申请交给业务员，业务员先按规矩审核
 *         （业务规则），合规了才填单交给档案室（数据层）存取；档案室不经手审核，客户也不直接进档案室。
 */
public class BusinessLayer {

    /** 下一层：数据访问层（本层只依赖这一层，不越层、不依赖上层） */
    private final DataAccessLayer dataAccessLayer;

    /**
     * 创建业务层：注入下一层的数据访问层
     * @param dataAccessLayer 数据访问层（业务层操作数据的唯一通道）
     */
    public BusinessLayer(DataAccessLayer dataAccessLayer) {
        this.dataAccessLayer = dataAccessLayer;
    }

    /**
     * 存款业务：校验金额必须为正 → 查询旧余额 → 计算新余额 → 保存
     * 职责说明：这就是"编排"——把多个数据层操作按业务规则串起来，表现层只看到"存款"一个动作
     * @param user   用户名
     * @param amount 存款金额（元）
     * @return 存款是否成功（金额非正时被业务规则拒绝，返回 false）
     */
    public boolean deposit(String user, double amount) {
        System.out.println("    [业务层] 处理存款请求：用户「" + user + "」金额 " + amount + " 元");
        // 业务规则：存款金额必须为正数，否则直接拒绝——规则住在业务层，不会散落到表现层
        if (amount <= 0) {
            System.out.println("    [业务层] 拒绝：存款金额必须大于 0（业务规则拦截，请求不会到达数据层）");
            return false;
        }
        // 编排：先查、再算、后存，三次数据层调用被编排成一个完整的"存款"业务
        double oldBalance = dataAccessLayer.findBalance(user);
        double newBalance = oldBalance + amount;
        dataAccessLayer.saveBalance(user, newBalance);
        System.out.println("    [业务层] 存款成功：新余额 " + newBalance + " 元");
        return true;
    }

    /**
     * 查询余额业务：直接把查询请求转发给数据层（简单业务，业务层仅做转发）
     * @param user 用户名
     * @return 账户余额（元）
     */
    public double queryBalance(String user) {
        System.out.println("    [业务层] 处理查询请求：用户「" + user + "」");
        return dataAccessLayer.findBalance(user);
    }
}
