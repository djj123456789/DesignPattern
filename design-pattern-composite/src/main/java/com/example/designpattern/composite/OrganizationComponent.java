package com.example.designpattern.composite;

/**
 * 【组合模式】（Composite，结构型）——抽象组件：组织架构节点
 * 意图：将对象组合成树形结构以表示"部分-整体"的层次结构，使客户端对单个对象和组合对象的使用具有一致性。
 * 角色：组件（Component）
 * 类结构：本抽象类（不能被直接 new 的类，用来搭骨架）同时定义叶子（Employee）与容器（Department）的公共行为——
 *         add / remove 提供"叶子不支持"的默认实现，display 提供统一入口；
 *         容器 Department 聚合（整体持有部分的引用）子组件集合并递归（方法自己调用自己，一层层往下算）调用，叶子 Employee 直接打印自身。
 * 设计思路：把"单个对象"与"组合对象"抽象成同一种 Component，客户端面向抽象编程，
 *         对叶子与容器的调用方式完全一致（统一 display），树形结构可任意嵌套扩展。
 * 适用场景：需要表示"部分-整体"层次结构（组织架构、文件目录、菜单、表达式树），
 *         并希望对整体与部分统一操作时。
 * 优点：客户端可以一致地处理叶子与容器，新增组件类型无需修改现有代码；
 * 缺点：设计较复杂，叶子与容器的差异被抹平后，客户端需自行约束调用行为。
 * Spring 对照：Spring MVC 中 HandlerExecutionChain 把多个 HandlerInterceptor 与目标 Handler
 *             组合成一条可递归执行的链，调用方式统一；
 *             BeanDefinition 对 PropertyValue / ConstructorArgumentValue 的聚合也体现组合思想。
 * 通俗理解：文件系统里"文件/文件夹"的共同概念——不管拿到的是文件还是文件夹，
 *         都统一按"可以查看内容"来对待：调用方式完全一样，上层代码无需先判断类型。
 */
public abstract class OrganizationComponent {

    /** 组件名称：员工姓名或部门名称 */
    protected String name;

    /**
     * 构造组件并命名
     * @param name 组件名称：员工姓名或部门名称
     */
    public OrganizationComponent(String name) {
        this.name = name;
    }

    /**
     * 添加子组件：默认实现，叶子节点（员工）不支持，由容器节点（部门）重写。
     * 采用"默认抛异常"而非声明为抽象方法，叶子无需实现用不到的方法。
     * @param component 要添加的子组件
     */
    public void add(OrganizationComponent component) {
        // 默认实现：叶子调用 add 会走到这里抛异常，表示"叶子不支持该操作"
        throw new UnsupportedOperationException("员工节点不支持添加子组件");
    }

    /**
     * 移除子组件：默认实现，叶子节点（员工）不支持，由容器节点（部门）重写
     * @param component 要移除的子组件
     */
    public void remove(OrganizationComponent component) {
        throw new UnsupportedOperationException("员工节点不支持移除子组件");
    }

    /**
     * 展示：对叶子节点和容器节点统一调用，一次调用即可打印整棵子树
     */
    public abstract void display();

    /**
     * 带层级深度的递归展示：depth 为当前节点所在层级，用于缩进对齐
     * 叶子节点直接打印自身；容器节点先打印自身，再对子节点以 depth + 1 递归调用
     * @param depth 当前节点所在层级（根为 0，每加深一层加 1）
     */
    protected abstract void display(int depth);

    /**
     * 根据层级生成缩进字符串：每层 4 个空格
     * @param depth 层级深度
     * @return 由 depth 组 4 个空格组成的缩进字符串
     */
    protected String buildIndent(int depth) {
        StringBuilder indent = new StringBuilder();
        // 循环 depth 次，每层追加 4 个空格：层越深，缩进越多，树形结构一目了然
        for (int i = 0; i < depth; i++) {
            indent.append("    ");
        }
        return indent.toString();
    }
}
