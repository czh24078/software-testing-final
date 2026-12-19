package com.ssmbank.entity;

import com.ssmbank.common.Constants;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 贷款申请
 */
public class Loan implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    /** 贷款编号 */
    private String loanNo;
    private Long customerId;
    /** 放款 / 还款账户 */
    private Long accountId;
    /** 贷款本金 */
    private BigDecimal amount;
    /** 年化利率（%） */
    private BigDecimal rate;
    /** 期限（月） */
    private Integer termMonths;
    /** 用途 */
    private String purpose;
    /** 应还总额 */
    private BigDecimal totalRepay;
    /** 已还金额 */
    private BigDecimal repayAmount;
    /** 状态：0 待审批 1 还款中 2 已拒绝 3 已结清 */
    private Integer status;
    /** 审批人 */
    private String approver;
    private LocalDateTime applyTime;
    private LocalDateTime approveTime;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ------- 关联查询字段（非表字段） -------
    private String customerName;
    private String accountNo;

    public String getStatusText() {
        return Constants.loanStatusText(status);
    }

    /** 申请时间格式化文本 */
    public String getApplyTimeText() {
        if (applyTime == null) {
            return "";
        }
        return applyTime.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    /** 审批时间格式化文本 */
    public String getApproveTimeText() {
        if (approveTime == null) {
            return "—";
        }
        return approveTime.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    /** 剩余应还金额 */
    public BigDecimal getRemaining() {
        BigDecimal total = totalRepay == null ? BigDecimal.ZERO : totalRepay;
        BigDecimal repaid = repayAmount == null ? BigDecimal.ZERO : repayAmount;
        return total.subtract(repaid).setScale(2, java.math.RoundingMode.HALF_UP);
    }

    /** 每期（按月）应还金额，仅供参考展示 */
    public BigDecimal getMonthlyPay() {
        if (termMonths == null || termMonths <= 0) {
            return BigDecimal.ZERO;
        }
        return getRemaining().divide(BigDecimal.valueOf(termMonths), 2, java.math.RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLoanNo() {
        return loanNo;
    }

    public void setLoanNo(String loanNo) {
        this.loanNo = loanNo;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public void setRate(BigDecimal rate) {
        this.rate = rate;
    }

    public Integer getTermMonths() {
        return termMonths;
    }

    public void setTermMonths(Integer termMonths) {
        this.termMonths = termMonths;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public BigDecimal getTotalRepay() {
        return totalRepay;
    }

    public void setTotalRepay(BigDecimal totalRepay) {
        this.totalRepay = totalRepay;
    }

    public BigDecimal getRepayAmount() {
        return repayAmount;
    }

    public void setRepayAmount(BigDecimal repayAmount) {
        this.repayAmount = repayAmount;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getApprover() {
        return approver;
    }

    public void setApprover(String approver) {
        this.approver = approver;
    }

    public LocalDateTime getApplyTime() {
        return applyTime;
    }

    public void setApplyTime(LocalDateTime applyTime) {
        this.applyTime = applyTime;
    }

    public LocalDateTime getApproveTime() {
        return approveTime;
    }

    public void setApproveTime(LocalDateTime approveTime) {
        this.approveTime = approveTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getAccountNo() {
        return accountNo;
    }

    public void setAccountNo(String accountNo) {
        this.accountNo = accountNo;
    }
}
