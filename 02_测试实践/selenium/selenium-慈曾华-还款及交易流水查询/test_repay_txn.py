# -*- coding: utf-8 -*-
"""
慈曾华 - Selenium 自动化测试：还款及交易流水查询模块
被测系统：东部银行管理系统 mybank（http://127.0.0.1:8080/bank）

运行方式（在脚本所在目录执行）：
    python test_repay_txn.py --reset-db
或（已自行保证数据库为 bank.sql 初始基线时）：
    python test_repay_txn.py

说明：
- 使用 Python 标准库 unittest 风格的轻量自研执行器，按固定顺序执行 32 条用例；
- 浏览器为 Microsoft Edge（无头模式），驱动由 Selenium Manager 自动管理；
- 结果输出：results/execution_result.json、results/summary.txt、results/screenshots/*.png；
- 数据库校验通过本机 mysql 客户端读取 01_mybank/src/main/resources/jdbc.properties 完成。
"""
import argparse
import datetime
import json
import os
import re
import subprocess
import sys
import time
import traceback
import urllib.parse
from pathlib import Path

from selenium import webdriver
from selenium.common.exceptions import NoAlertPresentException, TimeoutException, WebDriverException
from selenium.webdriver.common.by import By
from selenium.webdriver.edge.options import Options
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.support.ui import Select, WebDriverWait

BASE_URL = os.environ.get("BANK_BASE_URL", "http://127.0.0.1:8080/bank")
ROOT = Path(__file__).resolve().parents[3]
RESULTS_DIR = Path(__file__).resolve().parent / "results"
SCREENSHOT_DIR = RESULTS_DIR / "screenshots"
EVIDENCE_DIR = RESULTS_DIR / "evidence"
TODAY = datetime.date.today().isoformat()
MYSQL_BIN = os.environ.get("MYSQL_BIN", "")

F32 = r"\d+(?:,\d{3})*\.\d{2}"


# --------------------------------------------------------------------------- #
# 环境 / 数据库辅助
# --------------------------------------------------------------------------- #
def load_db_conf():
    prop = ROOT / "01_mybank" / "src" / "main" / "resources" / "jdbc.properties"
    text = prop.read_text(encoding="utf-8")
    cfg = {}
    for line in text.splitlines():
        if "=" in line and not line.strip().startswith("#"):
            k, v = line.split("=", 1)
            cfg[k.strip()] = v.strip()
    url = cfg["jdbc.url"]
    m = re.search(r"jdbc:mysql://([^/:]+):(\d+)/(\w+)", url)
    if not m:
        raise RuntimeError("无法解析 jdbc.url: " + url)
    return {
        "host": m.group(1), "port": m.group(2), "db": m.group(3),
        "user": cfg["jdbc.username"], "password": cfg["jdbc.password"],
    }


def find_mysql():
    global MYSQL_BIN
    if MYSQL_BIN and Path(MYSQL_BIN).exists():
        return MYSQL_BIN
    candidates = [
        r"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe",
        r"C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe",
        r"C:\Program Files\MySQL\MySQL Server 8.3\bin\mysql.exe",
    ]
    for c in candidates:
        if Path(c).exists():
            MYSQL_BIN = c
            return c
    raise RuntimeError("未找到 mysql 客户端，请设置环境变量 MYSQL_BIN")


def _mysql_cmd(conf):
    return [find_mysql(), "-h", conf["host"], "-P", conf["port"], "-u", conf["user"],
            f"-p{conf['password']}", "--default-character-set=utf8mb4", conf["db"]]


def db_query(sql):
    """执行 SQL，返回二维字符串列表（不含表头）。"""
    conf = load_db_conf()
    cmd = _mysql_cmd(conf) + ["--batch", "--raw", "-N", "-e", sql]
    r = subprocess.run(cmd, capture_output=True, text=True, encoding="utf-8")
    if r.returncode != 0:
        raise RuntimeError("MySQL 查询失败: " + (r.stderr or "")[:300])
    out = r.stdout.rstrip("\n")
    if not out:
        return []
    return [line.split("\t") for line in out.splitlines()]


def db_scalar(sql):
    rows = db_query(sql)
    return rows[0][0] if rows else None


def db_exec(sql):
    conf = load_db_conf()
    cmd = _mysql_cmd(conf) + ["-e", sql]
    r = subprocess.run(cmd, capture_output=True, text=True, encoding="utf-8")
    if r.returncode != 0:
        raise RuntimeError("MySQL 执行失败: " + (r.stderr or "")[:300])


def reset_database():
    """把 bank 库恢复为仓库中的 bank.sql 初始数据（覆盖现有库内数据）。"""
    conf = load_db_conf()
    sql_path = ROOT / "01_mybank" / "src" / "test" / "resources" / "bank.sql"
    subprocess.run(_mysql_cmd(conf) + ["-e",
                    "DROP DATABASE IF EXISTS bank; CREATE DATABASE bank DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;"],
                   check=True, capture_output=True)
    with open(sql_path, "r", encoding="utf-8") as f:
        r = subprocess.run(_mysql_cmd(conf), stdin=f, capture_output=True, text=True, encoding="utf-8")
    if r.returncode != 0:
        raise RuntimeError("导入 bank.sql 失败: " + (r.stderr or "")[:300])


# --------------------------------------------------------------------------- #
# 浏览器辅助
# --------------------------------------------------------------------------- #
def new_driver():
    opts = Options()
    opts.add_argument("--headless=new")
    opts.add_argument("--disable-gpu")
    opts.add_argument("--no-proxy-server")
    opts.add_argument("--window-size=1366,900")
    opts.add_argument("--lang=zh-CN")
    return webdriver.Edge(options=opts)


def norm(text):
    return re.sub(r"\s+", " ", (text or "")).strip()


def shot(d, case_id, tag):
    SCREENSHOT_DIR.mkdir(parents=True, exist_ok=True)
    path = SCREENSHOT_DIR / f"{case_id}_{tag}.png"
    d.save_screenshot(str(path))
    return f"results/screenshots/{path.name}"


def login_customer(d, username="zhangwei", password="user123"):
    d.get(BASE_URL + "/login")
    d.find_element(By.NAME, "username").send_keys(username)
    d.find_element(By.NAME, "password").send_keys(password)
    d.find_element(By.CSS_SELECTOR, "button[type=submit]").click()
    WebDriverWait(d, 8).until(lambda drv: "/login" not in drv.current_url)
    return d.current_url


def login_admin(d, username="admin", password="admin123"):
    d.get(BASE_URL + "/admin/login")
    d.find_element(By.NAME, "username").send_keys(username)
    d.find_element(By.NAME, "password").send_keys(password)
    d.find_element(By.CSS_SELECTOR, "button[type=submit]").click()
    WebDriverWait(d, 8).until(lambda drv: "/admin/login" not in drv.current_url)
    return d.current_url


def wait_toast(d, timeout=4):
    def _ready(drv):
        els = drv.find_elements(By.ID, "globalToast")
        if not els:
            return False
        el = els[0]
        return "show" in (el.get_attribute("class") or "") and el.text.strip() != ""
    WebDriverWait(d, timeout).until(_ready)
    return d.find_element(By.ID, "globalToast").text.strip()


def alert_text(d, timeout=3):
    WebDriverWait(d, timeout).until(EC.alert_is_present())
    al = d.switch_to.alert
    return al


def parse_money(s):
    return float(s.replace(",", ""))


def loan_card(d, loan_no):
    """返回包含指定贷款编号的贷款卡片 WebElement。"""
    cards = d.find_elements(By.CSS_SELECTOR, ".loan-card")
    for c in cards:
        if loan_no in c.text:
            return c
    raise AssertionError(f"未找到贷款 {loan_no} 对应的卡片")


def parse_loan(d, loan_no, loan_id):
    card = loan_card(d, loan_no)
    t = norm(card.text)
    status = next((s for s in ("还款中", "已结清", "待审批", "已拒绝") if s in t), "")
    m_rem = re.search(r"剩余应还（元）\s*(" + F32 + ")", t)
    m_paid = re.search(r"已还\s*(" + F32 + r")\s*元", t)
    btn = card.find_elements(By.CSS_SELECTOR, f'button[onclick="Bank.repay({loan_id})"]')
    inp = card.find_elements(By.CSS_SELECTOR, f"input#repay-{loan_id}")
    return {
        "text": t,
        "status": status,
        "remaining": parse_money(m_rem.group(1)) if m_rem else None,
        "repaid": parse_money(m_paid.group(1)) if m_paid else None,
        "has_button": len(btn) > 0,
        "has_input": len(inp) > 0,
    }


def go_loan_list(d):
    d.get(BASE_URL + "/loan/list")
    WebDriverWait(d, 6).until(EC.presence_of_element_located((By.CSS_SELECTOR, ".wrap")))


def set_repay_amount(d, loan_id, amount):
    inp = d.find_element(By.ID, f"repay-{loan_id}")
    d.execute_script("arguments[0].value='';", inp)
    if amount != "":
        inp.send_keys(str(amount))
        if inp.get_attribute("value") != str(amount):
            d.execute_script("arguments[0].value=arguments[1];", inp, str(amount))
    return inp


def click_repay(d, loan_id):
    d.find_element(By.CSS_SELECTOR, f'button[onclick="Bank.repay({loan_id})"]').click()


