package com.ssmbank.service;

import com.ssmbank.common.BusinessException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 转账模块 JUnit 单元测试。
 * <p>
 * 被测对象：AccountServiceImpl#transfer。
 * 基准数据来自 bank.sql：
 * 账户1（张伟，6222020000000001，25800.00）、账户2（张伟，6222020000000002，120000.00）、
 * 账户3（李娜，6222020000000003，28600.50）、账户4（王芳，6222020000000004，3200.00，已冻结）。
 */
class AccountServiceTransferTest extends AccountServiceTestSupport {

    private static final String ACCOUNT_1 = "6222020000000001";
    private static final String ACCOUNT_2 = "6222020000000002";
    private static final String ACCOUNT_3 = "6222020000000003";
    private static final String ACCOUNT_4 = "6222020000000004";

    @Test
    @DisplayName("TC-TRF-001 正常转账：行内转账1000元，双方余额与两条互补流水正确")
    void transfer_normal_success() {
        int beforeSourceTxn = txnCount(1L);
        int beforeTargetTxn = txnCount(3L);
        BigDecimal beforeTotal = balanceOf(1L).add(balanceOf(3L));

        accountService.transfer(1L, ACCOUNT_3, new BigDecimal("1000.00"), "转账测试", "zhangwei", 1L);

        assertAmount("24800.00", balanceOf(1L));
        assertAmount("29600.50", balanceOf(3L));
        assertEquals(0, beforeTotal.compareTo(balanceOf(1L).add(balanceOf(3L))));
        assertEquals(beforeSourceTxn + 1, txnCount(1L));
        assertEquals(beforeTargetTxn + 1, txnCount(3L));

        Map<String, Object> outTxn = latestTxn(1L);
        assertEquals("TRANSFER_OUT", outTxn.get("txn_type"));
        assertAmount("1000.00", (BigDecimal) outTxn.get("amount"));
        assertAmount("24800.00", (BigDecimal) outTxn.get("balance_after"));
        assertEquals(ACCOUNT_3, outTxn.get("opposite_account_no"));
        assertEquals("WEB", outTxn.get("channel"));
        assertEquals("zhangwei", outTxn.get("operator"));
        assertEquals("转账测试", outTxn.get("remark"));
        assertNotNull(outTxn.get("txn_no"));

        Map<String, Object> inTxn = latestTxn(3L);
        assertEquals("TRANSFER_IN", inTxn.get("txn_type"));
        assertAmount("1000.00", (BigDecimal) inTxn.get("amount"));
        assertAmount("29600.50", (BigDecimal) inTxn.get("balance_after"));
        assertEquals(ACCOUNT_1, inTxn.get("opposite_account_no"));
        assertEquals("WEB", inTxn.get("channel"));
        assertEquals("zhangwei", inTxn.get("operator"));
        assertEquals("转账测试", inTxn.get("remark"));
        assertNotNull(inTxn.get("txn_no"));
        assertNotEquals(outTxn.get("txn_no"), inTxn.get("txn_no"));
    }

    @Test
    @DisplayName("TC-TRF-002 边界值：转账0.01元成功，附言为空使用默认附言")
    void transfer_minAmount_nullRemark_success() {
        accountService.transfer(1L, ACCOUNT_3, new BigDecimal("0.01"), null, "zhangwei", 1L);

        assertAmount("25799.99", balanceOf(1L));
        assertAmount("28600.51", balanceOf(3L));
        assertEquals("网银转账", latestTxn(1L).get("remark"));
        assertEquals("网银转账", latestTxn(3L).get("remark"));
    }

    @Test
    @DisplayName("TC-TRF-003 边界值：转账上限50000.00元成功")
    void transfer_maxLimit_success() {
        accountService.transfer(2L, ACCOUNT_3, new BigDecimal("50000.00"), "大额测试", "zhangwei", 1L);

        assertAmount("70000.00", balanceOf(2L));
        assertAmount("78600.50", balanceOf(3L));
        assertAmount("50000.00", (BigDecimal) latestTxn(2L).get("amount"));
        assertAmount("50000.00", (BigDecimal) latestTxn(3L).get("amount"));
    }

