package com.ssmbank.common;

/**
 * 全局常量：会话 Key、账户状态、交易类型、贷款状态、业务限额与文案转换
 */
public final class Constants {

    private Constants() {
    }

    /** Session 中保存柜员/管理员对象的 Key */
    public static final String SESSION_ADMIN = "loginAdmin";
    /** Session 中保存网银客户对象的 Key */
    public static final String SESSION_CUSTOMER = "loginCustomer";

    // ---------------- 客户状态 ----------------
    /** 客户状态：正常 */
    public static final int CUSTOMER_NORMAL = 1;
    /** 客户状态：冻结 */
    public static final int CUSTOMER_FROZEN = 0;

    // ---------------- 账户状态 ----------------
    /** 账户状态：正常 */
    public static final int ACCOUNT_NORMAL = 1;
    /** 账户状态：冻结 */
    public static final int ACCOUNT_FROZEN = 0;
    /** 账户状态：销户 */
    public static final int ACCOUNT_CLOSED = 2;

    // ---------------- 账户类型 ----------------
    /** 账户类型：活期一本通 */
    public static final String TYPE_CHECKING = "CHECKING";
    /** 账户类型：储蓄账户 */
    public static final String TYPE_SAVINGS = "SAVINGS";
    /** 账户类型：定期存款 */
    public static final String TYPE_FIXED = "FIXED";

    // ---------------- 交易类型 ----------------
    /** 开户存入 */
    public static final String TXN_OPEN_DEPOSIT = "OPEN_DEPOSIT";
    /** 存款 */
    public static final String TXN_DEPOSIT = "DEPOSIT";
    /** 取款 */
    public static final String TXN_WITHDRAW = "WITHDRAW";
    /** 转账转出 */
    public static final String TXN_TRANSFER_OUT = "TRANSFER_OUT";
    /** 转账转入 */
    public static final String TXN_TRANSFER_IN = "TRANSFER_IN";
    /** 贷款放款 */
    public static final String TXN_LOAN_DISBURSE = "LOAN_DISBURSE";
    /** 贷款还款 */
    public static final String TXN_LOAN_REPAY = "LOAN_REPAY";

    // ---------------- 贷款状态 ----------------
    /** 贷款状态：待审批 */
    public static final int LOAN_PENDING = 0;
    /** 贷款状态：已放款 */
    public static final int LOAN_APPROVED = 1;
    /** 贷款状态：已拒绝 */
    public static final int LOAN_REJECTED = 2;
    /** 贷款状态：已结清 */
    public static final int LOAN_SETTLED = 3;

    // ---------------- 业务限额 ----------------
    /** 单笔存款上限（元） */
    public static final String DEPOSIT_LIMIT = "100000.00";
    /** 单笔取款上限（元） */
    public static final String WITHDRAW_LIMIT = "20000.00";
    /** 单笔转账上限（元） */
    public static final String TRANSFER_LIMIT = "50000.00";
    /** 贷款金额下限（元） */
    public static final String LOAN_MIN = "1000.00";
    /** 贷款金额上限（元） */
    public static final String LOAN_MAX = "500000.00";

    /**
     * 账户类型文字
     */
    public static String accountTypeText(String type) {
        if (type == null) {
            return "未知";
        }
        return switch (type) {
            case TYPE_CHECKING -> "活期一本通";
            case TYPE_SAVINGS -> "储蓄账户";
            case TYPE_FIXED -> "定期存款";
            default -> type;
        };
    }

    /**
     * 账户状态文字
     */
    public static String accountStatusText(Integer status) {
        if (status == null) {
            return "未知";
        }
        return switch (status) {
            case ACCOUNT_NORMAL -> "正常";
            case ACCOUNT_FROZEN -> "已冻结";
            case ACCOUNT_CLOSED -> "已销户";
            default -> "未知";
        };
    }

    /**
     * 交易类型文字
     */
    public static String txnTypeText(String type) {
        if (type == null) {
            return "未知";
        }
        return switch (type) {
            case TXN_OPEN_DEPOSIT -> "开户存入";
            case TXN_DEPOSIT -> "现金存款";
            case TXN_WITHDRAW -> "现金取款";
            case TXN_TRANSFER_OUT -> "转账转出";
            case TXN_TRANSFER_IN -> "转账转入";
            case TXN_LOAN_DISBURSE -> "贷款放款";
            case TXN_LOAN_REPAY -> "贷款还款";
            default -> type;
        };
    }

    /**
     * 贷款状态文字
     */
    public static String loanStatusText(Integer status) {
        if (status == null) {
            return "未知";
        }
        return switch (status) {
            case LOAN_PENDING -> "待审批";
            case LOAN_APPROVED -> "还款中";
            case LOAN_REJECTED -> "已拒绝";
            case LOAN_SETTLED -> "已结清";
            default -> "未知";
        };
    }

    /**
     * 按期限匹配年化利率（百分比），与前端页面提示保持一致
     */
    public static java.math.BigDecimal loanRate(int termMonths) {
        return switch (termMonths) {
            case 3 -> new java.math.BigDecimal("3.45");
            case 6 -> new java.math.BigDecimal("3.65");
            case 12 -> new java.math.BigDecimal("3.85");
            case 24 -> new java.math.BigDecimal("4.15");
            case 36 -> new java.math.BigDecimal("4.35");
            default -> new java.math.BigDecimal("3.85");
        };
    }
}