def repay_success(d, loan_id, amount, loan_no):
    """执行一次预期成功的还款：返回 (确认框文案, 提示文案, 刷新后的贷款信息)。"""
    set_repay_amount(d, loan_id, amount)
    old_wrap = d.find_element(By.CSS_SELECTOR, ".wrap")
    click_repay(d, loan_id)
    al = alert_text(d)
    confirm_text = al.text
    al.accept()
    toast = wait_toast(d)
    WebDriverWait(d, 8).until(EC.staleness_of(old_wrap))
    WebDriverWait(d, 6).until(EC.presence_of_element_located((By.CSS_SELECTOR, ".wrap")))
    time.sleep(0.2)
    return confirm_text, toast, parse_loan(d, loan_no, loan_id)


def repay_error(d, loan_id, amount, expect_confirm=True):
    """执行一次预期被业务规则拦截的还款：返回 (确认框文案或None, 提示文案)。"""
    set_repay_amount(d, loan_id, amount)
    click_repay(d, loan_id)
    confirm_text = None
    if expect_confirm:
        al = alert_text(d)
        confirm_text = al.text
        al.accept()
    toast = wait_toast(d)
    return confirm_text, toast


def txn_list_info(d):
    title = norm(d.find_element(By.CSS_SELECTOR, ".section-title").text)
    m = re.search(r"共\s*(\d+)\s*笔交易", title)
    total = int(m.group(1)) if m else None
    rows = []
    for tr in d.find_elements(By.CSS_SELECTOR, ".txn-table tbody tr"):
        tds = [td.text.strip() for td in tr.find_elements(By.TAG_NAME, "td")]
        if len(tds) == 1:  # “没有符合条件的交易记录”占位行
            continue
        rows.append(tds)
    placeholder = "没有符合条件的交易记录" in norm(d.find_element(By.CSS_SELECTOR, ".txn-table").text)
    has_pagination = len(d.find_elements(By.CSS_SELECTOR, ".pagination")) > 0
    return {"title": title, "total": total, "rows": rows, "placeholder": placeholder,
            "has_pagination": has_pagination}


def go_txn_list(d):
    d.get(BASE_URL + "/txn/list")
    WebDriverWait(d, 6).until(EC.presence_of_element_located((By.CSS_SELECTOR, ".txn-table")))


def set_input_value(d, el, value):
    d.execute_script("arguments[0].value=arguments[1];", el, value)


def safe_click(el):
    """点击可能触发整页跳转的元素；忽略导航瞬间 EdgeDriver 抛出的节点失效噪声。"""
    try:
        el.click()
    except WebDriverException as e:
        msg = str(e).lower()
        if "does not belong to the document" in msg or "stale element" in msg:
            pass
        else:
            raise


def wait_nav(d, before_url, ready_selector):
    """等待 GET 表单/链接跳转完成并重新渲染出目标节点。"""
    WebDriverWait(d, 10).until(lambda drv: drv.current_url != before_url)
    WebDriverWait(d, 8).until(lambda drv: drv.execute_script("return document.readyState") == "complete")
    WebDriverWait(d, 8).until(EC.presence_of_element_located((By.CSS_SELECTOR, ready_selector)))
    time.sleep(0.25)


def txn_filter(d, account_id=None, txn_type=None, start=None, end=None):
    before_url = d.current_url
    if account_id is not None:
        Select(d.find_element(By.NAME, "accountId")).select_by_value(str(account_id))
    if txn_type is not None:
        Select(d.find_element(By.NAME, "txnType")).select_by_value(txn_type)
    if start is not None:
        set_input_value(d, d.find_element(By.NAME, "startDate"), start)
    if end is not None:
        set_input_value(d, d.find_element(By.NAME, "endDate"), end)
    safe_click(d.find_element(By.CSS_SELECTOR, ".filter-bar button[type=submit]"))
    wait_nav(d, before_url, ".txn-table")


def admin_txn_info(d):
    head = norm(d.find_element(By.CSS_SELECTOR, ".card-head h3").text)
    m = re.search(r"共\s*(\d+)\s*笔", head)
    total = int(m.group(1)) if m else None
    rows = []
    for tr in d.find_elements(By.CSS_SELECTOR, ".data-table tbody tr"):
        tds = [td.text.strip() for td in tr.find_elements(By.TAG_NAME, "td")]
        if len(tds) == 1:
            continue
        rows.append(tds)
    placeholder = "没有符合条件的流水" in norm(d.find_element(By.CSS_SELECTOR, ".data-table").text)
    return {"head": head, "total": total, "rows": rows, "placeholder": placeholder}


def admin_filter(d, keyword=None, txn_type=None, start=None, end=None):
    before_url = d.current_url
    if keyword is not None:
        el = d.find_element(By.NAME, "keyword")
        d.execute_script("arguments[0].value='';", el)
        el.send_keys(keyword)
    if txn_type is not None:
        Select(d.find_element(By.NAME, "txnType")).select_by_value(txn_type)
    if start is not None:
        set_input_value(d, d.find_element(By.NAME, "startDate"), start)
    if end is not None:
        set_input_value(d, d.find_element(By.NAME, "endDate"), end)
    safe_click(d.find_element(By.CSS_SELECTOR, ".filter-bar button[type=submit]"))
    wait_nav(d, before_url, ".data-table")


def wait_admin_page(d):
    d.get(BASE_URL + "/admin/txn/list")
    WebDriverWait(d, 6).until(EC.presence_of_element_located((By.CSS_SELECTOR, ".data-table")))


# --------------------------------------------------------------------------- #
# 用例执行框架
# --------------------------------------------------------------------------- #
CASES = []


def case(cid, module, submodule, title, priority, method, precondition, steps, expected, bug_id=None):
    def deco(fn):
        CASES.append({
            "id": cid, "module": module, "submodule": submodule, "title": title,
            "priority": priority, "method": method, "precondition": precondition,
            "steps": steps, "expected": expected, "bug_id": bug_id, "func": fn,
        })
        return fn
    return deco


def evidence_dump(case_id, lines):
    EVIDENCE_DIR.mkdir(parents=True, exist_ok=True)
    path = EVIDENCE_DIR / f"{case_id}.txt"
    path.write_text("\n".join(lines) + "\n", encoding="utf-8")
    return f"results/evidence/{path.name}"


def run_case(case_def):
    cid = case_def["id"]
    rec = {k: case_def[k] for k in ("id", "module", "submodule", "title", "priority",
                                    "method", "precondition", "steps", "expected", "bug_id")}
    d = None
    t0 = time.time()
    try:
        d = new_driver()
        actual = case_def["func"](d)
        rec.update({"status": "通过", "actual": actual, "screenshots": [],
                    "notes": [], "duration_s": round(time.time() - t0, 2)})
        rec["conclusion"] = "通过"
    except AssertionError as e:
        rec.update({"status": "不通过", "actual": str(e), "screenshots": [],
                    "notes": [], "duration_s": round(time.time() - t0, 2)})
        if case_def.get("bug_id"):
            rec["conclusion"] = f"不通过（缺陷 {case_def['bug_id']}）"
        else:
            rec["conclusion"] = "不通过"
        rec["assertion"] = str(e)
    except Exception as e:  # 环境/脚本异常
        rec.update({"status": "错误", "actual": f"{type(e).__name__}: {e}", "screenshots": [],
                    "notes": [], "duration_s": round(time.time() - t0, 2),
                    "conclusion": "执行错误", "trace": traceback.format_exc()[-1500:]})
    finally:
        if d is not None:
            try:
                d.quit()
            except Exception:
                pass
    # 附加断言信息到记录（截图由用例函数自己记录到全局 CURRENT_SHOTS）
    if CURRENT_SHOTS.get(cid):
        rec["screenshots"] = CURRENT_SHOTS[cid]
    rec["notes"] = CURRENT_NOTES.get(cid, rec.get("notes", []))
    print(f"[{rec['status']}] {cid} {case_def['title']} ({rec['duration_s']}s)")
    if rec["status"] != "通过":
        print("      实际：" + str(rec["actual"])[:500])
    return rec


CURRENT_SHOTS = {}
CURRENT_NOTES = {}


def add_shot(case_id, d, tag):
    p = shot(d, case_id, tag)
    CURRENT_SHOTS.setdefault(case_id, []).append(p)
    return p


def add_note(case_id, line):
    CURRENT_NOTES.setdefault(case_id, []).append(line)


# --------------------------------------------------------------------------- #
# 还款模块用例（15 条）
# --------------------------------------------------------------------------- #
@case("TC-CZH-REPAY-001", "还款", "贷款列表展示", "还款页面元素与初始状态展示正确", "高",
      "页面检查",
      "已导入 bank.sql；客户 zhangwei 登录；贷款 1（LN20240701093000001001）状态=1、应还 51925.00、已还 0.00；放款账户 1 余额 25800.00",
      "1. 登录 zhangwei；2. 进入“贷款服务”页面；3. 查看贷款卡片的状态、剩余应还、还款输入框与按钮",
      "页面显示贷款 LN20240701093000001001，状态“还款中”，剩余应还 51,925.00，存在还款输入框和“立即还款”按钮")
