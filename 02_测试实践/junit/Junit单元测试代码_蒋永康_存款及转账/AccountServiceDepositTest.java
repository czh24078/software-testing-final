package com.ssmbank.service;

import com.ssmbank.common.BusinessException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 存款模块 JUnit 单元测试。
 * <p>
 * 被测对象：AccountServiceImpl#deposit。
 * 基准数据来自 bank.sql：账户 1（张伟，余额 25800.00）、账户 2（张伟，余额 120000.00）、
 * 账户 3（李娜，余额 28600.50）、账户 4（王芳，余额 3200.00，已冻结）。
 */
class AccountServiceDepositTest extends AccountServiceTestSupport {

    @Test
    @DisplayName("TC-DEP-001 正常存款：活期账户存入1000元，余额与流水正确")
    void deposit_normal_success() {
        int beforeTxn = txnCount(1L);

        accountService.deposit(1L, new BigDecimal("1000.00"), "WEB", "zhangwei", 1L);

        assertAmount("26800.00", balanceOf(1L));
        assertEquals(beforeTxn + 1, txnCount(1L));
        Map<String, Object> txn = latestTxn(1L);
        assertEquals("DEPOSIT", txn.get("txn_type"));
        assertAmount("1000.00", (BigDecimal) txn.get("amount"));
        assertAmount("26800.00", (BigDecimal) txn.get("balance_after"));
        assertNull(txn.get("opposite_account_no"));
        assertEquals("WEB", txn.get("channel"));
        assertEquals("zhangwei", txn.get("operator"));
        assertEquals("现金存款", txn.get("remark"));
    }

    @Test
    @DisplayName("TC-DEP-002 边界值：存入最小金额0.01元成功")
    void deposit_minAmount_success() {
        accountService.deposit(1L, new BigDecimal("0.01"), "WEB", "zhangwei", 1L);

        assertAmount("25800.01", balanceOf(1L));
        assertAmount("0.01", (BigDecimal) latestTxn(1L).get("amount"));
    }

    @Test
    @DisplayName("TC-DEP-003 边界值：存入上限100000.00元成功")
    void deposit_maxLimit_success() {
        accountService.deposit(1L, new BigDecimal("100000.00"), "WEB", "zhangwei", 1L);

        assertAmount("125800.00", balanceOf(1L));
        assertAmount("100000.00", (BigDecimal) latestTxn(1L).get("amount"));
        assertAmount("125800.00", (BigDecimal) latestTxn(1L).get("balance_after"));
    }

    @Test
    @DisplayName("TC-DEP-004 边界值：超过上限100000.01元被拒绝且余额不变")
    void deposit_aboveLimit_rejected() {
        int beforeTxn = txnCount(1L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> accountService.deposit(1L, new BigDecimal("100000.01"), "WEB", "zhangwei", 1L));

        assertEquals("存款金额不得超过 100000.00 元", ex.getMessage());
        assertAmount("25800.00", balanceOf(1L));
        assertEquals(beforeTxn, txnCount(1L));
    }

