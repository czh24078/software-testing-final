# 慈曾华 Selenium 实测证据（还款及交易流水查询）

- 测试日期：2026-12-20
- 被测系统：`http://127.0.0.1:8080/bank`（mybank V1.0）
- 环境：Windows 11 / JDK 21.0.9 / Tomcat 11.0.15 / MySQL 8.3.0（本机 3307）/ Edge 159.0.4402.55（无头）/ Selenium 4.55.0 / Python 3.13.12
- 数据基线：`01_mybank/src/test/resources/bank.sql`（每轮执行前通过脚本 `--reset-db` 重置）
- 完整可重放脚本与结果：`02_测试实践/selenium/selenium-慈曾华-还款及交易流水查询/`（`test_repay_txn.py`、`results/execution_result.json`、`results/evidence/`、`results/screenshots/`）
- 执行统计：32 条用例，通过 24，不通过 8（均为缺陷验证用例），错误 0；耗时约 208 秒

## 1. 关键数据变化（还款精度缺陷）

前置状态（TC-CZH-REPAY-001~009 顺序执行后）：

| 项目 | 值 |
|---|---|
| `bank_loan.id=1` 已还 `repay_amount` | 100.55 |
| `bank_loan.id=1` 剩余应还 | 51,824.45 |
| `bank_account.id=1` 余额 | 25,699.45 |
| 最新 LOAN_REPAY 流水 | 0.55 / 交易后余额 25,699.45 |

用例 TC-CZH-REPAY-010（输入 100.555）实际执行后数据库查询结果：

```
mysql> SELECT repay_amount, total_repay - repay_amount AS remaining FROM bank_loan WHERE id=1;
201.11    51723.89

mysql> SELECT balance FROM bank_account WHERE id=1;
25598.89

mysql> SELECT txn_type, amount, balance_after, remark FROM bank_transaction ORDER BY id DESC LIMIT 1;
LOAN_REPAY    100.56    25598.89    贷款还款 LN20240701093000001001
```

页面确认框文案：`确认从还款账户扣款 100.555 元？`；结果提示：`还款成功`。
用例 TC-CZH-REPAY-011（输入 0.004）：确认框 `确认从还款账户扣款 0.004 元？`；提示 `还款金额必须大于 0`；数据未变（已还 201.11、余额 25,598.89）。

## 2. 交易流水查询异常响应

| 用例 | 请求 URL | 页面标题 | 正文关键信息 |
|---|---|---|---|
| TC-CZH-TXN-008 | `/bank/txn/list?startDate=abc` | 操作提示 - 东部银行 | ⚠️ 系统繁忙，请稍后重试 错误码：500 请求地址：/bank/txn/list |
| TC-CZH-TXN-011 | `/bank/txn/list?pageNum=abc` | 操作提示 - 东部银行 | 同上 |
| TC-CZH-TXN-007 | `/bank/txn/list?startDate=2026-12-31&endDate=2026-01-01` | 交易明细 - 东部银行个人网银 | 共 0 笔交易；没有符合条件的交易记录（无日期区间提示） |
| TC-CZH-TXN-009 | `/bank/txn/list?pageNum=999` | 交易明细 - 东部银行个人网银 | 交易明细 共 10 笔交易；没有符合条件的交易记录；无分页控件 |

## 3. 管理端交易流水异常数据

实测时全行流水共 17 笔（`SELECT COUNT(*) FROM bank_transaction` = 17）：

- TC-CZH-ADMIN-TXN-005：关键字 `%` 查询，页面标题区显示 `全行交易流水（共 17 笔）`，第 1 页 15 行全部展示（期望 0 笔）。
- TC-CZH-ADMIN-TXN-006：访问 `.../admin/txn/list?keyword=%22%3E%3Cscript%3Edocument.title%3D%27XSS-CZH%27%3C/script%3E` 后 `document.title` 变为 `XSS-CZH`；源码回显片段 `<input type="text" name="keyword" value="">...`（原标签被闭合注入脚本）。

## 4. 截图索引（`03_素材/缺陷素材/截图/`）

- `BUG-CZH-REPAY-001_输入100.555.png`
- `BUG-CZH-REPAY-001_按100.56入账.png`
- `BUG-CZH-REPAY-002_输入0.004提示.png`
- `BUG-CZH-TXN-001_startDate=abc系统繁忙.png`
- `BUG-CZH-TXN-001_pageNum=abc系统繁忙.png`
- `BUG-CZH-TXN-002_开始日期晚于结束日期.png`
- `BUG-CZH-TXN-003_pageNum=999页码越界.png`
- `BUG-CZH-ADMIN-TXN-001_关键字百分号返回全部.png`
- `BUG-CZH-ADMIN-TXN-002_关键字XSS执行后.png`