def tc_repay_001(d):
    cid = "TC-CZH-REPAY-001"
    login_customer(d)
    go_loan_list(d)
    info = parse_loan(d, "LN20240701093000001001", 1)
    add_shot(cid, d, "贷款列表初始状态")
    assert info["status"] == "还款中", f"期望状态“还款中”，实际“{info['status']}”"
    assert info["remaining"] == 51925.00, f"期望剩余应还 51925.00，实际 {info['remaining']}"
    assert info["repaid"] == 0.00, f"期望已还 0.00，实际 {info['repaid']}"
    assert info["has_input"] and info["has_button"], "期望存在还款输入框与“立即还款”按钮"
    return f"状态：{info['status']}；剩余应还：{info['remaining']:.2f}；已还：{info['repaid']:.2f}；输入框与立即还款按钮均存在"


@case("TC-CZH-REPAY-002", "还款", "输入校验", "还款金额为空时提示请输入还款金额", "中",
      "等价类（无效）",
      "zhangwei 已登录并进入贷款服务；贷款 1 已还 0.00、账户 1 余额 25800.00",
      "1. 不填写还款金额；2. 点击“立即还款”；3. 观察提示与数据变化",
      "不弹出确认框，页面提示“请输入还款金额”，不发送还款请求，贷款与账户数据不变")
def tc_repay_002(d):
    cid = "TC-CZH-REPAY-002"
    login_customer(d)
    go_loan_list(d)
    set_repay_amount(d, 1, "")
    click_repay(d, 1)
    toast = wait_toast(d)
    add_shot(cid, d, "空金额提示")
    try:
        al = d.switch_to.alert
        raise AssertionError(f"期望不弹出确认框，实际弹出确认框：{al.text}")
    except NoAlertPresentException:
        pass
    repaid = float(db_scalar("SELECT repay_amount FROM bank_loan WHERE id=1"))
    bal = float(db_scalar("SELECT balance FROM bank_account WHERE id=1"))
    assert toast == "请输入还款金额", f"期望提示“请输入还款金额”，实际“{toast}”"
    assert repaid == 0.0 and bal == 25800.0, f"期望数据不变（已还0.00/余额25800.00），实际已还{repaid}/余额{bal}"
    add_note(cid, f"提示文案={toast}；DB已还={repaid:.2f}，余额={bal:.2f}")
    return f"提示“{toast}”，未弹出确认框；数据库贷款已还 0.00、账户余额 25800.00 均不变"


@case("TC-CZH-REPAY-003", "还款", "确认弹窗", "取消还款确认弹窗不执行还款", "中",
      "场景法",
      "zhangwei 已登录并进入贷款服务；贷款 1 已还 0.00、账户 1 余额 25800.00",
      "1. 输入还款金额 50；2. 点击“立即还款”；3. 在确认弹窗点击“取消”；4. 核对页面与数据库",
      "确认弹窗文案“确认从还款账户扣款 50 元？”，点击取消后不发送请求，页面无成功提示，贷款与账户数据不变")
def tc_repay_003(d):
    cid = "TC-CZH-REPAY-003"
    login_customer(d)
    go_loan_list(d)
    set_repay_amount(d, 1, "50")
    click_repay(d, 1)
    al = alert_text(d)
    text = al.text
    al.dismiss()
    time.sleep(0.8)
    add_shot(cid, d, "取消确认后")
    repaid = float(db_scalar("SELECT repay_amount FROM bank_loan WHERE id=1"))
    bal = float(db_scalar("SELECT balance FROM bank_account WHERE id=1"))
    txn_cnt = int(db_scalar("SELECT COUNT(*) FROM bank_transaction WHERE txn_type='LOAN_REPAY'"))
    assert text == "确认从还款账户扣款 50 元？", f"确认框文案不符：{text}"
    assert repaid == 0.0 and bal == 25800.0 and txn_cnt == 0, (
        f"取消后数据不应变化：已还{repaid:.2f}、余额{bal:.2f}、LOAN_REPAY流水{txn_cnt}条")
    add_note(cid, f"确认框={text}（已取消）；DB已还={repaid:.2f}，余额={bal:.2f}，LOAN_REPAY={txn_cnt}")
    return f"确认框“{text}”点击取消后无还款发生：已还 0.00、余额 25800.00、无新增还款流水"


@case("TC-CZH-REPAY-004", "还款", "正常还款", "整数金额部分还款成功并生成还款流水", "高",
      "有效等价类",
      "zhangwei 已登录；贷款 1 剩余应还 51925.00、账户 1 余额 25800.00",
      "1. 输入还款金额 100；2. 点击“立即还款”并确认；3. 等待页面刷新；4. 查看贷款卡片、账户余额与交易流水",
      "提示“还款成功”；已还 100.00、剩余应还 51,825.00；账户 1 余额 25,700.00；新增 LOAN_REPAY 流水 100.00、交易后余额 25,700.00")
def tc_repay_004(d):
    cid = "TC-CZH-REPAY-004"
    login_customer(d)
    go_loan_list(d)
    confirm_text, toast, info = repay_success(d, 1, "100", "LN20240701093000001001")
    add_shot(cid, d, "100元还款成功")
    bal = float(db_scalar("SELECT balance FROM bank_account WHERE id=1"))
    row = db_query("SELECT txn_type, amount, balance_after, remark FROM bank_transaction ORDER BY id DESC LIMIT 1")[0]
    assert confirm_text == "确认从还款账户扣款 100 元？", f"确认框不符：{confirm_text}"
    assert toast == "还款成功", f"期望提示“还款成功”，实际“{toast}”"
    assert info["repaid"] == 100.00 and info["remaining"] == 51825.00, (
        f"页面显示异常：已还 {info['repaid']}，剩余 {info['remaining']}")
    assert bal == 25700.00, f"期望账户余额 25700.00，实际 {bal:.2f}"
    assert row[0] == "LOAN_REPAY" and float(row[1]) == 100.00 and float(row[2]) == 25700.00, f"最新流水异常：{row}"
    add_note(cid, f"确认框={confirm_text}；提示={toast}；DB余额={bal:.2f}；最新流水={row}")
    return (f"提示“{toast}”；页面已还 100.00、剩余 51,825.00；账户余额 25,700.00；"
            f"新增流水 {row[0]} 金额 {row[1]} 交易后余额 {row[2]}（{row[3]}）")


@case("TC-CZH-REPAY-005", "还款", "正常还款", "两位小数金额部分还款成功", "高",
      "边界值（两位小数）",
      "前序 TC-CZH-REPAY-004 已还款 100.00；贷款 1 已还 100.00、剩余 51,825.00；账户 1 余额 25,700.00",
      "1. 输入还款金额 0.55；2. 确认还款；3. 查看刷新后的贷款与账户数据",
      "提示“还款成功”；已还 100.55、剩余 51,824.45；账户余额 25,699.45；新增 LOAN_REPAY 流水 0.55、交易后余额 25,699.45")
def tc_repay_005(d):
    cid = "TC-CZH-REPAY-005"
    login_customer(d)
    go_loan_list(d)
    confirm_text, toast, info = repay_success(d, 1, "0.55", "LN20240701093000001001")
    add_shot(cid, d, "0.55元还款成功")
    bal = float(db_scalar("SELECT balance FROM bank_account WHERE id=1"))
    row = db_query("SELECT txn_type, amount, balance_after FROM bank_transaction ORDER BY id DESC LIMIT 1")[0]
    assert toast == "还款成功", f"期望提示“还款成功”，实际“{toast}”"
    assert info["repaid"] == 100.55 and info["remaining"] == 51824.45, (
        f"页面显示异常：已还 {info['repaid']}，剩余 {info['remaining']}")
    assert bal == 25699.45, f"期望余额 25699.45，实际 {bal:.2f}"
    assert row[0] == "LOAN_REPAY" and float(row[1]) == 0.55 and float(row[2]) == 25699.45, f"最新流水异常：{row}"
    add_note(cid, f"提示={toast}；DB已还={info['repaid']:.2f}，剩余={info['remaining']:.2f}，余额={bal:.2f}；流水={row}")
    return f"提示“{toast}”；已还 100.55、剩余 51,824.45；余额 25,699.45；新增流水 LOAN_REPAY 0.55 / 交易后余额 25,699.45"


@case("TC-CZH-REPAY-006", "还款", "输入校验", "还款金额为 0 被拒绝", "中",
      "边界值（零值）",
      "zhangwei 已登录；贷款 1 已还 100.55、剩余 51,824.45；账户 1 余额 25,699.45",
      "1. 输入还款金额 0；2. 点击“立即还款”并确认；3. 查看提示与数据",
      "提示“还款金额必须大于 0”，不扣款、不生成流水，数据不变")
def tc_repay_006(d):
    cid = "TC-CZH-REPAY-006"
    login_customer(d)
    go_loan_list(d)
    confirm_text, toast = repay_error(d, 1, "0")
    add_shot(cid, d, "0元还款提示")
    repaid = float(db_scalar("SELECT repay_amount FROM bank_loan WHERE id=1"))
    bal = float(db_scalar("SELECT balance FROM bank_account WHERE id=1"))
    assert toast == "还款金额必须大于 0", f"期望提示“还款金额必须大于 0”，实际“{toast}”"
    assert repaid == 100.55 and bal == 25699.45, f"数据应不变，实际已还{repaid:.2f}、余额{bal:.2f}"
    add_note(cid, f"确认框={confirm_text}；提示={toast}；DB已还={repaid:.2f}，余额={bal:.2f}")
    return f"确认框“{confirm_text}”后提示“{toast}”；已还 100.55、余额 25,699.45 均不变"


