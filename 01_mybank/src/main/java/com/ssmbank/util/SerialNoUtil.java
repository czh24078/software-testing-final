package com.ssmbank.util;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 银行流水号工具：
 * 1. 银行卡号 / 账号：6222 开头 + 12 位随机数字，共 16 位；
 * 2. 交易流水号：TN + yyyyMMddHHmmssSSS + 3 位随机数；
 * 3. 贷款编号  ：LN + yyyyMMddHHmmssSSS + 3 位随机数。
 */
public final class SerialNoUtil {

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
    private static final SecureRandom RANDOM = new SecureRandom();

    private SerialNoUtil() {
    }

    /**
     * 生成 16 位银行账号
     */
    public static String nextAccountNo() {
        StringBuilder sb = new StringBuilder("6222");
        for (int i = 0; i < 12; i++) {
            sb.append(RANDOM.nextInt(10));
        }
        return sb.toString();
    }

    /**
     * 生成交易流水号
     */
    public static String nextTxnNo() {
        return "TN" + LocalDateTime.now().format(TS) + String.format("%03d", RANDOM.nextInt(1000));
    }

    /**
     * 生成贷款编号
     */
    public static String nextLoanNo() {
        return "LN" + LocalDateTime.now().format(TS) + String.format("%03d", RANDOM.nextInt(1000));
    }
}
