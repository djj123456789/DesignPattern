package com.example.designpattern.money;

import java.math.BigDecimal;

/**
 * 【货币模式】(Money,架构类)——币种枚举:三种演示币种及其相对人民币的汇率
 * 角色:币种(Currency)——金额的计量单位,与金额配对才构成完整的"钱"
 * 类结构:枚举(取值有限的常量集合)常量 CNY/USD/EUR,各自带币种代码与
 *         "1 单位本币 = 多少人民币"的汇率;被 Money 组合(金额+币种),
 *         被 CurrencyConverter 读取做换算。
 * 设计思路:把币种做成枚举,金额带上币种后,不同币种的钱在类型层面就能区分,
 *         防止"100 人民币 + 50 美元 = 150"这种荒唐的跨币种直加;
 *         汇率挂在币种上(演示用固定汇率),换算器只需查币种即可,汇率源可替换。
 * 适用场景:金融/电商多币种系统;JDK 的 java.util.Currency(ISO 4217 币种代码表)同思想。
 * 通俗理解:币种就是钱的"单位"——同样数字 100,后面跟"元"还是"美元"完全是两回事,
 *         所以钱必须是"数字+单位"绑在一起的完整对象。
 */
public enum Currency {

    /** 人民币:基准币种,汇率为 1 */
    CNY("CNY", new BigDecimal("1.00")),

    /** 美元:1 美元 = 7.20 人民币(演示用固定汇率) */
    USD("USD", new BigDecimal("7.20")),

    /** 欧元:1 欧元 = 7.80 人民币(演示用固定汇率) */
    EUR("EUR", new BigDecimal("7.80"));

    /** 币种代码(ISO 4217 风格) */
    private final String code;

    /** 相对人民币的汇率:1 单位本币 = rateToCny 元人民币(演示用固定值,真实系统从外部汇率源获取) */
    private final BigDecimal rateToCny;

    /**
     * 枚举常量构造
     * @param code 币种代码
     * @param rateToCny 相对人民币的汇率
     */
    Currency(String code, BigDecimal rateToCny) {
        this.code = code;
        this.rateToCny = rateToCny;
    }

    /**
     * 获取币种代码
     * @return 如 "CNY"
     */
    public String getCode() {
        return code;
    }

    /**
     * 获取本币相对人民币的汇率
     * @return 1 单位本币折合多少人民币
     */
    public BigDecimal getRateToCny() {
        return rateToCny;
    }
}
