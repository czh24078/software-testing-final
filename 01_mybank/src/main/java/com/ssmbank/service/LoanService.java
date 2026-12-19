package com.ssmbank.service;

import com.ssmbank.common.PageResult;
import com.ssmbank.entity.Loan;
import com.ssmbank.entity.LoanQuery;

import java.math.BigDecimal;
import java.util.List;

/**
 * 贷款业务接口：申请、审批放款、拒绝、还款
 */
public interface LoanService {

    /**
     * 提交贷款申请
     */
    void apply(Long customerId, Long accountId, BigDecimal amount, Integer termMonths, String purpose);

    /**
     * 客户贷款列表
     */
    List<Loan> listByCustomer(Long customerId);

    /**
     * 后台分页查询
     */
    PageResult<Loan> page(LoanQuery query);

    Loan getById(Long loanId);

    /**
     * 审批通过并放款到申请时指定的账户
     */
    void approve(Long loanId, String approver, String remark);

    /**
     * 拒绝贷款申请
     */
    void reject(Long loanId, String approver, String remark);

    /**
     * 客户还款：从指定账户扣款，累计已还金额，还清后结清
     */
    void repay(Long loanId, Long customerId, BigDecimal amount);
}
