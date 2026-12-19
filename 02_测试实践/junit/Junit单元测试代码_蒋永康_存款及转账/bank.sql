/*
Navicat MySQL Data Transfer

Source Server         : mysql8
Source Server Version : 50505
Source Host           : localhost:3306
Source Database       : bank

Target Server Type    : MYSQL
Target Server Version : 50505
File Encoding         : 65001

Date: 2026-12-15 08:45:24
*/

SET FOREIGN_KEY_CHECKS=0;

-- ----------------------------
-- Table structure for `bank_account`
-- ----------------------------
DROP TABLE IF EXISTS `bank_account`;
CREATE TABLE `bank_account` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `account_no` varchar(32) NOT NULL COMMENT '银行账号（16 位）',
  `customer_id` bigint(20) NOT NULL COMMENT '所属客户 ID',
  `account_type` varchar(20) NOT NULL DEFAULT 'CHECKING' COMMENT '账户类型：CHECKING 活期一本通 / SAVINGS 储蓄账户 / FIXED 定期存款',
  `balance` decimal(14,2) NOT NULL DEFAULT 0.00 COMMENT '账户余额（元）',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1 正常 0 冻结 2 销户',
  `branch` varchar(80) NOT NULL DEFAULT '总行营业部' COMMENT '开户网点',
  `open_time` datetime NOT NULL DEFAULT current_timestamp() COMMENT '开户时间',
  `created_at` datetime NOT NULL DEFAULT current_timestamp() COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_account_no` (`account_no`),
  KEY `idx_account_customer` (`customer_id`),
  KEY `idx_account_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COMMENT='银行账户表';

-- ----------------------------
-- Records of bank_account
-- ----------------------------
INSERT INTO `bank_account` VALUES ('1', '6222020000000001', '1', 'CHECKING', '25800.00', '1', '南昌高新区支行', '2026-03-01 09:20:00', '2026-12-15 00:07:41', '2026-12-15 00:07:41');
INSERT INTO `bank_account` VALUES ('2', '6222020000000002', '1', 'SAVINGS', '120000.00', '1', '南昌东湖区支行', '2026-03-01 09:26:00', '2026-12-15 00:07:41', '2026-12-15 00:07:41');
INSERT INTO `bank_account` VALUES ('3', '6222020000000003', '2', 'CHECKING', '28600.50', '1', '南昌西湖区支行', '2026-04-12 10:05:00', '2026-12-15 00:07:41', '2026-12-15 00:27:48');
INSERT INTO `bank_account` VALUES ('4', '6222020000000004', '3', 'CHECKING', '3200.00', '0', '南昌青山湖区支行', '2026-05-08 14:30:00', '2026-12-15 00:07:41', '2026-12-15 00:07:41');
INSERT INTO `bank_account` VALUES ('5', '6222020000000005', '2', 'FIXED', '50000.00', '1', '南昌东湖区支行', '2026-06-18 11:00:00', '2026-12-15 00:07:41', '2026-12-15 00:07:41');

-- ----------------------------
-- Table structure for `bank_admin`
-- ----------------------------
DROP TABLE IF EXISTS `bank_admin`;
CREATE TABLE `bank_admin` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(50) NOT NULL COMMENT '登录账号',
  `password` varchar(128) NOT NULL COMMENT '密码（SHA-256 加盐摘要）',
  `real_name` varchar(50) DEFAULT NULL COMMENT '姓名',
  `role` varchar(20) NOT NULL DEFAULT 'TELLER' COMMENT '角色：ADMIN 管理员 / TELLER 柜员',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1 启用 0 停用',
  `created_at` datetime NOT NULL DEFAULT current_timestamp() COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_admin_username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COMMENT='系统管理员（柜员）表';

-- ----------------------------
-- Records of bank_admin
-- ----------------------------
INSERT INTO `bank_admin` VALUES ('1', 'admin', '02d1f382651513eae26050f9a1356599865a7bd32e79118bb368e1558011871a', '系统管理员', 'ADMIN', '1', '2026-12-15 00:07:41', '2026-12-15 00:07:41');
INSERT INTO `bank_admin` VALUES ('2', 'teller', '02d1f382651513eae26050f9a1356599865a7bd32e79118bb368e1558011871a', '柜员小王', 'TELLER', '1', '2026-12-15 00:07:41', '2026-12-15 00:07:41');

