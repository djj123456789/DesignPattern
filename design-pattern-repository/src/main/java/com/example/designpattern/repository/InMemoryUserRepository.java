package com.example.designpattern.repository;

import java.util.ArrayList;
import java.util.List;

/**
 * 【仓储模式】（Repository，架构/持久层常用模式）——内存版用户仓储实现：封装集合与查询逻辑
 * <p>
 * 职责：用内存列表模拟数据源，实现 UserRepository 接口的全部查询逻辑。
 * <p>
 * 角色：仓储实现类（Concrete Repository）——本模式中"真正干活的仓储对象"。
 * <p>
 * 类结构：内部持有一个 ArrayList&lt;User&gt; 模拟数据库表；
 * 实现 UserRepository 的全部方法，被客户端（RepositoryDemo）经接口类型间接调用，
 * 客户端对本类内部是列表还是别的存储结构一无所知。
 * <p>
 * 设计思路：把"集合 + 查询逻辑"（遍历、比较、过滤）全部封装在本类内部，
 * 客户端从"自己写 for 循环找数据"变成"直接问仓储要数据"；
 * 将来把本类替换成真正的 JDBC/MyBatis/JPA 实现时，客户端代码一行都不用改——
 * 这正是仓储模式"像集合一样使用、像数据库一样封装"的双重价值。
 * <p>
 * 适用场景：数据访问需要与业务逻辑隔离、存储介质可能迁移（内存 → 数据库 → 缓存）的场景；
 * 对应实际框架中的 Spring Data JPA 生成的 Repository 代理实现、MyBatis Mapper 实现类等。
 * <p>
 * 通俗理解：后厨里具体做菜的那个人——顾客按菜单点菜（调用接口），
 * 后厨现在从冰箱拿现成食材（内存 ArrayList）把菜做出来；
 * 哪天后厨改成从菜市场进货（换成真正的数据库），顾客点菜的方式依旧不变，
 * 这就是"前台点餐，后厨怎么做不用管"。
 */
public class InMemoryUserRepository implements UserRepository {

    /** 内存数据源：模拟数据库表，以列表形式承载全部用户记录 */
    private List<User> users = new ArrayList<User>();

    /**
     * 新增用户：直接把实体追加到内存列表末尾（对应数据库的 INSERT）
     * @param user 待新增的用户实体
     */
    @Override
    public void add(User user) {
        users.add(user);
    }

    /**
     * 按主键删除用户：遍历列表找到同编号记录后移除（对应数据库的 DELETE ... WHERE id = ?）
     * @param id 待删除的用户编号
     * @return 删除成功返回 true；不存在该编号返回 false
     */
    @Override
    public boolean remove(int id) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId() == id) {
                users.remove(i);
                return true;
            }
        }
        return false;
    }

    /**
     * 按主键查询用户：线性遍历内存列表匹配编号（对应数据库的 SELECT ... WHERE id = ?）
     * @param id 用户编号
     * @return 匹配的用户实体；不存在返回 null
     */
    @Override
    public User findById(int id) {
        for (User user : users) {
            if (user.getId() == id) {
                return user;
            }
        }
        return null;
    }

    /**
     * 按姓名查询用户：遍历列表收集全部同名用户（对应数据库的 SELECT ... WHERE name = ?）
     * @param name 用户姓名
     * @return 匹配的用户实体列表；没有匹配返回空列表（保证调用方可安全遍历）
     */
    @Override
    public List<User> findByName(String name) {
        List<User> result = new ArrayList<User>();
        for (User user : users) {
            if (name.equals(user.getName())) {
                result.add(user);
            }
        }
        return result;
    }

    /**
     * 按年龄条件查询用户：遍历列表收集年龄大于下限的全部用户（对应数据库的 SELECT ... WHERE age &gt; ?）
     * @param age 年龄下限（不含）
     * @return 年龄大于该值的用户实体列表；没有匹配返回空列表
     */
    @Override
    public List<User> findByAgeGreaterThan(int age) {
        List<User> result = new ArrayList<User>();
        for (User user : users) {
            if (user.getAge() > age) {
                result.add(user);
            }
        }
        return result;
    }

    /**
     * 查询全部用户：返回内存列表当前的全部记录（对应数据库的 SELECT *）
     * @return 全部用户实体列表
     */
    @Override
    public List<User> findAll() {
        return users;
    }
}
