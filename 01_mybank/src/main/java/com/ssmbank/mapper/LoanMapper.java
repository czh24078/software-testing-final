package com.ssmbank.mapper;

import com.ssmbank.entity.Loan;
import com.ssmbank.entity.LoanQuery;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 贷款数据访问接口
 */
public interface LoanMapper {

    int insert(Loan loan);

    Loan selectById(@Param("id") Long id);

    /** 加行锁查询，避免并发重复还款 */
    Loan selectByIdForUpdate(@Param("id") Long id);

    List<Loan> selectByCustomerId(@Param("customerId") Long customerId);

    long countPage(LoanQuery query);

    List<Loan> selectPage(LoanQuery query);

    int approve(@Param("id") Long id, @Param("approver") String approver, @Param("remark") String remark);

    int reject(@Param("id") Long id, @Param("approver") String approver, @Param("remark") String remark);

    int addRepay(@Param("id") Long id, @Param("amount") BigDecimal amount);

    int settle(@Param("id") Long id);

    /** 未结清贷款余额合计 */
    BigDecimal sumOutstanding();

    long countPending();
}
