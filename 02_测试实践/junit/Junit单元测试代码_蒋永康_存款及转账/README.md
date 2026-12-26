# JUnit 单元测试代码 —— 存款及转账模块（完善版）

- 作者：蒋永康（组长，学号 8002124266）
- 被测系统：东部银行管理系统（mybank V1.0）
- 被测模块：存款及转账（`AccountServiceImpl#deposit`、`#transfer`）
- 测试框架：JUnit Jupiter 5.11.4 + Maven Surefire 3.5.2
- 测试方案：见 `02_测试实践/junit/测试方案_蒋永康_存款及转账.md`

## 文件说明

| 文件 | 说明 |
|---|---|
| `AccountServiceTestSupport.java` | 测试公共支撑：加载 Spring 根容器、每个用例前执行 `bank.sql` 重置数据库、余额/流水查询与金额断言辅助方法 |
| `AccountServiceDepositTest.java` | 存款模块 16 个 JUnit 用例（TC-DEP-001 ~ TC-DEP-016） |
| `AccountServiceTransferTest.java` | 转账模块 21 个 JUnit 用例（TC-TRF-001 ~ TC-TRF-021） |
| `AccountServiceTransferConcurrencyTest.java` | 转账并发 2 个用例（TC-CONC-001 反向防死锁、TC-CONC-002 同向防丢失更新） |
| `bank.sql` | 测试数据初始化脚本（每个用例前重新执行） |

> 本目录是方便提交查看的测试代码副本；实际可运行位置为仓库 `01_mybank/src/test/`，本目录中的 Java 文件与之一致。

## 运行方式

1. 将 `01_mybank/src/main/resources/jdbc.properties.example` 复制为 `jdbc.properties`，填写本机 MySQL 账号密码；
2. 在 MySQL 中创建 `bank` 数据库并执行 `bank.sql`；
3. 在仓库 `01_mybank` 目录执行：

```bash
mvn test -Dmaven.test.failure.ignore=true
```

4. 查看 `01_mybank/target/surefire-reports/` 下的 `.txt` 与 `.xml` 报告，或直接查看 `02_测试实践/junit/surefire-reports/` 中的保存结果。

## 执行结果摘要

- 共执行 39 个用例：存款 16 个（通过 15、失败 1）、转账 21 个（全部通过）、转账并发 2 个（全部通过）；
- 通过率：38 / 39 = 97.44%；
- 失败用例：`TC-DEP-014`（存款金额 `100.005` 元按 BR-05 最多两位小数应拒绝，实际被四舍五入为 `100.01` 后入账），已记录为缺陷 **BUG-JIANG-001**。

详细测试方案、用例明细、缺陷分析与结论见：`02_测试实践/junit/测试方案_蒋永康_存款及转账.md` 和 `04_文档/实践/Junit单元测试报告文档_第13组_8002124266_蒋永康.docx`。