@case("TC-CZH-REPAY-007", "还款", "输入校验", "负数还款金额被拒绝", "中",
      "等价类（无效）",
      "zhangwei 已登录；贷款 1 已还 100.55、剩余 51,824.45；账户 1 余额 25,699.45",
      "1. 输入还款金额 -10；2. 点击“立即还款”并确认；3. 查看提示与数据",
      "提示“还款金额必须大于 0”，不扣款、不生成流水，数据不变")
def tc_repay_007(d):
    cid = "TC-CZH-REPAY-007"
    login_customer(d)
    go_loan_list(d)
    confirm_text, toast = repay_error(d, 1, "-10")
    add_shot(cid, d, "负数还款提示")
    repaid = float(db_scalar("SELECT repay_amount FROM bank_loan WHERE id=1"))
    bal = float(db_scalar("SELECT balance FROM bank_account WHERE id=1"))
    assert toast == "还款金额必须大于 0", f"期望提示“还款金额必须大于 0”，实际“{toast}”"
    assert repaid == 100.55 and bal == 25699.45, f"数据应不变，实际已还{repaid:.2f}、余额{bal:.2f}"
    add_note(cid, f"确认框={confirm_text}；提示={toast}；DB已还={repaid:.2f}，余额={bal:.2f}")
    return f"输入 -10 确认框“{confirm_text}”后提示“{toast}”；已还 100.55、余额 25,699.45 不变"


@case("TC-CZH-REPAY-008", "还款", "输入校验", "还款金额超过剩余应还被拒绝", "高",
      "边界值（上界+1）",
      "zhangwei 已登录；贷款 1 已还 100.55、剩余应还 51,824.45",
      "1. 输入还款金额 60000（大于剩余应还 51824.45）；2. 确认还款；3. 查看提示与数据",
      "提示“还款金额不能超过剩余应还金额 51824.45 元”，不扣款、数据不变")
def tc_repay_008(d):
    cid = "TC-CZH-REPAY-008"
    login_customer(d)
    go_loan_list(d)
    confirm_text, toast = repay_error(d, 1, "60000")
    add_shot(cid, d, "超过剩余应还提示")
    repaid = float(db_scalar("SELECT repay_amount FROM bank_loan WHERE id=1"))
    bal = float(db_scalar("SELECT balance FROM bank_account WHERE id=1"))
    expected = "还款金额不能超过剩余应还金额 51824.45 元"
    assert toast == expected, f"期望提示“{expected}”，实际“{toast}”"
    assert repaid == 100.55 and bal == 25699.45, f"数据应不变，实际已还{repaid:.2f}、余额{bal:.2f}"
    add_note(cid, f"输入 60000；确认框={confirm_text}；提示={toast}；DB已还={repaid:.2f}，余额={bal:.2f}")
    return f"提示“{toast}”；已还 100.55、余额 25,699.45 不变"


@case("TC-CZH-REPAY-009", "还款", "输入校验", "还款金额不超过剩余应还但账户余额不足时被拒绝", "高",
      "边界值/场景法",
      "zhangwei 已登录；贷款 1 剩余应还 51,824.45；放款账户 1 当前余额 25,699.45",
      "1. 输入还款金额 30000（≤剩余应还 51824.45，但>账户余额 25699.45）；2. 确认还款；3. 查看提示与数据",
      "提示“还款账户余额不足，当前余额 25699.45 元”，不扣款、不生成流水，数据不变")
def tc_repay_009(d):
    cid = "TC-CZH-REPAY-009"
    login_customer(d)
    go_loan_list(d)
    confirm_text, toast = repay_error(d, 1, "30000")
    add_shot(cid, d, "余额不足提示")
    repaid = float(db_scalar("SELECT repay_amount FROM bank_loan WHERE id=1"))
    bal = float(db_scalar("SELECT balance FROM bank_account WHERE id=1"))
    expected = "还款账户余额不足，当前余额 25699.45 元"
    assert toast == expected, f"期望提示“{expected}”，实际“{toast}”"
    assert repaid == 100.55 and bal == 25699.45, f"数据应不变，实际已还{repaid:.2f}、余额{bal:.2f}"
    add_note(cid, f"输入 30000；确认框={confirm_text}；提示={toast}；DB已还={repaid:.2f}，余额={bal:.2f}")
    return f"提示“{toast}”；已还 100.55、余额 25,699.45 不变"


@case("TC-CZH-REPAY-010", "还款", "金额精度", "还款金额超过两位小数时应拒绝（缺陷验证）", "高",
      "边界值/错误推测",
      "zhangwei 已登录；贷款 1 已还 100.55、剩余 51,824.45；账户 1 余额 25,699.45；业务规则 BR-05 金额最多两位小数",
      "1. 输入还款金额 100.555；2. 点击“立即还款”并确认；3. 查看提示、页面数据与数据库变化",
      "系统拒绝超过两位小数的还款金额并提示格式错误，不扣款、不生成流水；已还与余额保持不变",
      bug_id="BUG-CZH-REPAY-001")
def tc_repay_010(d):
    cid = "TC-CZH-REPAY-010"
    login_customer(d)
    go_loan_list(d)
    set_repay_amount(d, 1, "100.555")
    add_shot(cid, d, "输入100.555")
    click_repay(d, 1)
    al = alert_text(d)
    confirm_text = al.text
    al.accept()
    toast = wait_toast(d)
    add_shot(cid, d, "确认后提示")
    time.sleep(1.6)
    WebDriverWait(d, 6).until(EC.presence_of_element_located((By.CSS_SELECTOR, ".wrap")))
    info = parse_loan(d, "LN20240701093000001001", 1)
    add_shot(cid, d, "实际按100.56入账")
    bal = float(db_scalar("SELECT balance FROM bank_account WHERE id=1"))
    repaid = float(db_scalar("SELECT repay_amount FROM bank_loan WHERE id=1"))
    row = db_query("SELECT txn_type, amount, balance_after FROM bank_transaction ORDER BY id DESC LIMIT 1")[0]
    add_note(cid, f"确认框={confirm_text}；提示={toast}；页面已还={info['repaid']}，剩余={info['remaining']}；"
                  f"DB已还={repaid:.2f}，余额={bal:.2f}；最新流水={row}")
    # 期望：拒绝超额小数 → 数据应保持 100.55 / 25699.45
    assert repaid == 100.55 and bal == 25699.45, (
        f"期望按 BR-05 拒绝超过两位小数的还款，数据不变（已还100.55、余额25699.45）；"
        f"实际：确认框“{confirm_text}”，提示“{toast}”，按四舍五入以 100.56 成功入账，"
        f"DB 已还 {repaid:.2f}、余额 {bal:.2f}，新增流水 {row[0]} {row[1]}，页面显示已还 {info['repaid']:.2f}")
    return "拒绝超额小数金额"


@case("TC-CZH-REPAY-011", "还款", "金额精度", "极小正数还款金额 0.004 应提示金额精度错误（缺陷验证，同源）", "中",
      "边界值/错误推测",
      "前序 TC-CZH-REPAY-010 已将贷款 1 的已还金额变成 201.11（含被四舍五入的 100.56），剩余 51,723.89；账户 1 余额 25,598.89；业务规则 BR-05",
      "1. 输入还款金额 0.004（大于 0 但超过两位小数）；2. 点击“立即还款”并确认；3. 查看提示",
      "系统按金额精度规则明确拒绝并提示“金额最多保留两位小数”等可理解提示；不扣款、数据不变",
      bug_id="BUG-CZH-REPAY-002")
def tc_repay_011(d):
    cid = "TC-CZH-REPAY-011"
    login_customer(d)
    go_loan_list(d)
    confirm_text, toast = repay_error(d, 1, "0.004")
    add_shot(cid, d, "输入0.004提示")
    repaid = float(db_scalar("SELECT repay_amount FROM bank_loan WHERE id=1"))
    bal = float(db_scalar("SELECT balance FROM bank_account WHERE id=1"))
    add_note(cid, f"确认框={confirm_text}；提示={toast}；DB已还={repaid:.2f}，余额={bal:.2f}")
    assert toast != "还款金额必须大于 0", (
        f"输入为正数 0.004，实际被四舍五入为 0.00 后提示“{toast}”（确认框“{confirm_text}”），"
        f"提示与用户输入的正数金额矛盾，未提示金额精度错误；DB 已还 {repaid:.2f}、余额 {bal:.2f}")
    return "给出金额精度提示"


@case("TC-CZH-REPAY-012", "还款", "全额还款", "全额还款后贷款结清且账户扣款正确", "高",
      "边界值（等于剩余应还）",
      "客户 lina 登录；贷款 2（LN20240705084500002002）状态=1、应还总额 20172.50、已还 0.00、剩余 20172.50；放款账户 3 余额 28600.50",
      "1. 退出当前用户并登录 lina；2. 进入贷款服务；3. 在贷款 2 输入 20172.50 并确认还款；4. 查看刷新后的贷款状态、账户余额与流水",
      "提示“还款成功”；贷款状态变为“已结清”，剩余应还 0.00、已还 20,172.50，还款入口消失；账户 3 余额 8,428.00；新增 LOAN_REPAY 流水 20,172.50、交易后余额 8,428.00")
