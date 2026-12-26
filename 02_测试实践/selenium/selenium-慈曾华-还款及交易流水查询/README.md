# Selenium 自动化测试脚本 —— 还款及交易流水查询（慈曾华）

- 负责人：慈曾华（学号 8002124259，软件2409）
- 被测系统：东部银行管理系统 mybank V1.0（`http://127.0.0.1:8080/bank`）
- 工具：Python 3.13 + Selenium 4.55 + Microsoft Edge（无头模式，Selenium Manager 自动匹配驱动）
- 脚本入口：`test_repay_txn.py`（32 条用例，固定顺序执行，包含 8 条缺陷验证用例）

## 目录说明

```
selenium-慈曾华-还款及交易流水查询/
├─ test_repay_txn.py       # 自动化测试脚本（32 条用例 + 执行器）
├─ export_excel.py         # 由 results/execution_result.json 生成用例素材 xlsx
├─ requirements.txt
├─ README.md
└─ results/
   ├─ execution_result.json # 全部用例的执行明细（输入、预期、实际、结论、截图路径）
   ├─ summary.txt           # 执行摘要
   ├─ run_console.txt       # 控制台输出
   ├─ screenshots/          # 每条用例关键页面截图
   └─ evidence/             # 缺陷用例的证据说明（断言、DB 数据、页面文本）
```

## 运行前提

1. 本机 MySQL 已导入 `01_mybank/src/test/resources/bank.sql`，且 `01_mybank/src/main/resources/jdbc.properties` 存在并可连接；
2. `bank.war` 已部署到 Tomcat 11，`http://127.0.0.1:8080/bank/login` 可访问；
3. 已安装依赖：`python -m pip install -r requirements.txt`；
4. 脚本会读取 `jdbc.properties` 获取数据库连接信息（不上传密码），并通过本机 `mysql` 客户端做数据校验；MySQL 不在默认路径时设置环境变量 `MYSQL_BIN`。

## 运行方式

```bash
# 推荐：先自动把 bank 库重置为 bank.sql 初始基线，再执行全部 32 条用例（约 4 分钟）
python test_repay_txn.py --reset-db

# 数据库已是 bank.sql 初始基线时可直接执行
python test_repay_txn.py

# 只跑编号包含某子串的用例（调试）
python test_repay_txn.py --only TC-CZH-REPAY-010

# 生成用例素材表（03_素材/用例素材/慈曾华_还款交易流水_用例.xlsx）
python export_excel.py
```

> 注意：用例之间存在数据依赖（按 TC-CZH-REPAY-001 → … → TC-CZH-ADMIN-TXN-006 的顺序累计数据），
> 重跑前务必加 `--reset-db` 恢复基线，否则金额与笔数断言会因前序数据变化而失败。

## 覆盖范围

- **还款（15 条）**：页面展示、空金额、取消确认框、整数/两位小数部分还款、0 元、负数、超过剩余应还、账户余额不足、超过两位小数精度（缺陷）、极小金额精度（缺陷，同源）、全额结清、结清后再还款入口、未登录访问控制、连续还款累计。
- **交易流水查询-客户前台（11 条）**：默认列表、按账户、按类型、按日期、组合筛选、无匹配结果、日期倒置（缺陷）、非法日期参数（缺陷）、页码越界（缺陷）、重置筛选、非法页码参数（缺陷，同源）。
- **交易流水查询-管理端（6 条）**：未登录访问控制、全行流水分页、按流水号查询、类型+日期组合查询、关键字 `%` 通配符（缺陷）、关键字反射型 XSS（缺陷）。

## 结果概览（2026-12-20 执行）

- 用例总数 32：通过 24，不通过 8（均为已确认缺陷的验证用例），执行错误 0；
- 候选缺陷 7 条，详见 `03_素材/缺陷素材/慈曾华_还款交易流水_缺陷.md`；
- 报告见 `04_文档/实践/Selenium自动化测试报告文档_第13组_8002124259_慈曾华.docx`。
