# 软件测试大作业协作仓库

2026-2027 学年第一学期期末软件测试大作业（理论与实践）

- 被测系统：东部银行管理系统（mybank）
- 小组：第【待填】组（【待填】班）
- 组长：蒋永康（8002124266）
- 组员：丁紫岚、慈曾华、黄思博
- 截止时间：2026-12-31 23:55

## 快速入口

- 协作规范与详细分工：[docs/协作文档.md](docs/协作文档.md)
- 提交要求：学习通作业作答区上传压缩包，并由组长发送至老师 QQ 邮箱 21257638@qq.com
- 最终压缩包命名：`XXX班XXX组大作业材料.rar`

## 分工一览

| 成员 | 工具模块 | 共享文档主责 |
|---|---|---|
| 蒋永康（组长） | JUnit：存款及转账（≥20 用例） | 软件测试计划书、环境部署、最终打包提交 |
| 丁紫岚 | Postman：取款及贷款（≥15 用例） | 软件测试用例表（≥15）、视频剪辑 |
| 慈曾华 | Selenium：还款及交易流水查询（≥15） | 答辩 PPT 整合 |
| 黄思博 | JMeter：客户登录及管理端登录（≥10 用例） | 软件缺陷报告（≥15） |

每人另需独立完成理论/实践大作业报告各 1 份、大作业体会各 1 份（≥500 字）。

## 目录结构

```
├─ docs/                 协作文档
├─ 00_项目资料/           老师资料索引
├─ 01_mybank/            被测项目源码基线（不含 target/.idea/本地 jdbc.properties）
├─ 02_测试实践/          junit / postman / jmeter / selenium
├─ 03_素材/              用例素材 / 缺陷素材 / PPT素材
├─ 04_文档/              理论 / 实践
├─ 05_个人/              每人个人报告与体会
└─ 06_视频素材/          各人录屏片段（实际大视频走网盘/QQ群）
```

## 本地运行准备

1. 进入 `01_mybank/src/main/resources/`，复制 `jdbc.properties.example` 为 `jdbc.properties` 并按本机 MySQL 修改账号密码；
2. 导入老师提供的 `bank.sql` 创建 `bank` 数据库；
3. 在 `01_mybank` 目录执行 `mvn clean package`；
4. 将 `target/bank.war` 部署到 Tomcat 11 的 `webapps/`，启动后访问：
   - 个人网银：http://localhost:8080/bank/login
   - 柜台管理：http://localhost:8080/bank/admin/login

## Git 协作约定

- `main` 分支为稳定版本，仅组长合并；
- 各人使用 `feat/<姓名拼音>-<模块>` 分支开发，例如 `feat/jiang-junit`、`feat/ding-postman`、`feat/ci-selenium`、`feat/huang-jmeter`；
- 提交前先 `git pull --rebase origin main`，完成后推送分支并提交 Pull Request；
- 禁止提交 `target/`、`.idea/`、`*.war`、真实数据库密码、视频等大文件；
- 详细规则见 [docs/协作文档.md](docs/协作文档.md)。