def tc_repay_012(d):
    cid = "TC-CZH-REPAY-012"
    login_customer(d, "lina", "user123")
    go_loan_list(d)
    before = parse_loan(d, "LN20240705084500002002", 2)
    assert before["remaining"] == 20172.50, f"前置剩余应还应为 20172.50，实际 {before['remaining']}"
    confirm_text, toast, info = repay_success(d, 2, "20172.50", "LN20240705084500002002")
    add_shot(cid, d, "全额还款结清")
    status = db_scalar("SELECT status FROM bank_loan WHERE id=2")
    repaid_db = float(db_scalar("SELECT repay_amount FROM bank_loan WHERE id=2"))
    bal = float(db_scalar("SELECT balance FROM bank_account WHERE id=3"))
    row = db_query("SELECT txn_type, amount, balance_after FROM bank_transaction ORDER BY id DESC LIMIT 1")[0]
    assert toast == "还款成功", f"期望提示“还款成功”，实际“{toast}”"
    assert info["status"] == "已结清", f"期望状态“已结清”，实际“{info['status']}”"
    assert info["remaining"] == 0.00 and info["repaid"] == 20172.50, (
        f"页面数据异常：剩余 {info['remaining']}、已还 {info['repaid']}")
    assert str(status) == "3" and repaid_db == 20172.50, f"DB 贷款状态/已还异常：status={status}、repaid={repaid_db}"
    assert bal == 8428.00, f"期望账户 3 余额 8428.00，实际 {bal:.2f}"
    assert row[0] == "LOAN_REPAY" and float(row[1]) == 20172.50 and float(row[2]) == 8428.00, f"最新流水异常：{row}"
    add_note(cid, f"确认框={confirm_text}；提示={toast}；DB status={status}、repaid={repaid_db:.2f}、余额={bal:.2f}；流水={row}")
    return f"提示“{toast}”；状态“已结清”、剩余 0.00、已还 20,172.50；账户余额 8,428.00；新增流水 20,172.50/8,428.00"


@case("TC-CZH-REPAY-013", "还款", "状态约束", "已结清贷款不再提供还款入口", "中",
      "状态迁移",
      "前序 TC-CZH-REPAY-012 已使 lina 贷款 2 结清（status=3）",
      "1. lina 登录并进入贷款服务；2. 查看贷款 2 卡片",
      "贷款 2 状态“已结清”，卡片内不显示还款金额输入框与“立即还款”按钮")
def tc_repay_013(d):
    cid = "TC-CZH-REPAY-013"
    login_customer(d, "lina", "user123")
    go_loan_list(d)
    info = parse_loan(d, "LN20240705084500002002", 2)
    add_shot(cid, d, "已结清无还款入口")
    assert info["status"] == "已结清", f"期望状态“已结清”，实际“{info['status']}”"
    assert not info["has_input"] and not info["has_button"], "已结清贷款不应再显示还款输入框/按钮"
    add_note(cid, f"状态={info['status']}，has_input={info['has_input']}，has_button={info['has_button']}")
    return "状态“已结清”，页面无还款输入框与“立即还款”按钮"


@case("TC-CZH-REPAY-014", "还款", "访问控制", "未登录访问贷款页面与调用还款接口被拦截", "高",
      "安全/权限",
      "无登录会话；系统存在贷款 1",
      "1. 直接访问 /bank/loan/list；2. 在未登录页面用前端 fetch 调用 POST /bank/loan/repay（loanId=1&amount=1）",
      "页面请求被重定向到登录页并携带 redirect 参数；Ajax 还款接口返回 code=401“登录已过期，请重新登录”，不产生还款")
def tc_repay_014(d):
    cid = "TC-CZH-REPAY-014"
    d.get(BASE_URL + "/loan/list")
    url = d.current_url
    add_shot(cid, d, "未登录重定向登录页")
    res = d.execute_async_script("""
        var cb = arguments[arguments.length - 1];
        fetch('/bank/loan/repay', {
            method: 'POST',
            headers: {'X-Requested-With': 'XMLHttpRequest',
                      'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'},
            body: 'loanId=1&amount=1'
        }).then(function(r){ return r.json(); }).then(cb).catch(function(e){ cb({error: String(e)}); });
    """)
    repaid = float(db_scalar("SELECT repay_amount FROM bank_loan WHERE id=1"))
    assert "/login" in url and "redirect=" in url, f"期望重定向登录页，实际 {url}"
    assert res.get("code") == 401, f"期望 Ajax 返回 code=401，实际 {res}"
    assert repaid == 201.11, f"未登录请求不应产生还款，实际已还 {repaid:.2f}"
    add_note(cid, f"重定向={url}；Ajax响应={res}；DB已还={repaid:.2f}")
    return f"访问 /loan/list 重定向至 {url}；未登录 POST /loan/repay 返回 {res}，已还 201.11 不变"


@case("TC-CZH-REPAY-015", "还款", "连续还款/数据准备", "连续两笔 0.01 元还款均成功且数据累计正确", "中",
      "场景法",
      "zhangwei 登录；贷款 1 已还 201.11、剩余 51,723.89、状态还款中；账户 1 余额 25,598.89",
      "1. 进入贷款服务，输入 0.01 并确认还款；2. 等待刷新后再次输入 0.01 并确认还款；3. 核对累计结果",
      "两笔均提示“还款成功”；累计已还 201.13、剩余 51,723.87；账户 1 余额 25,598.87；新增 2 条 LOAN_REPAY 流水各 0.01")
def tc_repay_015(d):
    cid = "TC-CZH-REPAY-015"
    login_customer(d)
    go_loan_list(d)
    c1, t1, info1 = repay_success(d, 1, "0.01", "LN20240701093000001001")
    if info1["repaid"] != 201.12:
        raise AssertionError(f"第一笔 0.01 后期望已还 201.12，实际 {info1['repaid']}")
    c2, t2, info2 = repay_success(d, 1, "0.01", "LN20240701093000001001")
    add_shot(cid, d, "两笔0.01还款后")
    bal = float(db_scalar("SELECT balance FROM bank_account WHERE id=1"))
    cnt = int(db_scalar("SELECT COUNT(*) FROM bank_transaction WHERE txn_type='LOAN_REPAY' AND operator='customer'"))
    two = db_query("SELECT amount, balance_after FROM bank_transaction WHERE txn_type='LOAN_REPAY' ORDER BY id DESC LIMIT 2")
    assert t1 == "还款成功" and t2 == "还款成功", f"提示异常：{t1}/{t2}"
    assert info2["repaid"] == 201.13 and info2["remaining"] == 51723.87, (
        f"累计数据异常：已还 {info2['repaid']}、剩余 {info2['remaining']}")
    assert bal == 25598.87, f"期望余额 25598.87，实际 {bal:.2f}"
    assert len(two) == 2 and all(float(r[0]) == 0.01 for r in two), f"最近两笔流水异常：{two}"
    add_note(cid, f"两次提示={t1}/{t2}；页面已还={info2['repaid']:.2f}，剩余={info2['remaining']:.2f}；"
                  f"DB余额={bal:.2f}；最近两笔={two}；LOAN_REPAY总数={cnt}")
    return (f"两笔均“还款成功”；累计已还 201.13、剩余 51,723.87；余额 25,598.87；"
            f"最近两笔流水均为 LOAN_REPAY 0.01（交易后余额 {two[1][1]}→{two[0][1]}）")


# --------------------------------------------------------------------------- #
# 交易流水查询（客户前台，11 条）
# --------------------------------------------------------------------------- #
@case("TC-CZH-TXN-001", "交易流水查询", "默认列表", "默认加载本人全部交易明细并按时间倒序展示", "高",
      "场景法/有效等价类",
      "zhangwei 登录；完成前序 5 笔还款后，本人账户 1、2 下共有 10 笔交易（基线 5 笔 + 新增 5 笔 LOAN_REPAY）",
      "1. 点击导航“交易明细”或访问 /bank/txn/list；2. 查看总笔数、首行记录、排序",
      "标题显示“共 10 笔交易”，列表 10 行；首行为最新一笔贷款还款（-0.01、交易后余额 25,598.87），按交易时间/流水 ID 倒序")
def tc_txn_001(d):
    cid = "TC-CZH-TXN-001"
    login_customer(d)
    go_txn_list(d)
    info = txn_list_info(d)
    add_shot(cid, d, "默认交易明细")
    db_total = int(db_scalar(
        "SELECT COUNT(*) FROM bank_transaction t JOIN bank_account a ON a.id=t.account_id WHERE a.customer_id=1"))
    assert info["total"] == 10 and info["total"] == db_total, (
        f"期望共 10 笔（DB {db_total} 笔），页面显示 {info['total']} 笔")
    assert len(info["rows"]) == 10, f"期望列表 10 行，实际 {len(info['rows'])} 行"
    first = info["rows"][0]
    assert "贷款还款" in first[3] and "-0.01" in norm(first[4]) and norm(first[5]) == "25,598.87", (
        f"首行应为最新贷款还款 -0.01/余额25,598.87，实际：{first}")
    add_note(cid, f"页面总数={info['total']}，DB总数={db_total}，首行={first}")
    return f"共 {info['total']} 笔（与 DB 一致）；首行：{first[0]}｜{first[3]}｜{norm(first[4])}｜交易后余额 {first[5]}"


