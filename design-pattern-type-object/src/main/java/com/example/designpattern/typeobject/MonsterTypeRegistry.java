package com.example.designpattern.typeobject;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 【类型对象模式】(Type Object,架构类)——怪物图鉴表:集中登记所有怪物类型,按名字查类型
 * 角色:类型注册表(Registry)——类型对象的仓库
 * 类结构:持 Map<String,MonsterType>(LinkedHashMap 保证遍历顺序 = 登记顺序);
 *         构造时预置史莱姆/骷髅王/巨龙三类;提供 register/findByName/listAll。
 * 设计思路:类型集中登记后,新增类型只需 register 一条数据;创建怪物一律"先查图鉴、
 *         再按图鉴造实例";改一条图鉴数据,该类型的所有实例立即生效
 *         (它们共享同一个类型对象——类型数据只有一份,类似享元模式)。
 * 适用场景:游戏怪物/道具配置表、数据库配置中心;Spring 的 BeanDefinitionRegistry 也是
 *         把"类怎么创建"的元数据集中登记(Bean 定义就是一种类型对象)。
 * 通俗理解:怪物图鉴就是"一本可增删条目的册子"——要加新怪,往册子里贴一页(register);
 *         全世界的怪物工厂(创建代码)都按册子上的条目造怪。
 */
public class MonsterTypeRegistry {

    /** 图鉴表:LinkedHashMap 保证遍历顺序稳定(按登记先后) */
    private final Map<String, MonsterType> types = new LinkedHashMap<String, MonsterType>();

    /**
     * 创建图鉴并预置三类基础怪物(史莱姆/骷髅王/巨龙)
     */
    public MonsterTypeRegistry() {
        register(new MonsterType("史莱姆", 50, 10, 3));
        register(new MonsterType("骷髅王", 150, 35, 5));
        register(new MonsterType("巨龙", 500, 80, 12));
    }

    /**
     * 登记一种新怪物类型(新增类型只需调本方法,不用写新类)
     * @param type 图鉴条目
     */
    public void register(MonsterType type) {
        types.put(type.getName(), type);
    }

    /**
     * 按类型名查图鉴条目
     * @param name 类型名
     * @return 对应条目;未登记返回 null
     */
    public MonsterType findByName(String name) {
        return types.get(name);
    }

    /**
     * 列出图鉴所有条目(展示用)
     * @return 全部图鉴条目(按登记顺序)
     */
    public Collection<MonsterType> listAll() {
        return types.values();
    }
}
