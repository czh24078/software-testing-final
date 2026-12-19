package com.ssmbank.mapper;

import com.ssmbank.entity.Transaction;
import com.ssmbank.entity.TransactionQuery;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 交易流水数据访问接口
 */
public interface TransactionMapper {

    int insert(Transaction transaction);

    long countPage(TransactionQuery query);

    List<Transaction> selectPage(TransactionQuery query);

    List<Transaction> selectRecentByAccount(@Param("accountId") Long accountId, @Param("limit") int limit);

    List<Transaction> selectRecent(@Param("limit") int limit);

    long countToday();

    BigDecimal sumTodayAmount();
}