@case("TC-CZH-TXN-002", "交易流水查询", "账户筛选", "按储蓄账户筛选只显示该账户流水", "高",
      "有效等价类",
      "zhangwei 登录；账户 2（6222020000000002，储蓄账户）基线流水若干",
      "1. 进入交易明细；2. 账户下拉选择 6222020000000002（储蓄账户）；3. 点击查询；4. 查看总笔数与所有行账号",
      "仅显示账户 2 的流水，总笔数与数据库该账户记录数一致，所有行账号列均为 6222020000000002")
def tc_txn_002(d):
    cid = "TC-CZH-TXN-002"
    login_customer(d)
    go_txn_list(d)
    txn_filter(d, account_id=2)
    info = txn_list_info(d)
    add_shot(cid, d, "按储蓄账户筛选")
    db_cnt = int(db_scalar("SELECT COUNT(*) FROM bank_transaction WHERE account_id=2"))
    assert info["total"] == db_cnt and len(info["rows"]) == db_cnt, (
        f"期望 {db_cnt} 笔，页面显示 {info['total']} 笔/{len(info['rows'])} 行")
    bad = [r for r in info["rows"] if r[2] != "6222020000000002"]
    assert not bad, f"出现非账户 2 的流水：{bad[:2]}"
    add_note(cid, f"页面总数={info['total']}，DB账户2流水数={db_cnt}，账号列全部为6222020000000002")
    return f"共 {info['total']} 笔，全部账号为 6222020000000002（与 DB 该账户 {db_cnt} 笔一致）"


@case("TC-CZH-TXN-003", "交易流水查询", "类型筛选", "按贷款还款类型筛选只显示 LOAN_REPAY 流水", "高",
      "有效等价类",
      "zhangwei 登录；前序共产生 5 笔本人 LOAN_REPAY 流水（100.00、0.55、100.56、0.01、0.01）",
      "1. 进入交易明细；2. 类型下拉选择“贷款还款”；3. 点击查询；4. 查看笔数、类型列与金额方向",
      "共 5 笔；每行类型列为“贷款还款”，金额均带负号（-）表示支出，交易后余额与还款结果一致")
def tc_txn_003(d):
    cid = "TC-CZH-TXN-003"
    login_customer(d)
    go_txn_list(d)
    txn_filter(d, txn_type="LOAN_REPAY")
    info = txn_list_info(d)
    add_shot(cid, d, "按贷款还款类型筛选")
    db_cnt = int(db_scalar(
        "SELECT COUNT(*) FROM bank_transaction t JOIN bank_account a ON a.id=t.account_id "
        "WHERE a.customer_id=1 AND t.txn_type='LOAN_REPAY'"))
    assert info["total"] == 5 and info["total"] == db_cnt, f"期望 5 笔（DB {db_cnt}），实际 {info['total']} 笔"
    bad_type = [r for r in info["rows"] if "贷款还款" not in r[3]]
    bad_sign = [r for r in info["rows"] if not norm(r[4]).startswith("-")]
    assert not bad_type, f"类型列异常：{bad_type[:2]}"
    assert not bad_sign, f"贷款还款应为支出（带负号），实际：{bad_sign[:2]}"
    amounts = sorted(norm(r[4]) for r in info["rows"])
    add_note(cid, f"页面总数={info['total']}，DB={db_cnt}，金额集合={amounts}")
    return f"共 {info['total']} 笔，全部为“贷款还款”且金额带负号；金额：{', '.join(norm(r[4]) for r in info['rows'])}"


@case("TC-CZH-TXN-004", "交易流水查询", "日期筛选", "按当天日期范围筛选返回当日全部还款流水", "高",
      "边界值（起止同一天）",
      "zhangwei 登录；当日（测试执行日）产生 5 笔 LOAN_REPAY 流水，历史基线流水均早于当日",
      "1. 进入交易明细；2. 开始日期与结束日期均选择当天；3. 点击查询；4. 查看笔数与每行交易日期",
      "共 5 笔；每行交易时间均为当天日期；金额为当日 5 笔还款（-100.00、-0.55、-100.56、-0.01、-0.01）")
def tc_txn_004(d):
    cid = "TC-CZH-TXN-004"
    login_customer(d)
    go_txn_list(d)
    txn_filter(d, start=TODAY, end=TODAY)
    info = txn_list_info(d)
    add_shot(cid, d, "按当天日期筛选")
    db_cnt = int(db_scalar(
        "SELECT COUNT(*) FROM bank_transaction t JOIN bank_account a ON a.id=t.account_id "
        f"WHERE a.customer_id=1 AND DATE(t.created_at)='{TODAY}'"))
    assert info["total"] == 5 and info["total"] == db_cnt, f"期望当天 5 笔（DB {db_cnt}），实际 {info['total']} 笔"
    bad_date = [r for r in info["rows"] if not r[0].startswith(TODAY)]
    assert not bad_date, f"出现非当天记录：{bad_date[:2]}"
    add_note(cid, f"筛选日期={TODAY}~{TODAY}；页面总数={info['total']}，DB={db_cnt}；行日期均以{TODAY}开头")
    return f"日期 {TODAY}~{TODAY} 共 {info['total']} 笔，全部交易时间均为 {TODAY}，与 DB 一致"


@case("TC-CZH-TXN-005", "交易流水查询", "组合筛选", "账户+类型+日期组合筛选结果准确", "中",
      "场景法/判定表",
      "zhangwei 登录；账户 1（6222020000000001）当日有 5 笔 LOAN_REPAY 流水",
      "1. 进入交易明细；2. 账户选择 6222020000000001，类型选择“贷款还款”，起止日期均为当天；3. 点击查询",
      "共 5 笔；全部账号为 6222020000000001、类型“贷款还款”、交易日期为当天")
def tc_txn_005(d):
    cid = "TC-CZH-TXN-005"
    login_customer(d)
    go_txn_list(d)
    txn_filter(d, account_id=1, txn_type="LOAN_REPAY", start=TODAY, end=TODAY)
    info = txn_list_info(d)
    add_shot(cid, d, "组合筛选")
    assert info["total"] == 5 and len(info["rows"]) == 5, f"期望 5 笔，实际 {info['total']} 笔"
    for r in info["rows"]:
        assert r[2] == "6222020000000001" and "贷款还款" in r[3] and r[0].startswith(TODAY), f"组合条件不满足：{r}"
    amounts = [norm(r[4]) for r in info["rows"]]
    add_note(cid, f"页面总数={info['total']}，金额列表={amounts}")
    return f"共 {info['total']} 笔；账号=6222020000000001、类型=贷款还款、日期={TODAY} 全部满足；金额 {', '.join(amounts)}"


@case("TC-CZH-TXN-006", "交易流水查询", "无匹配结果", "无匹配日期范围显示空列表提示", "中",
      "无效/边界",
      "zhangwei 登录；本人无 2020 年交易记录",
      "1. 进入交易明细；2. 开始日期 2020-01-01、结束日期 2020-12-31；3. 点击查询",
      "显示“共 0 笔交易”，表格区显示“没有符合条件的交易记录”")
def tc_txn_006(d):
    cid = "TC-CZH-TXN-006"
    login_customer(d)
    go_txn_list(d)
    txn_filter(d, start="2020-01-01", end="2020-12-31")
    info = txn_list_info(d)
    add_shot(cid, d, "无匹配结果")
    assert info["total"] == 0, f"期望共 0 笔，实际 {info['total']} 笔"
    assert info["placeholder"] and len(info["rows"]) == 0, "期望显示“没有符合条件的交易记录”且无数据行"
    return "共 0 笔交易，表格显示“没有符合条件的交易记录”，无数据行"


@case("TC-CZH-TXN-007", "交易流水查询", "日期校验", "开始日期晚于结束日期应给出非法区间提示（缺陷验证）", "中",
      "边界值/错误推测",
      "zhangwei 登录；本人存在当日 5 笔与历史交易记录",
      "1. 进入交易明细；2. 开始日期填写 2026-12-31，结束日期填写 2026-01-01（开始晚于结束）；3. 点击查询",
      "系统识别日期区间非法并给出明确提示（如“开始日期不能晚于结束日期”），不将其当作正常空结果",
      bug_id="BUG-CZH-TXN-002")
def tc_txn_007(d):
    cid = "TC-CZH-TXN-007"
    login_customer(d)
    go_txn_list(d)
    txn_filter(d, start="2026-12-31", end="2026-01-01")
    info = txn_list_info(d)
    add_shot(cid, d, "开始日期晚于结束日期")
    page_text = norm(d.find_element(By.CSS_SELECTOR, "body").text)
    add_note(cid, f"页面总数={info['total']}，placeholder={info['placeholder']}，页面文本节选={page_text[:240]}")
    assert any(k in page_text for k in ("开始日期不能", "日期范围", "日期区间", "非法", "错误")), (
        f"开始日期 2026-12-31 晚于结束日期 2026-01-01，页面未给出任何日期区间非法提示，"
        f"仅显示“共 {info['total']} 笔交易”与“没有符合条件的交易记录”（与正常无数据结果无法区分）")
    return "提示日期区间非法"