-- ----------------------------
-- Table structure for `bank_customer`
-- ----------------------------
DROP TABLE IF EXISTS `bank_customer`;
CREATE TABLE `bank_customer` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(50) NOT NULL COMMENT '网银登录名',
  `password` varchar(128) NOT NULL COMMENT '密码（SHA-256 加盐摘要）',
  `real_name` varchar(50) NOT NULL COMMENT '真实姓名',
  `id_card` varchar(20) NOT NULL COMMENT '身份证号',
  `phone` varchar(20) NOT NULL COMMENT '手机号',
  `email` varchar(100) DEFAULT NULL COMMENT '电子邮箱',
  `address` varchar(200) DEFAULT NULL COMMENT '联系地址',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1 正常 0 冻结',
  `created_at` datetime NOT NULL DEFAULT current_timestamp() COMMENT '注册时间',
  `updated_at` datetime NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_customer_username` (`username`),
  UNIQUE KEY `uk_customer_id_card` (`id_card`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COMMENT='银行客户表';

-- ----------------------------
-- Records of bank_customer
-- ----------------------------
INSERT INTO `bank_customer` VALUES ('1', 'zhangwei', '86071fc868cce83aa6da6430b5c585b0535ed58cd431ed7dbdeec0bb13b71cbb', '张伟', '110101199001011234', '13800000001', 'zhangwei@example.com', '江西省南昌市高新区火炬大街11号', '1', '2026-12-15 00:07:41', '2026-12-15 00:07:41');
INSERT INTO `bank_customer` VALUES ('2', 'lina', '86071fc868cce83aa6da6430b5c585b0535ed58cd431ed7dbdeec0bb13b71cbb', '李娜', '110101199202022345', '13800000002', 'lina@example.com', '江西省南昌市高新区火炬大街331号', '1', '2026-12-15 00:07:41', '2026-12-15 00:07:41');
INSERT INTO `bank_customer` VALUES ('3', 'wangfang', '86071fc868cce83aa6da6430b5c585b0535ed58cd431ed7dbdeec0bb13b71cbb', '王芳', '110101199503033456', '13800000003', 'wangfang@example.com', '江西省南昌市北京东路11号', '1', '2026-12-15 00:07:41', '2026-12-15 00:07:41');
INSERT INTO `bank_customer` VALUES ('4', 'yang', '46eab42cbaa8ee2cdd213f187d25b854c6b4b4879111dbc8b40284feb5fd118f', '杨繁荣', '362528198809080624', '13576051848', '2132338@qq.com', null, '1', '2026-12-15 08:22:48', '2026-12-15 08:22:48');

-- ----------------------------
-- Table structure for `bank_loan`
-- ----------------------------
DROP TABLE IF EXISTS `bank_loan`;
CREATE TABLE `bank_loan` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `loan_no` varchar(32) NOT NULL COMMENT '贷款编号',
  `customer_id` bigint(20) NOT NULL COMMENT '申请客户 ID',
  `account_id` bigint(20) NOT NULL COMMENT '放款/还款账户 ID',
  `amount` decimal(14,2) NOT NULL COMMENT '贷款本金（元）',
  `rate` decimal(6,2) NOT NULL COMMENT '年化利率（%）',
  `term_months` int(11) NOT NULL COMMENT '贷款期限（月）：3/6/12/24/36',
  `purpose` varchar(100) NOT NULL COMMENT '贷款用途',
  `total_repay` decimal(14,2) NOT NULL COMMENT '应还总额（本金 + 利息）',
  `repay_amount` decimal(14,2) NOT NULL DEFAULT 0.00 COMMENT '已还金额',
  `status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '状态：0 待审批 1 还款中 2 已拒绝 3 已结清',
  `approver` varchar(50) DEFAULT NULL COMMENT '审批柜员',
  `apply_time` datetime NOT NULL DEFAULT current_timestamp() COMMENT '申请时间',
  `approve_time` datetime DEFAULT NULL COMMENT '审批时间',
  `remark` varchar(200) DEFAULT NULL COMMENT '审批意见',
  `created_at` datetime NOT NULL DEFAULT current_timestamp() COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_loan_no` (`loan_no`),
  KEY `idx_loan_customer` (`customer_id`),
  KEY `idx_loan_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COMMENT='贷款申请表';

-- ----------------------------
-- Records of bank_loan
-- ----------------------------
INSERT INTO `bank_loan` VALUES ('1', 'LN20240701093000001001', '1', '1', '50000.00', '3.85', '12', '个人装修消费', '51925.00', '0.00', '1', 'admin', '2024-07-01 09:30:00', '2024-07-01 15:20:00', '资质良好，审批通过', '2026-12-15 00:07:41', '2026-12-15 00:07:41');
INSERT INTO `bank_loan` VALUES ('2', 'LN20240705084500002002', '2', '3', '20000.00', '3.45', '3', '短期资金周转', '20172.50', '0.00', '1', 'admin', '2024-07-05 08:45:00', '2026-12-15 00:27:48', '资质良好，审批通过', '2026-12-15 00:07:41', '2026-12-15 00:27:48');

