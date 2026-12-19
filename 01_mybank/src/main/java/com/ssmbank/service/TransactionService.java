package com.ssmbank.service;

import com.ssmbank.common.PageResult;
import com.ssmbank.entity.Transaction;
import com.ssmbank.entity.TransactionQuery;

import java.util.List;

/**
 * 交易流水查询业务接口（流水写入由账户 / 贷款业务在事务内完成）
 */
public interface TransactionService {

    /**
     * 流水分页查询
     */
    PageResult<Transaction> page(TransactionQuery query);

    /**
     * 指定账户最近若干笔流水
     */
    List<Transaction> recentByAccount(Long accountId, int limit);

    /**
     * 全行最近若干笔流水（后台看板）
     */
    List<Transaction> recent(int limit);
}