@case("TC-CZH-TXN-008", "交易流水查询", "参数校验", "非法日期参数 startDate=abc 不应返回系统异常页（缺陷验证）", "中",
      "错误推测/健壮性",
      "zhangwei 已登录",
      "1. 登录 zhangwei；2. 浏览器直接访问 /bank/txn/list?startDate=abc；3. 查看页面响应",
      "系统应校验日期格式并返回友好提示（如“日期格式不正确”）或忽略非法参数，不应返回系统级错误页",
      bug_id="BUG-CZH-TXN-001")
def tc_txn_008(d):
    cid = "TC-CZH-TXN-008"
    login_customer(d)
    d.get(BASE_URL + "/txn/list?startDate=abc")
    time.sleep(0.6)
    title = d.title
    body = norm(d.find_element(By.TAG_NAME, "body").text)
    add_shot(cid, d, "startDate=abc系统繁忙")
    add_note(cid, f"title={title}；body={body[:300]}")
    assert "系统繁忙" not in body and "错误码：500" not in body, (
        f"访问 /txn/list?startDate=abc 未做日期格式校验，直接返回错误页：{title}｜{body[:200]}")
    return "友好校验提示"


@case("TC-CZH-TXN-009", "交易流水查询", "分页边界", "页码越界 pageNum=999 时应回到有效页或提示（缺陷验证）", "中",
      "边界值（超出总页数）",
      "zhangwei 登录；本人共 10 笔交易、每页 15 条，仅 1 页",
      "1. 登录 zhangwei；2. 访问 /bank/txn/list?pageNum=999；3. 查看标题总笔数、列表内容与分页区域",
      "页码超出范围时自动跳转到有效页（第 1 页）或给出页码非法提示；若返回空列表应明确提示页码无效且提供返回入口",
      bug_id="BUG-CZH-TXN-003")
def tc_txn_009(d):
    cid = "TC-CZH-TXN-009"
    login_customer(d)
    d.get(BASE_URL + "/txn/list?pageNum=999")
    time.sleep(0.6)
    info = txn_list_info(d)
    add_shot(cid, d, "pageNum=999页码越界")
    add_note(cid, f"title={info['title']}；rows={len(info['rows'])}；placeholder={info['placeholder']}；has_pagination={info['has_pagination']}")
    bad = (info["placeholder"] and len(info["rows"]) == 0 and info["total"] == 10
           and not info["has_pagination"])
    assert not bad, (
        f"访问 pageNum=999 时页面标题仍为“{info['title']}”，却显示“没有符合条件的交易记录”且无分页控件"
        f"（has_pagination={info['has_pagination']}），与“共 10 笔交易”自相矛盾，用户无法从当前页返回")
    return "自动回到第 1 页"


@case("TC-CZH-TXN-010", "交易流水查询", "重置筛选", "点击重置恢复全部交易明细", "中",
      "场景法",
      "zhangwei 登录；当前处于组合筛选结果页（5 笔）",
      "1. 在交易明细页设置账户/类型/日期筛选并查询；2. 点击筛选栏“重置”链接；3. 查看 URL、筛选控件与列表",
      "跳转回 /bank/txn/list；筛选控件恢复默认（全部账户/全部类型/日期为空）；列表恢复共 10 笔交易")
def tc_txn_010(d):
    cid = "TC-CZH-TXN-010"
    login_customer(d)
    go_txn_list(d)
    txn_filter(d, account_id=1, txn_type="LOAN_REPAY", start=TODAY, end=TODAY)
    before_url = d.current_url
    safe_click(d.find_element(By.LINK_TEXT, "重置"))
    wait_nav(d, before_url, ".txn-table")
    info = txn_list_info(d)
    add_shot(cid, d, "点击重置后")
    acc = Select(d.find_element(By.NAME, "accountId")).first_selected_option.text
    typ = Select(d.find_element(By.NAME, "txnType")).first_selected_option.text
    sd = d.find_element(By.NAME, "startDate").get_attribute("value")
    ed = d.find_element(By.NAME, "endDate").get_attribute("value")
    assert info["total"] == 10 and len(info["rows"]) == 10, f"重置后期望 10 笔，实际 {info['total']} 笔"
    assert acc == "全部账户" and typ == "全部类型" and sd == "" and ed == "", (
        f"筛选控件未重置：账户={acc}，类型={typ}，startDate={sd}，endDate={ed}")
    add_note(cid, f"重置后总数={info['total']}；账户={acc}，类型={typ}，startDate='{sd}'，endDate='{ed}'")
    return f"重置后恢复共 {info['total']} 笔交易；筛选控件为“{acc}”/“{typ}”，日期为空"


@case("TC-CZH-TXN-011", "交易流水查询", "参数校验", "非法页码参数 pageNum=abc 不应返回系统异常页（缺陷验证，同源）", "中",
      "错误推测/健壮性",
      "zhangwei 已登录",
      "1. 登录 zhangwei；2. 浏览器访问 /bank/txn/list?pageNum=abc；3. 查看响应",
      "系统应将无法解析的页码容错为第 1 页或返回友好参数提示，不应返回系统异常错误页",
      bug_id="BUG-CZH-TXN-001")
def tc_txn_011(d):
    cid = "TC-CZH-TXN-011"
    login_customer(d)
    d.get(BASE_URL + "/txn/list?pageNum=abc")
    time.sleep(0.6)
    title = d.title
    body = norm(d.find_element(By.TAG_NAME, "body").text)
    add_shot(cid, d, "pageNum=abc系统繁忙")
    add_note(cid, f"title={title}；body={body[:260]}")
    assert "系统繁忙" not in body and "500" not in body, (
        f"访问 /txn/list?pageNum=abc 未做类型容错，直接返回错误页：{title}｜{body[:160]}")
    return "容错为第1页"


# --------------------------------------------------------------------------- #
# 管理端交易流水查询（6 条）
# --------------------------------------------------------------------------- #
@case("TC-CZH-ADMIN-TXN-001", "交易流水查询（管理端）", "访问控制", "未登录访问管理端交易流水被重定向登录页", "中",
      "安全/权限",
      "无后台登录会话",
      "1. 直接访问 /bank/admin/txn/list；2. 查看跳转地址与页面标题",
      "被重定向至管理端登录页（/bank/admin/login），不泄露流水数据")
def tc_admin_001(d):
    cid = "TC-CZH-ADMIN-TXN-001"
    d.get(BASE_URL + "/admin/txn/list")
    time.sleep(0.4)
    url = d.current_url
    title = d.title
    add_shot(cid, d, "未登录管理端重定向")
    assert "/admin/login" in url and "全行交易流水" not in d.page_source, f"期望重定向管理端登录页，实际 {url}"
    add_note(cid, f"重定向URL={url}；title={title}")
    return f"重定向至 {url}（{title}），未展示流水数据"


@case("TC-CZH-ADMIN-TXN-002", "交易流水查询（管理端）", "默认列表/分页", "管理端全行流水分页展示正确", "高",
      "边界值（跨页）",
      "admin 登录；全行共 17 笔交易（基线 11 笔 + 前序 6 笔还款），每页 15 条，共 2 页",
      "1. 登录 admin；2. 进入“交易流水”；3. 查看第 1 页总笔数与行数；4. 点击“下一页”；5. 查看第 2 页行数与内容",
      "第 1 页显示“共 17 笔”且 15 行；点击下一页后第 2 页显示 2 行（共 17 笔），分页切换正确")
def tc_admin_002(d):
    cid = "TC-CZH-ADMIN-TXN-002"
    login_admin(d)
    wait_admin_page(d)
    p1 = admin_txn_info(d)
    add_shot(cid, d, "管理端第1页")
    db_cnt = int(db_scalar("SELECT COUNT(*) FROM bank_transaction"))
    nxt = d.find_elements(By.LINK_TEXT, "下一页")
    assert nxt, "第1页应有“下一页”链接"
    before_url = d.current_url
    safe_click(nxt[0])
    wait_nav(d, before_url, ".data-table")
    p2 = admin_txn_info(d)
    add_shot(cid, d, "管理端第2页")
    assert p1["total"] == 17 and p1["total"] == db_cnt, f"期望共 17 笔（DB {db_cnt}），第1页显示 {p1['total']} 笔"
    assert len(p1["rows"]) == 15, f"第1页期望 15 行，实际 {len(p1['rows'])} 行"
    assert p2["total"] == 17 and len(p2["rows"]) == 2, f"第2页期望 2 行，实际 {p2['total']} 笔/{len(p2['rows'])} 行"
    add_note(cid, f"DB总数={db_cnt}；第1页={p1['total']}笔/{len(p1['rows'])}行；第2页={p2['total']}笔/{len(p2['rows'])}行")
    return f"第 1 页共 {p1['total']} 笔显示 15 行；下一页第 2 页显示 {len(p2['rows'])} 行（共 {p2['total']} 笔），与 DB {db_cnt} 笔一致"


@case("TC-CZH-ADMIN-TXN-003", "交易流水查询（管理端）", "关键字查询", "按流水号精确关键字查询返回唯一记录", "高",
      "有效等价类",
      "admin 登录；全行共 17 笔交易",
      "1. 进入管理端交易流水；2. 在关键字输入框输入最新一笔还款流水的流水号；3. 点击查询；4. 查看总笔数与结果行",
      "共 1 笔；结果行流水号与查询关键字完全一致，类型“贷款还款”、客户为流水归属客户、交易后余额与数据库一致")