-- ----------------------------
-- Table structure for `bank_transaction`
-- ----------------------------
DROP TABLE IF EXISTS `bank_transaction`;
CREATE TABLE `bank_transaction` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `txn_no` varchar(32) NOT NULL COMMENT '交易流水号',
  `account_id` bigint(20) NOT NULL COMMENT '账户 ID',
  `account_no` varchar(32) NOT NULL COMMENT '账户账号（冗余，便于查询）',
  `txn_type` varchar(20) NOT NULL COMMENT '交易类型：OPEN_DEPOSIT/DEPOSIT/WITHDRAW/TRANSFER_OUT/TRANSFER_IN/LOAN_DISBURSE/LOAN_REPAY',
  `amount` decimal(14,2) NOT NULL COMMENT '交易金额（正数，方向由交易类型决定）',
  `balance_after` decimal(14,2) NOT NULL COMMENT '交易后余额',
  `opposite_account_no` varchar(32) DEFAULT NULL COMMENT '对方账号（转账时有值）',
  `channel` varchar(20) NOT NULL DEFAULT 'WEB' COMMENT '交易渠道：WEB 网银 / COUNTER 柜台 / SYSTEM 系统',
  `operator` varchar(50) DEFAULT NULL COMMENT '操作人（客户登录名或柜员登录名）',
  `remark` varchar(200) DEFAULT NULL COMMENT '备注',
  `created_at` datetime NOT NULL DEFAULT current_timestamp() COMMENT '交易时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_txn_no` (`txn_no`),
  KEY `idx_txn_account` (`account_id`),
  KEY `idx_txn_account_no` (`account_no`),
  KEY `idx_txn_type` (`txn_type`),
  KEY `idx_txn_created` (`created_at`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COMMENT='账户交易流水表';

-- ----------------------------
-- Records of bank_transaction
-- ----------------------------
INSERT INTO `bank_transaction` VALUES ('1', 'TN20240301092000001001', '1', '6222020000000001', 'OPEN_DEPOSIT', '10000.00', '10000.00', null, 'COUNTER', 'teller', '开户存入', '2024-03-01 09:20:00');
INSERT INTO `bank_transaction` VALUES ('2', 'TN20240305101500002002', '1', '6222020000000001', 'DEPOSIT', '20000.00', '30000.00', null, 'COUNTER', 'teller', '现金存款', '2024-03-05 10:15:00');
INSERT INTO `bank_transaction` VALUES ('3', 'TN20240312143000003003', '1', '6222020000000001', 'TRANSFER_OUT', '5000.00', '25000.00', '6222020000000003', 'WEB', 'zhangwei', '转账给李娜', '2024-03-12 14:30:00');
INSERT INTO `bank_transaction` VALUES ('4', 'TN20240312143000003004', '3', '6222020000000003', 'TRANSFER_IN', '5000.00', '13600.50', '6222020000000001', 'WEB', 'zhangwei', '张伟转入', '2024-03-12 14:30:00');
INSERT INTO `bank_transaction` VALUES ('5', 'TN20240320161200004005', '1', '6222020000000001', 'DEPOSIT', '800.00', '25800.00', null, 'WEB', 'zhangwei', '网银转入他行资金', '2024-03-20 16:12:00');
INSERT INTO `bank_transaction` VALUES ('6', 'TN20240412100500005006', '3', '6222020000000003', 'OPEN_DEPOSIT', '10000.00', '10000.00', null, 'COUNTER', 'teller', '开户存入', '2024-04-12 10:05:00');
INSERT INTO `bank_transaction` VALUES ('7', 'TN20240420110000006007', '3', '6222020000000003', 'WITHDRAW', '1399.50', '8600.50', null, 'WEB', 'lina', '网银取现', '2024-04-20 11:00:00');
INSERT INTO `bank_transaction` VALUES ('8', 'TN20240508143000007008', '4', '6222020000000004', 'OPEN_DEPOSIT', '3200.00', '3200.00', null, 'COUNTER', 'teller', '开户存入', '2024-05-08 14:30:00');
INSERT INTO `bank_transaction` VALUES ('9', 'TN20240618110000008009', '5', '6222020000000005', 'OPEN_DEPOSIT', '50000.00', '50000.00', null, 'COUNTER', 'admin', '定期存款存入', '2024-06-18 11:00:00');
INSERT INTO `bank_transaction` VALUES ('10', 'TN20240620101500009010', '2', '6222020000000002', 'OPEN_DEPOSIT', '120000.00', '120000.00', null, 'COUNTER', 'admin', '储蓄账户开户', '2024-06-20 10:15:00');
INSERT INTO `bank_transaction` VALUES ('11', 'TN20261215002748147572', '3', '6222020000000003', 'LOAN_DISBURSE', '20000.00', '28600.50', null, 'SYSTEM', 'admin', '贷款放款 LN20240705084500002002', '2026-12-15 00:27:48');
