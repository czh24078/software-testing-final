package com.ssmbank.service;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 账户业务 JUnit 测试公共支撑：加载 Spring 根容器、每个用例前通过 bank.sql 还原测试数据。
 */
public abstract class AccountServiceTestSupport {

    protected static ClassPathXmlApplicationContext context;
    protected static AccountService accountService;
    protected static DataSource dataSource;
    protected static JdbcTemplate jdbc;

    @BeforeAll
    static void startSpringContext() {
        context = new ClassPathXmlApplicationContext("classpath:spring/applicationContext.xml");
        accountService = context.getBean(AccountService.class);
        dataSource = context.getBean(DataSource.class);
        jdbc = new JdbcTemplate(dataSource);
    }

    @AfterAll
    static void closeSpringContext() {
        if (context != null) {
            context.close();
        }
    }

    @BeforeEach
    void resetDatabase() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            ScriptUtils.executeSqlScript(connection,
                    new EncodedResource(new ClassPathResource("bank.sql"), StandardCharsets.UTF_8));
        }
    }

    protected BigDecimal balanceOf(long accountId) {
        BigDecimal balance = jdbc.queryForObject(
                "SELECT balance FROM bank_account WHERE id = ?", BigDecimal.class, accountId);
        assertNotNull(balance, "账户不存在，无法读取余额: " + accountId);
        return balance;
    }

    protected int txnCount(long accountId) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM bank_transaction WHERE account_id = ?", Integer.class, accountId);
        return count == null ? 0 : count;
    }

    protected Map<String, Object> latestTxn(long accountId) {
        return jdbc.queryForMap(
                "SELECT txn_no, txn_type, amount, balance_after, opposite_account_no, channel, operator, remark "
                        + "FROM bank_transaction WHERE account_id = ? ORDER BY id DESC LIMIT 1",
                accountId);
    }

    protected void setAccountStatus(long accountId, int status) {
        jdbc.update("UPDATE bank_account SET status = ? WHERE id = ?", status, accountId);
    }

    protected void setCustomerStatus(long customerId, int status) {
        jdbc.update("UPDATE bank_customer SET status = ? WHERE id = ?", status, customerId);
    }

    protected void assertAmount(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual),
                "金额不匹配，期望 " + expected + "，实际 " + actual);
    }
}
