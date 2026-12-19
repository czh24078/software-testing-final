package com.ssmbank.service.impl;

import com.ssmbank.common.PageResult;
import com.ssmbank.entity.Transaction;
import com.ssmbank.entity.TransactionQuery;
import com.ssmbank.mapper.TransactionMapper;
import com.ssmbank.service.TransactionService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 交易流水查询实现
 */
@Service
public class TransactionServiceImpl implements TransactionService {

    private final TransactionMapper transactionMapper;

    public TransactionServiceImpl(TransactionMapper transactionMapper) {
        this.transactionMapper = transactionMapper;
    }

    @Override
    public PageResult<Transaction> page(TransactionQuery query) {
        TransactionQuery q = normalize(query);
        long total = transactionMapper.countPage(q);
        List<Transaction> list = total == 0 ? List.of() : transactionMapper.selectPage(q);
        return PageResult.of(q.getPageNum(), q.getPageSize(), total, list);
    }

    @Override
    public List<Transaction> recentByAccount(Long accountId, int limit) {
        int size = limit <= 0 ? 5 : Math.min(limit, 50);
        return transactionMapper.selectRecentByAccount(accountId, size);
    }

    @Override
    public List<Transaction> recent(int limit) {
        int size = limit <= 0 ? 10 : Math.min(limit, 50);
        return transactionMapper.selectRecent(size);
    }

    private TransactionQuery normalize(TransactionQuery query) {
        TransactionQuery q = query == null ? new TransactionQuery() : query;
        if (q.getPageNum() <= 0) {
            q.setPageNum(1);
        }
        if (q.getPageSize() <= 0) {
            q.setPageSize(10);
        }
        if (q.getPageSize() > 100) {
            q.setPageSize(100);
        }
        if (q.getKeyword() != null) {
            q.setKeyword(q.getKeyword().trim());
        }
        return q;
    }
}
