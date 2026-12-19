package com.ssmbank.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 金额工具：统一保留 2 位小数、四舍五入，避免浮点误差
 */
public final class AmountUtil {

    private AmountUtil() {
    }

    /**
     * 金额标准化：null 视为 0，保留 2 位小数
     */
    public static BigDecimal scale(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : amount.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 金额转字符串（两位小数）
     */
    public static String format(BigDecimal amount) {
        return scale(amount).toPlainString();
    }
}