    @Test
    @DisplayName("TC-DEP-005 边界值：存款金额为0被拒绝")
    void deposit_zeroAmount_rejected() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> accountService.deposit(1L, new BigDecimal("0.00"), "WEB", "zhangwei", 1L));

        assertEquals("存款金额必须大于 0", ex.getMessage());
        assertAmount("25800.00", balanceOf(1L));
    }

    @Test
    @DisplayName("TC-DEP-006 无效等价类：存款金额为负数被拒绝")
    void deposit_negativeAmount_rejected() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> accountService.deposit(1L, new BigDecimal("-100.00"), "WEB", "zhangwei", 1L));

        assertEquals("存款金额必须大于 0", ex.getMessage());
        assertAmount("25800.00", balanceOf(1L));
    }

    @Test
    @DisplayName("TC-DEP-007 无效等价类：存款金额为空提示请输入金额")
    void deposit_nullAmount_rejected() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> accountService.deposit(1L, null, "WEB", "zhangwei", 1L));

        assertEquals("请输入存款金额", ex.getMessage());
        assertAmount("25800.00", balanceOf(1L));
    }

    @Test
    @DisplayName("TC-DEP-008 状态校验：冻结账户存款被拒绝")
    void deposit_frozenAccount_rejected() {
        int beforeTxn = txnCount(4L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> accountService.deposit(4L, new BigDecimal("100.00"), "WEB", "wangfang", 3L));

        assertEquals("账户【6222020000000004】已冻结，无法交易", ex.getMessage());
        assertAmount("3200.00", balanceOf(4L));
        assertEquals(beforeTxn, txnCount(4L));
    }

    @Test
    @DisplayName("TC-DEP-009 状态校验：销户账户存款被拒绝")
    void deposit_closedAccount_rejected() {
        setAccountStatus(2L, 2);
        int beforeTxn = txnCount(2L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> accountService.deposit(2L, new BigDecimal("100.00"), "WEB", "zhangwei", 1L));

        assertEquals("账户【6222020000000002】已销户，无法交易", ex.getMessage());
        assertAmount("120000.00", balanceOf(2L));
        assertEquals(beforeTxn, txnCount(2L));
    }

    @Test
    @DisplayName("TC-DEP-010 无效等价类：账户不存在时存款被拒绝")
    void deposit_nonexistentAccount_rejected() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> accountService.deposit(999999L, new BigDecimal("100.00"), "WEB", "zhangwei", 1L));

        assertEquals("账户不存在", ex.getMessage());
    }

    @Test
    @DisplayName("TC-DEP-011 权限校验：操作他人账户存款被拒绝")
    void deposit_notOwnedAccount_rejected() {
        int beforeTxn = txnCount(3L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> accountService.deposit(3L, new BigDecimal("100.00"), "WEB", "zhangwei", 1L));

        assertEquals("无权操作该账户", ex.getMessage());
        assertAmount("28600.50", balanceOf(3L));
        assertEquals(beforeTxn, txnCount(3L));
    }

    @Test
    @DisplayName("TC-DEP-012 状态校验：冻结客户存款被拒绝")
    void deposit_frozenCustomer_rejected() {
        setCustomerStatus(1L, 0);
        int beforeTxn = txnCount(1L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> accountService.deposit(1L, new BigDecimal("100.00"), "WEB", "zhangwei", 1L));

        assertEquals("账号已被冻结，无法办理业务", ex.getMessage());
        assertAmount("25800.00", balanceOf(1L));
        assertEquals(beforeTxn, txnCount(1L));
    }

    @Test
    @DisplayName("TC-DEP-013 柜台代办：customerId为空时跳过客户状态校验并记录柜台渠道")
    void deposit_counterChannel_withoutCustomerCheck_success() {
        // 先冻结客户 1，验证柜台代办（customerId=null）确实跳过客户状态校验
        setCustomerStatus(1L, 0);

        accountService.deposit(1L, new BigDecimal("500.00"), "COUNTER", "teller", null);

        assertAmount("26300.00", balanceOf(1L));
        Map<String, Object> txn = latestTxn(1L);
        assertEquals("COUNTER", txn.get("channel"));
        assertEquals("teller", txn.get("operator"));
        assertEquals("现金存款", txn.get("remark"));
    }

    @Test
    @DisplayName("TC-DEP-015 无效等价类：账户ID为空时存款被拒绝")
    void deposit_nullAccountId_rejected() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> accountService.deposit(null, new BigDecimal("100.00"), "WEB", "zhangwei", 1L));

        assertEquals("账户 ID 不能为空", ex.getMessage());
        assertAmount("25800.00", balanceOf(1L));
    }

    @Test
    @DisplayName("TC-DEP-016 数据一致性：连续三笔存款累计余额与每条流水快照正确")
    void deposit_multipleConsecutive_snapshotsCorrect() {
        int beforeTxn = txnCount(1L);

        accountService.deposit(1L, new BigDecimal("100.00"), "WEB", "zhangwei", 1L);
        assertAmount("25900.00", balanceOf(1L));
        assertAmount("25900.00", (BigDecimal) latestTxn(1L).get("balance_after"));

        accountService.deposit(1L, new BigDecimal("200.50"), "WEB", "zhangwei", 1L);
        assertAmount("26100.50", balanceOf(1L));
        assertAmount("26100.50", (BigDecimal) latestTxn(1L).get("balance_after"));

        accountService.deposit(1L, new BigDecimal("0.50"), "COUNTER", "teller", null);
        assertAmount("26101.00", balanceOf(1L));
        assertEquals(beforeTxn + 3, txnCount(1L));
        Map<String, Object> txn = latestTxn(1L);
        assertAmount("0.50", (BigDecimal) txn.get("amount"));
        assertAmount("26101.00", (BigDecimal) txn.get("balance_after"));
    }

    @Test
    @DisplayName("TC-DEP-014 边界值（规格 BR-05）：存款金额最多两位小数，100.005元应被拒绝")
    void deposit_threeDecimalAmount_shouldReject() {
        // BR-05 要求金额最多两位小数；当前实现通过 AmountUtil.scale 四舍五入为 100.01 后入账，
        // 本用例按需求规格设计，预期抛出业务异常。若未抛出则说明存在输入精度校验缺陷。
        assertThrows(BusinessException.class,
                () -> accountService.deposit(1L, new BigDecimal("100.005"), "WEB", "zhangwei", 1L));
    }
}
