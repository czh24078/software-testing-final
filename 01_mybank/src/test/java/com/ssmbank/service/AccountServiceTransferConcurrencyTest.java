package com.ssmbank.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 转账模块并发测试：
 * 1. 两账户反向转账并发（验证按账号升序加锁不会死锁，且双方余额守恒）；
 * 2. 多线程同向转账并发（验证行锁与事务不会丢失更新，余额与流水一致）。
 */
class AccountServiceTransferConcurrencyTest extends AccountServiceTestSupport {

    private static final String ACCOUNT_1 = "6222020000000001";
    private static final String ACCOUNT_3 = "6222020000000003";

    @Test
    @Timeout(30)
    @DisplayName("TC-CONC-001 并发反向转账5轮：升序加锁无死锁，双方余额守恒、流水号唯一")
    void transfer_reverseDirection_concurrent_noDeadlock() throws Exception {
        BigDecimal initial1 = balanceOf(1L);
        BigDecimal initial3 = balanceOf(3L);
        int beforeTxn1 = txnCount(1L);
        int beforeTxn3 = txnCount(3L);
        int rounds = 5;

        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            for (int r = 0; r < rounds; r++) {
                CountDownLatch ready = new CountDownLatch(2);
                CountDownLatch start = new CountDownLatch(1);
                Callable<Void> from1To3 = () -> {
                    ready.countDown();
                    start.await(5, TimeUnit.SECONDS);
                    accountService.transfer(1L, ACCOUNT_3, new BigDecimal("100.00"),
                            "反向并发A-" + System.nanoTime(), "zhangwei", 1L);
                    return null;
                };
                Callable<Void> from3To1 = () -> {
                    ready.countDown();
                    start.await(5, TimeUnit.SECONDS);
                    accountService.transfer(3L, ACCOUNT_1, new BigDecimal("100.00"),
                            "反向并发B-" + System.nanoTime(), "lina", 2L);
                    return null;
                };
                Future<Void> f1 = pool.submit(from1To3);
                Future<Void> f2 = pool.submit(from3To1);
                assertTrue(ready.await(5, TimeUnit.SECONDS), "并发线程未在规定时间内就绪");
                start.countDown();
                f1.get(15, TimeUnit.SECONDS);
                f2.get(15, TimeUnit.SECONDS);
            }
        } finally {
            pool.shutdownNow();
            pool.awaitTermination(5, TimeUnit.SECONDS);
        }

        assertAmount(initial1.toPlainString(), balanceOf(1L));
        assertAmount(initial3.toPlainString(), balanceOf(3L));
        assertEquals(beforeTxn1 + rounds * 2, txnCount(1L));
        assertEquals(beforeTxn3 + rounds * 2, txnCount(3L));

        Map<String, Object> unique = jdbc.queryForMap(
                "SELECT COUNT(*) AS total, COUNT(DISTINCT txn_no) AS distinct_no FROM bank_transaction");
        assertEquals(unique.get("total"), unique.get("distinct_no"));
    }

    @Test
    @Timeout(30)
    @DisplayName("TC-CONC-002 并发同向转账5线程：无丢失更新，转出/转入余额与流水数量一致")
    void transfer_sameDirection_concurrent_balanceConsistent() throws Exception {
        BigDecimal beforeTotal = balanceOf(1L).add(balanceOf(3L));
        int beforeTxn1 = txnCount(1L);
        int beforeTxn3 = txnCount(3L);
        int threads = 5;
        BigDecimal amount = new BigDecimal("100.00");

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            CountDownLatch ready = new CountDownLatch(threads);
            CountDownLatch start = new CountDownLatch(1);
            List<Future<Void>> futures = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                final int index = i;
                Callable<Void> task = () -> {
                    ready.countDown();
                    start.await(5, TimeUnit.SECONDS);
                    accountService.transfer(1L, ACCOUNT_3, amount,
                            "并发同向-" + index, "zhangwei", 1L);
                    return null;
                };
                futures.add(pool.submit(task));
            }
            assertTrue(ready.await(5, TimeUnit.SECONDS), "并发线程未在规定时间内就绪");
            start.countDown();
            for (Future<Void> future : futures) {
                future.get(15, TimeUnit.SECONDS);
            }
        } finally {
            pool.shutdownNow();
            pool.awaitTermination(5, TimeUnit.SECONDS);
        }

        assertAmount("25300.00", balanceOf(1L));
        assertAmount("29100.50", balanceOf(3L));
        assertEquals(0, beforeTotal.compareTo(balanceOf(1L).add(balanceOf(3L))));
        assertEquals(beforeTxn1 + threads, txnCount(1L));
        assertEquals(beforeTxn3 + threads, txnCount(3L));
    }
}
