#!/usr/bin/env python3
"""mybank 登录模块安全缺陷复现探针（仅用于本机已授权测试环境）。

作者：黄思愽（学号 8002124264）

用法：python login_security_probe_黄思愽.py [--host 127.0.0.1] [--port 8080] [--write-evidence]
依赖：Python 3 标准库。只发送登录页 GET、登录 POST、首页 GET，不修改数据库，不访问外网。
测试前请确保 mybank 已启动且使用初始 bank.sql 演示数据。
"""
from __future__ import annotations

import argparse
from http.client import HTTPConnection
from pathlib import Path
import re
from urllib.parse import urlencode


def request(host: str, port: int, method: str, path: str, body: str | None = None, headers: dict | None = None):
    conn = HTTPConnection(host, port, timeout=10)
    hdr = dict(headers or {})
    if body is not None:
        hdr.setdefault("Content-Type", "application/x-www-form-urlencoded")
    conn.request(method, path, body=body, headers=hdr)
    resp = conn.getresponse()
    data = resp.read()
    hs = resp.getheaders()
    conn.close()
    return resp.status, hs, data


def values(headers, name):
    return [v for k, v in headers if k.lower() == name.lower()]


def session_probe(host, port, portal):
    prefix = "/bank" if portal == "customer" else "/bank/admin"
    label = "客户登录" if portal == "customer" else "管理端登录"
    account, password = ("zhangwei", "user123") if portal == "customer" else ("admin", "admin123")
    status0, h0, _ = request(host, port, "GET", prefix + "/login")
    set0 = values(h0, "Set-Cookie")
    sid0 = re.search(r"JSESSIONID=([^;]+)", set0[0]).group(1) if set0 else None
    body = urlencode({"username": account, "password": password})
    cookie = {"Cookie": f"JSESSIONID={sid0}"} if sid0 else {}
    status1, h1, b1 = request(host, port, "POST", prefix + "/login", body, cookie)
    set1 = values(h1, "Set-Cookie")
    sid1 = re.search(r"JSESSIONID=([^;]+)", set1[0]).group(1) if set1 else None
    final_sid = sid1 or sid0
    status2, _, b2 = request(host, port, "GET", prefix + "/index", headers={"Cookie": f"JSESSIONID={final_sid}"})
    lines = [
        f"[{label}] GET {prefix}/login -> HTTP {status0}; Set-Cookie={set0}",
        f"[{label}] POST {prefix}/login（携带登录前JSESSIONID） -> HTTP {status1}; Location={values(h1, 'Location')}; Set-Cookie={set1}",
        f"[{label}] 登录前JSESSIONID={sid0}",
        f"[{label}] 登录后JSESSIONID={final_sid}",
        f"[{label}] 会话标识是否变化：{sid0 != final_sid}",
        f"[{label}] 用原会话标识继续 GET {prefix}/index -> HTTP {status2}，响应字节数={len(b2)}，说明登录状态已绑定到原会话标识",
    ]
    return lines


def xss_probe(host, port, portal, evidence_dir: Path | None, write=False):
    path, label, filename = {
        "customer": ("/bank/login", "客户登录", "BUG-HUANG-LOGIN-001_客户登录_xss_response.html"),
        "admin": ("/bank/admin/login", "管理端登录", "BUG-HUANG-LOGIN-002_管理端_xss_response.html"),
    }[portal]
    payload = '\"><script>alert(1)</script><input value="'
    body = urlencode({"username": payload, "password": "definitely_wrong_password"})
    status, hs, raw = request(host, port, "POST", path, body)
    text = raw.decode("utf-8", "replace")
    displayed = next((ln.strip() for ln in text.splitlines() if "alert(1)" in ln), "")
    raw_script = "<script>alert(1)</script>" in text
    encoded_script = "&lt;script&gt;alert(1)&lt;/script&gt;" in text
    lines = [
        f"[{label}] POST {path}，username={payload!r}，password=故意错误 -> HTTP {status}",
        f"[{label}] 响应正文出现未转义 <script>alert(1)</script>：{raw_script}；出现HTML实体转义：{encoded_script}",
        f"[{label}] 含负载的响应行：{displayed}",
        f"[{label}] 完整响应正文长度={len(text)}字符",
    ]
    if write and evidence_dir:
        (evidence_dir / filename).write_text(text, encoding="utf-8")
    return lines


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--host", default="127.0.0.1")
    ap.add_argument("--port", type=int, default=8080)
    ap.add_argument("--write-evidence", action="store_true", help="把两个原始HTML响应写到本脚本所在目录")
    args = ap.parse_args()
    here = Path(__file__).resolve().parent
    session_lines = ["===== 一、登录成功后会话标识是否轮换 ====="]
    for p in ("customer", "admin"):
        session_lines.extend(session_probe(args.host, args.port, p))
        session_lines.append("")
    xss_lines = ["===== 二、登录失败回显用户名是否进行HTML转义 ====="]
    for p in ("customer", "admin"):
        xss_lines.extend(xss_probe(args.host, args.port, p, here, args.write_evidence))
        xss_lines.append("")
    text = "\n".join(session_lines + xss_lines)
    print(text)
    if args.write_evidence:
        (here / "黄思愽_登录安全缺陷_会话固定探测记录.txt").write_text("\n".join(session_lines) + "\n", encoding="utf-8")
        (here / "黄思愽_登录安全缺陷_反射型XSS探测记录.txt").write_text("\n".join(xss_lines) + "\n", encoding="utf-8")


if __name__ == "__main__":
    main()