def tc_admin_003(d):
    cid = "TC-CZH-ADMIN-TXN-003"
    login_admin(d)
    wait_admin_page(d)
    txn_no, amount, bal, customer = db_query(
        "SELECT t.txn_no, t.amount, t.balance_after, c.real_name FROM bank_transaction t "
        "LEFT JOIN bank_account a ON a.id=t.account_id LEFT JOIN bank_customer c ON c.id=a.customer_id "
        "ORDER BY t.id DESC LIMIT 1")[0]
    admin_filter(d, keyword=txn_no)
    info = admin_txn_info(d)
    add_shot(cid, d, "按流水号查询")
    assert info["total"] == 1 and len(info["rows"]) == 1, f"期望 1 笔，实际 {info['total']} 笔/{len(info['rows'])} 行"
    row = info["rows"][0]
    assert row[1] == txn_no and "贷款还款" in row[4] and row[3] == customer, f"查询结果行异常：{row}"
    add_note(cid, f"关键字={txn_no}；结果={row}")
    return f"共 1 笔：流水号 {row[1]}｜{row[3]}｜{row[4]}｜{norm(row[5])}｜交易后余额 {row[6]}"


@case("TC-CZH-ADMIN-TXN-004", "交易流水查询（管理端）", "组合筛选", "管理端按类型+当天日期组合筛选结果准确", "中",
      "场景法/判定表",
      "admin 登录；当天共 6 笔 LOAN_REPAY（zhangwei 5 笔 + lina 1 笔）",
      "1. 进入管理端交易流水；2. 类型选择“贷款还款”，起止日期均选当天；3. 点击查询；4. 查看笔数、类型、日期、客户",
      "共 6 笔；全部类型为“贷款还款”、交易时间为当天，客户包含张伟（5 笔）与李娜（1 笔）")
def tc_admin_004(d):
    cid = "TC-CZH-ADMIN-TXN-004"
    login_admin(d)
    wait_admin_page(d)
    admin_filter(d, txn_type="LOAN_REPAY", start=TODAY, end=TODAY)
    info = admin_txn_info(d)
    add_shot(cid, d, "类型+日期组合筛选")
    db_cnt = int(db_scalar(f"SELECT COUNT(*) FROM bank_transaction WHERE txn_type='LOAN_REPAY' AND DATE(created_at)='{TODAY}'"))
    assert info["total"] == 6 and info["total"] == db_cnt, f"期望 6 笔（DB {db_cnt}），实际 {info['total']} 笔"
    for r in info["rows"]:
        assert "贷款还款" in r[4] and r[0].startswith(TODAY), f"行不满足条件：{r}"
    customers = sorted({r[3] for r in info["rows"]})
    assert customers == sorted(["张伟", "李娜"]), f"客户集合期望张伟/李娜，实际 {customers}"
    add_note(cid, f"页面总数={info['total']}，DB={db_cnt}，客户集合={customers}")
    return f"共 {info['total']} 笔，全部为当天“贷款还款”；客户分布：{', '.join(customers)}"


@case("TC-CZH-ADMIN-TXN-005", "交易流水查询（管理端）", "关键字查询", "关键字为 % 时不应匹配全部流水（缺陷验证）", "中",
      "错误推测/边界",
      "admin 登录；全行共 17 笔交易，无任何流水号/账号/备注字面包含字符 %",
      "1. 进入管理端交易流水；2. 关键字输入 %；3. 点击查询；4. 查看总笔数与结果",
      "关键字 % 应按普通字符进行字面匹配，返回 0 笔并提示“没有符合条件的流水”",
      bug_id="BUG-CZH-ADMIN-TXN-001")
def tc_admin_005(d):
    cid = "TC-CZH-ADMIN-TXN-005"
    login_admin(d)
    wait_admin_page(d)
    admin_filter(d, keyword="%")
    info = admin_txn_info(d)
    add_shot(cid, d, "关键字百分号返回全部")
    add_note(cid, f"keyword=%：页面总数={info['total']}，行数={len(info['rows'])}，head={info['head']}")
    assert info["total"] == 0 and info["placeholder"], (
        f"关键字输入 % 应按字面匹配返回 0 笔，实际被当作 SQL LIKE 通配符返回全部 {info['total']} 笔流水"
        f"（{len(info['rows'])} 行），查询结果严重失真")
    return "返回0笔"


@case("TC-CZH-ADMIN-TXN-006", "交易流水查询（管理端）", "输入输出安全", "管理端关键字回显未转义导致反射型 XSS（缺陷验证）", "高",
      "安全测试/错误推测",
      "admin 登录；管理端交易流水页关键字输入框回显查询参数 keyword",
      "1. 登录 admin；2. 访问 /bank/admin/txn/list?keyword=%22%3E%3Cscript%3Edocument.title%3D%27XSS-CZH%27%3C%2Fscript%3E；3. 观察页面标题与源码",
      "页面应对 keyword 进行 HTML 属性上下文转义（输出 &quot; &lt; &gt; 等实体），注入脚本不得执行，页面标题保持为管理后台标题",
      bug_id="BUG-CZH-ADMIN-TXN-002")
def tc_admin_006(d):
    cid = "TC-CZH-ADMIN-TXN-006"
    login_admin(d)
    payload = "\"><script>document.title='XSS-CZH'</script>"
    url = BASE_URL + "/admin/txn/list?keyword=" + urllib.parse.quote(payload)
    d.get(url)
    time.sleep(0.8)
    title = d.title
    src = d.page_source
    add_shot(cid, d, "关键字XSS执行后")
    snippet = ""
    m = re.search(r"<input[^>]*name=\"keyword\"[^>]*>", src)
    if m:
        snippet = m.group(0)[:220]
    add_note(cid, f"请求URL={url}；document.title={title}；回显 input 片段={snippet}")
    assert title != "XSS-CZH" and "XSS-CZH" not in title, (
        f"访问管理端交易流水关键字参数后页面标题被改为“{title}”，注入的 <script> 已执行，"
        f"input 回显片段：{snippet[:160]}")
    return "关键字已转义"


# --------------------------------------------------------------------------- #
# 主流程
# --------------------------------------------------------------------------- #
def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--reset-db", action="store_true", help="执行前把 bank 库重置为 bank.sql 初始数据")
    parser.add_argument("--only", default="", help="只执行编号包含该子串的用例（调试用）")
    args = parser.parse_args()

    RESULTS_DIR.mkdir(parents=True, exist_ok=True)
    SCREENSHOT_DIR.mkdir(parents=True, exist_ok=True)
    EVIDENCE_DIR.mkdir(parents=True, exist_ok=True)
    CURRENT_SHOTS.clear()
    CURRENT_NOTES.clear()

    if args.reset_db:
        reset_database()
        print("数据库已重置为 bank.sql 初始基线")

    cases = [c for c in CASES if args.only in c["id"]]
    results = []
    start = time.time()
    for c in cases:
        rec = run_case(c)
        results.append(rec)
        # 缺陷用例：将断言/证据落盘，便于缺陷素材引用
        if rec["status"] == "不通过":
            case_notes = CURRENT_NOTES.get(rec["id"], [])
            evidence_dump(rec["id"], [
                f"用例编号: {rec['id']}",
                f"缺陷编号: {rec.get('bug_id') or ''}",
                f"用例标题: {rec['title']}",
                f"期望结果: {rec['expected']}",
                f"实际结果: {rec['actual']}",
                "补充记录:",
                *[f"  - {n}" for n in case_notes],
            ])

    passed = sum(1 for r in results if r["status"] == "通过")
    failed = [r for r in results if r["status"] == "不通过"]
    errors = [r for r in results if r["status"] == "错误"]
    summary = {
        "tester": "慈曾华", "student_no": "8002124259", "class": "软件2409",
        "test_date": TODAY, "base_url": BASE_URL,
        "browser": "Microsoft Edge (headless, Selenium 4.55.0)",
        "total": len(results), "passed": passed, "failed": len(failed), "errors": len(errors),
        "defect_cases": [{"id": r["id"], "bug_id": r.get("bug_id"), "title": r["title"]} for r in failed],
        "duration_s": round(time.time() - start, 1), "cases": results,
    }
    out_json = RESULTS_DIR / "execution_result.json"
    out_json.write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")

    lines = [
        f"慈曾华 Selenium 自动化测试执行摘要（{TODAY}）",
        f"被测系统: {BASE_URL}    浏览器: {summary['browser']}",
        f"用例总数: {len(results)}    通过: {passed}    不通过: {len(failed)}    错误: {len(errors)}    耗时: {summary['duration_s']}s",
        "",
        "编号\t结论\t标题",
    ]
    for r in results:
        lines.append(f"{r['id']}\t{r['conclusion']}\t{r['title']}")
    if failed:
        lines.append("")
        lines.append("缺陷用例：")
        for r in failed:
            lines.append(f"- {r['id']} -> {r.get('bug_id')}：{r['title']}")
            lines.append(f"  实际：{r['actual']}")
    (RESULTS_DIR / "summary.txt").write_text("\n".join(lines) + "\n", encoding="utf-8")

    print("\n========== SUMMARY ==========")
    print("\n".join(lines[:4]))
    print("结果文件:", out_json)
    return 0 if not errors else 1


if __name__ == "__main__":
    sys.exit(main())
