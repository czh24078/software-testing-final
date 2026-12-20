# -*- coding: utf-8 -*-
"""
把 Selenium 执行结果（results/execution_result.json）导出为用例素材表：
    03_素材/用例素材/慈曾华_还款交易流水_用例.xlsx

用法（在脚本目录执行）：
    python export_excel.py
"""
import json
import re
from pathlib import Path

from openpyxl import Workbook
from openpyxl.styles import Alignment, Border, Font, PatternFill, Side

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[2]
RESULT_JSON = HERE / "results" / "execution_result.json"
OUT_XLSX = ROOT / "03_素材" / "用例素材" / "慈曾华_还款交易流水_用例.xlsx"

HEADERS = ["用例编号", "所属模块", "子模块", "用例标题", "前置条件", "操作步骤",
           "预期结果", "优先级", "设计方法", "实际结果", "测试结论"]


def style_sheet(ws):
    thin = Side(style="thin", color="B7B7B7")
    border = Border(left=thin, right=thin, top=thin, bottom=thin)
    header_fill = PatternFill("solid", fgColor="1F4E79")
    for c in ws[1]:
        c.font = Font(name="微软雅黑", size=10, bold=True, color="FFFFFF")
        c.fill = header_fill
        c.alignment = Alignment(horizontal="center", vertical="center", wrap_text=True)
        c.border = border
    widths = [24, 14, 16, 34, 42, 44, 44, 8, 14, 56, 22]
    for i, w in enumerate(widths, 1):
        ws.column_dimensions[ws.cell(row=1, column=i).column_letter].width = w
    for row in ws.iter_rows(min_row=2):
        for c in row:
            c.font = Font(name="微软雅黑", size=9)
            c.alignment = Alignment(vertical="top", wrap_text=True)
            c.border = border
    ws.freeze_panes = "A2"
    ws.row_dimensions[1].height = 24


def main():
    data = json.loads(RESULT_JSON.read_text(encoding="utf-8"))
    wb = Workbook()
    ws = wb.active
    ws.title = "还款及交易流水用例"
    ws.append(HEADERS)
    for c in data["cases"]:
        conclusion = c["conclusion"]
        if c["status"] == "通过":
            conclusion = "通过"
        elif c.get("bug_id"):
            conclusion = f"不通过（缺陷 {c['bug_id']}）"
        else:
            conclusion = "不通过"
        ws.append([
            c["id"], c["module"], c["submodule"], c["title"], c["precondition"],
            c["steps"], c["expected"], c["priority"], c["method"], c["actual"], conclusion,
        ])
    style_sheet(ws)
    OUT_XLSX.parent.mkdir(parents=True, exist_ok=True)
    wb.save(OUT_XLSX)

    stat = f"共 {len(data['cases'])} 条用例：通过 {data['passed']}，不通过 {data['failed']}，错误 {data['errors']}"
    print("已生成:", OUT_XLSX)
    print(stat)


if __name__ == "__main__":
    main()