    @Test
    @DisplayName("TC-TRF-004 边界值：转账超过上限50000.01元被拒绝且双方余额不变")
    void transfer_aboveLimit_rejected() {
        int beforeSourceTxn = txnCount(2L);
        int beforeTargetTxn = txnCount(3L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> accountService.transfer(2L, ACCOUNT_3, new BigDecimal("50000.01"), "超限", "zhangwei", 1L));

        assertEquals("转账金额不得超过 50000.00 元", ex.getMessage());
        assertAmount("120000.00", balanceOf(2L));
        assertAmount("28600.50", balanceOf(3L));
        assertEquals(beforeSourceTxn, txnCount(2L));
        assertEquals(beforeTargetTxn, txnCount(3L));
    }

    @Test
    @DisplayName("TC-TRF-005 边界值：转账金额为0被拒绝")
    void transfer_zeroAmount_rejected() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> accountService.transfer(1L, ACCOUNT_3, new BigDecimal("0.00"), "零元", "zhangwei", 1L));

        assertEquals("转账金额必须大于 0", ex.getMessage());
        assertAmount("25800.00", balanceOf(1L));
    }

    @Test
    @DisplayName("TC-TRF-006 无效等价类：转账金额为空被拒绝")
    void transfer_nullAmount_rejected() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> accountService.transfer(1L, ACCOUNT_3, null, "空金额", "zhangwei", 1L));

        assertEquals("请输入转账金额", ex.getMessage());
        assertAmount("25800.00", balanceOf(1L));
    }

    @Test
    @DisplayName("TC-TRF-007 无效等价类：转入账号为空白被拒绝")
    void transfer_blankTargetAccount_rejected() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> accountService.transfer(1L, "   ", new BigDecimal("100.00"), "空账号", "zhangwei", 1L));

        assertEquals("请填写转入账号", ex.getMessage());
        assertAmount("25800.00", balanceOf(1L));
    }

    @Test
    @DisplayName("TC-TRF-008 无效等价类：转入账号不存在被拒绝")
    void transfer_nonexistentTargetAccount_rejected() {
        int beforeTxn = txnCount(1L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> accountService.transfer(1L, "6222029999999999", new BigDecimal("100.00"), "账号不存在", "zhangwei", 1L));

        assertEquals("转入账户不存在，请核对账号", ex.getMessage());
        assertAmount("25800.00", balanceOf(1L));
        assertEquals(beforeTxn, txnCount(1L));
    }

    @Test
    @DisplayName("TC-TRF-009 边界值：向同一账户转账被拒绝")
    void transfer_sameAccount_rejected() {
        int beforeTxn = txnCount(1L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> accountService.transfer(1L, ACCOUNT_1, new BigDecimal("100.00"), "同账户", "zhangwei", 1L));

        assertEquals("不能向同一账户转账", ex.getMessage());
        assertAmount("25800.00", balanceOf(1L));
        assertEquals(beforeTxn, txnCount(1L));
    }

    @Test
    @DisplayName("TC-TRF-010 边界值：余额不足（超出0.01元）被拒绝并提示当前可用余额")
    void transfer_insufficientBalance_rejected() {
        int beforeSourceTxn = txnCount(1L);
        int beforeTargetTxn = txnCount(3L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> accountService.transfer(1L, ACCOUNT_3, new BigDecimal("25800.01"), "余额不足", "zhangwei", 1L));

        assertEquals("账户余额不足，当前可用余额 25800.00 元", ex.getMessage());
        assertAmount("25800.00", balanceOf(1L));
        assertAmount("28600.50", balanceOf(3L));
        assertEquals(beforeSourceTxn, txnCount(1L));
        assertEquals(beforeTargetTxn, txnCount(3L));
    }

    @Test
    @DisplayName("TC-TRF-011 边界值：转出金额等于账户余额时转账成功，转出后余额为0")
    void transfer_exactBalance_success() {
        accountService.transfer(1L, ACCOUNT_3, new BigDecimal("25800.00"), "全额转出", "zhangwei", 1L);

        assertAmount("0.00", balanceOf(1L));
        assertAmount("54400.50", balanceOf(3L));
        assertAmount("0.00", (BigDecimal) latestTxn(1L).get("balance_after"));
    }

    @Test
    @DisplayName("TC-TRF-012 状态校验：冻结的转出账户转账被拒绝")
    void transfer_frozenSourceAccount_rejected() {
        int beforeSourceTxn = txnCount(4L);
        int beforeTargetTxn = txnCount(1L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> accountService.transfer(4L, ACCOUNT_1, new BigDecimal("100.00"), "冻结转出", "wangfang", 3L));

        assertEquals("账户【6222020000000004】已冻结，无法交易", ex.getMessage());
        assertAmount("3200.00", balanceOf(4L));
        assertAmount("25800.00", balanceOf(1L));
        assertEquals(beforeSourceTxn, txnCount(4L));
        assertEquals(beforeTargetTxn, txnCount(1L));
    }

    @Test
    @DisplayName("TC-TRF-013 状态校验与事务回滚：转入账户冻结时拒绝转账，转出方余额不变且不生成流水")
    void transfer_frozenTargetAccount_rejectedAndRollback() {
        int beforeSourceTxn = txnCount(1L);
        int beforeTargetTxn = txnCount(4L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> accountService.transfer(1L, ACCOUNT_4, new BigDecimal("100.00"), "冻结转入", "zhangwei", 1L));

        assertEquals("账户【6222020000000004】已冻结，无法交易", ex.getMessage());
        assertAmount("25800.00", balanceOf(1L));
        assertAmount("3200.00", balanceOf(4L));
        assertEquals(beforeSourceTxn, txnCount(1L));
        assertEquals(beforeTargetTxn, txnCount(4L));
    }

    @Test
    @DisplayName("TC-TRF-014 状态校验：转入账户已销户时转账被拒绝且不生成流水")
    void transfer_closedTargetAccount_rejected() {
        setAccountStatus(3L, 2);
        int beforeSourceTxn = txnCount(1L);
        int beforeTargetTxn = txnCount(3L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> accountService.transfer(1L, ACCOUNT_3, new BigDecimal("100.00"), "销户转入", "zhangwei", 1L));

        assertEquals("账户【6222020000000003】已销户，无法交易", ex.getMessage());
        assertAmount("25800.00", balanceOf(1L));
        assertAmount("28600.50", balanceOf(3L));
        assertEquals(beforeSourceTxn, txnCount(1L));
        assertEquals(beforeTargetTxn, txnCount(3L));
    }

    @Test
    @DisplayName("TC-TRF-015 权限校验：操作他人账户转出被拒绝")
    void transfer_notOwnedSourceAccount_rejected() {
        int beforeSourceTxn = txnCount(3L);
        int beforeTargetTxn = txnCount(1L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> accountService.transfer(3L, ACCOUNT_1, new BigDecimal("100.00"), "越权", "zhangwei", 1L));

        assertEquals("无权操作该账户", ex.getMessage());
        assertAmount("28600.50", balanceOf(3L));
        assertAmount("25800.00", balanceOf(1L));
        assertEquals(beforeSourceTxn, txnCount(3L));
        assertEquals(beforeTargetTxn, txnCount(1L));
    }

    @Test
    @DisplayName("TC-TRF-016 状态校验：冻结客户的账户转账被拒绝")
    void transfer_frozenCustomer_rejected() {
        setCustomerStatus(1L, 0);
        int beforeSourceTxn = txnCount(1L);
        int beforeTargetTxn = txnCount(3L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> accountService.transfer(1L, ACCOUNT_3, new BigDecimal("100.00"), "冻结客户", "zhangwei", 1L));

        assertEquals("账号已被冻结，无法办理业务", ex.getMessage());
        assertAmount("25800.00", balanceOf(1L));
        assertAmount("28600.50", balanceOf(3L));
        assertEquals(beforeSourceTxn, txnCount(1L));
        assertEquals(beforeTargetTxn, txnCount(3L));
    }

    @Test
    @DisplayName("TC-TRF-017 无效等价类：转出账户不存在时转账被拒绝")
    void transfer_nonexistentSourceAccount_rejected() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> accountService.transfer(999999L, ACCOUNT_3, new BigDecimal("100.00"), "源账户不存在", "zhangwei", 1L));

        assertEquals("账户不存在", ex.getMessage());
    }

    @Test
    @DisplayName("TC-TRF-018 输入处理：转入账号前后空格被忽略、附言前后空格被修剪")
    void transfer_trimTargetAccountAndRemark_success() {
        accountService.transfer(1L, "  " + ACCOUNT_3 + "  ", new BigDecimal("100.00"), "  学费  ", "zhangwei", 1L);

        assertAmount("25700.00", balanceOf(1L));
        assertAmount("28700.50", balanceOf(3L));
        Map<String, Object> outTxn = latestTxn(1L);
        assertEquals(ACCOUNT_3, outTxn.get("opposite_account_no"));
        assertEquals("学费", outTxn.get("remark"));
        assertEquals("学费", latestTxn(3L).get("remark"));
    }

    @Test
    @DisplayName("TC-TRF-019 状态校验：转出账户已销户时转账被拒绝且不生成流水")
    void transfer_closedSourceAccount_rejected() {
        setAccountStatus(1L, 2);
        int beforeSourceTxn = txnCount(1L);
        int beforeTargetTxn = txnCount(3L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> accountService.transfer(1L, ACCOUNT_3, new BigDecimal("100.00"), "销户转出", "zhangwei", 1L));

        assertEquals("账户【6222020000000001】已销户，无法交易", ex.getMessage());
        assertAmount("25800.00", balanceOf(1L));
        assertAmount("28600.50", balanceOf(3L));
        assertEquals(beforeSourceTxn, txnCount(1L));
        assertEquals(beforeTargetTxn, txnCount(3L));
    }

    @Test
    @DisplayName("TC-TRF-020 同客户多账户：账户1向账户2转账成功，内部转移不改变客户总资产")
    void transfer_betweenSameCustomerAccounts_success() {
        BigDecimal beforeTotal = balanceOf(1L).add(balanceOf(2L));

        accountService.transfer(1L, ACCOUNT_2, new BigDecimal("500.00"), "同客户转存", "zhangwei", 1L);

        assertAmount("25300.00", balanceOf(1L));
        assertAmount("120500.00", balanceOf(2L));
        assertEquals(0, beforeTotal.compareTo(balanceOf(1L).add(balanceOf(2L))));
        assertEquals("TRANSFER_OUT", latestTxn(1L).get("txn_type"));
        assertEquals("TRANSFER_IN", latestTxn(2L).get("txn_type"));
        assertEquals(ACCOUNT_2, latestTxn(1L).get("opposite_account_no"));
        assertEquals(ACCOUNT_1, latestTxn(2L).get("opposite_account_no"));
    }

    @Test
    @DisplayName("TC-TRF-021 数据一致性：连续两笔转账余额链、流水快照与流水号唯一性正确")
    void transfer_consecutiveTransactions_snapshotsAndUniqueTxnNo() {
        accountService.transfer(1L, ACCOUNT_3, new BigDecimal("100.00"), "第一笔", "zhangwei", 1L);
        accountService.transfer(1L, ACCOUNT_3, new BigDecimal("200.00"), "第二笔", "zhangwei", 1L);

        assertAmount("25500.00", balanceOf(1L));
        assertAmount("28900.50", balanceOf(3L));

        Map<String, Object> outFirst = jdbc.queryForMap(
                "SELECT txn_no, amount, balance_after FROM bank_transaction "
                        + "WHERE account_id = 1 AND txn_type = 'TRANSFER_OUT' ORDER BY id DESC LIMIT 1 OFFSET 1");
        Map<String, Object> outSecond = latestTxn(1L);
        assertAmount("100.00", (BigDecimal) outFirst.get("amount"));
        assertAmount("25700.00", (BigDecimal) outFirst.get("balance_after"));
        assertAmount("200.00", (BigDecimal) outSecond.get("amount"));
        assertAmount("25500.00", (BigDecimal) outSecond.get("balance_after"));
        assertNotEquals(outFirst.get("txn_no"), outSecond.get("txn_no"));

        Map<String, Object> inFirst = jdbc.queryForMap(
                "SELECT txn_no, amount, balance_after FROM bank_transaction "
                        + "WHERE account_id = 3 AND txn_type = 'TRANSFER_IN' ORDER BY id DESC LIMIT 1 OFFSET 1");
        Map<String, Object> inSecond = latestTxn(3L);
        assertAmount("100.00", (BigDecimal) inFirst.get("amount"));
        assertAmount("28700.50", (BigDecimal) inFirst.get("balance_after"));
        assertAmount("200.00", (BigDecimal) inSecond.get("amount"));
        assertAmount("28900.50", (BigDecimal) inSecond.get("balance_after"));
        assertNotEquals(inFirst.get("txn_no"), inSecond.get("txn_no"));
    }
}
