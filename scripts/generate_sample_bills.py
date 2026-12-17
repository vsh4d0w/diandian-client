#!/usr/bin/env python3
"""生成供「导入账单」使用的 2026-05-01 至今合理账单 CSV。"""

from __future__ import annotations

import argparse
import csv
import hashlib
import json
import random
from collections import Counter
from datetime import date, timedelta
from pathlib import Path

COLUMNS = [
    "日期", "类型", "分类", "账户", "目标账户", "金额(元)", "备注", "不计入收支",
    "消费场景", "餐段", "人数", "城市", "实体ID",
]

ACCOUNTS = ["现金", "微信支付", "支付宝", "招商银行卡", "信用卡"]


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--start", default="2026-05-01")
    parser.add_argument("--end", default=date.today().isoformat())
    parser.add_argument("--seed", type=int, default=20261217)
    parser.add_argument("--out", default=str(Path(__file__).resolve().parents[1] / "testdata"))
    args = parser.parse_args()

    start = date.fromisoformat(args.start)
    end = date.fromisoformat(args.end)
    rng = random.Random(args.seed)
    rows: list[dict[str, str]] = []

    def add(
        day: date,
        time: str,
        kind: str,
        category: str = "",
        account: str = "",
        target: str = "",
        cents: int = 0,
        note: str = "",
        excluded: bool = False,
        scene: str = "",
        meal: str = "",
        party: str = "",
        city: str = "",
    ) -> None:
        if day < start or day > end:
            return
        rows.append({
            "日期": f"{day.isoformat()} {time}",
            "类型": kind,
            "分类": category,
            "账户": account,
            "目标账户": target,
            "金额(元)": f"{cents / 100:.2f}",
            "备注": note,
            "不计入收支": "是" if excluded else "否",
            "消费场景": scene,
            "餐段": meal,
            "人数": party,
            "城市": city,
            "实体ID": "",
        })

    def chance(p: float) -> bool:
        return rng.random() < p

    breakfast_notes = ["豆浆油条", "包子豆浆", "煎饼果子", "小米粥", "鸡蛋灌饼"]
    lunch_notes = ["公司食堂", "外卖盖饭", "牛肉面", "和同事午餐", "轻食沙拉"]
    dinner_notes = ["家常菜", "番茄炒蛋", "米饭炒菜", "面条", "小炒"]
    coffee_notes = ["冰美式", "拿铁", "生椰拿铁", "美式"]
    lunch_scenes = ["食堂", "外卖", "堂食"]

    day = start
    while day <= end:
        weekday = day.weekday()  # Mon=0
        if weekday < 5:
            if chance(0.88):
                add(
                    day, "07:35" if chance(0.5) else "08:05", "支出", "早餐",
                    "微信支付" if chance(0.6) else "现金",
                    cents=rng.randrange(700, 1601), note=rng.choice(breakfast_notes),
                    scene="早餐店", meal="早餐", party="1", city="北京",
                )
            if chance(0.96):
                add(
                    day, "12:00" if chance(0.7) else "12:20", "支出", "午餐",
                    "支付宝" if chance(0.55) else "微信支付",
                    cents=rng.randrange(1800, 4201), note=rng.choice(lunch_notes),
                    scene=rng.choice(lunch_scenes), meal="午餐", party="1", city="北京",
                )
            if chance(0.92):
                if chance(0.9):
                    add(day, "08:10", "支出", "地铁", "微信支付", cents=rng.choice([400, 500, 600]), note="上班通勤", scene="交通", city="北京")
                else:
                    add(day, "08:20", "支出", "打车", "支付宝", cents=rng.randrange(1800, 3501), note="雨天打车上班", scene="交通", city="北京")
            if chance(0.45):
                add(day, "10:15", "支出", "咖啡", "微信支付", cents=rng.randrange(1500, 3201), note=rng.choice(coffee_notes), scene="咖啡店", city="北京")
        else:
            if chance(0.62):
                add(day, "09:00", "支出", "早餐", "微信支付", cents=rng.randrange(800, 1801), note=rng.choice(breakfast_notes), scene="早餐店", meal="早餐", party="1", city="北京")
            if chance(0.72):
                add(day, "12:30", "支出", "午餐", "支付宝", cents=rng.randrange(2200, 4801), note="周末早午餐", scene="堂食", meal="午餐", party="1", city="北京")

        # 晚餐：平时多是家常饭，偶尔和朋友聚餐。
        if chance(0.96):
            if chance(0.06):
                add(day, "18:30", "支出", "晚餐", "微信支付", cents=rng.randrange(12000, 28001),
                    note="和朋友聚餐，AA 后", scene="堂食", meal="晚餐", party=str(rng.randint(2, 4)), city="北京")
            else:
                add(day, "18:40" if chance(0.5) else "19:05", "支出", "晚餐", "支付宝",
                    cents=rng.randrange(2200, 7801), note=rng.choice(dinner_notes),
                    scene="堂食" if chance(0.7) else "外卖", meal="晚餐", party="1", city="北京")
        day += timedelta(days=1)

    # 每月固定收支與轉賬。
    month = start.replace(day=1)
    while month <= end:
        salary = 18500_00 if month.month < 9 else 19800_00
        add(month.replace(day=10), "09:00", "收入", "工资", "招商银行卡", cents=salary,
            note=f"{month.month}月工资", scene="工资")
        add(month.replace(day=1), "08:00", "支出", "房租", "招商银行卡", cents=3200_00,
            note=f"{month.month}月房租", scene="租房", city="北京")
        add(month.replace(day=5), "09:30", "支出", "水电", "招商银行卡",
            cents=rng.randrange(15000, 28001), note=f"{month.month}月水电费", scene="居家")
        add(month.replace(day=15), "10:00", "支出", "话费", "支付宝", cents=5900,
            note="手机话费", scene="通讯")
        add(month.replace(day=15), "10:01", "支出", "网络", "支付宝", cents=6900,
            note="宽带月费", scene="通讯")
        add(month.replace(day=10), "09:05", "转账", "", "招商银行卡", "支付宝", cents=4000_00,
            note="转入支付宝作日常开销")
        add(month.replace(day=25), "20:00", "转账", "", "支付宝", "微信支付", cents=800_00,
            note="给微信钱包充值")
        add(month.replace(day=8), "07:30", "转账", "", "招商银行卡", "信用卡", cents=1500_00,
            note="信用卡还款")
        add(month.replace(day=12), "15:00", "支出", "线上购物", "支付宝",
            cents=rng.randrange(6000, 26001), note="网购日用品", scene="网购")
        add(month.replace(day=18), "19:00", "支出", "购物", "信用卡",
            cents=rng.randrange(12000, 42001), note="添置衣物", scene="商场")
        if month.month in (5, 7, 10):
            add(month.replace(day=22), "19:30", "支出", "电影", "微信支付",
                cents=rng.randrange(4000, 7001), note="周末看电影", scene="影院")
        if month.month in (6, 8, 11):
            add(month.replace(day=16), "20:10", "支出", "游戏", "微信支付",
                cents=rng.randrange(3000, 12801), note="游戏充值", scene="网购")
        if month.month in (5, 9):
            add(month.replace(day=20), "12:00", "收入", "绩效", "招商银行卡",
                cents=rng.randrange(80000, 150001), note=f"{month.month}月绩效奖金")
        if month.month in (6, 8, 10):
            add(month.replace(day=19), "18:00", "收入", "兼职", "支付宝",
                cents=rng.randrange(50000, 160001), note="周末兼职")
        month = (month + timedelta(days=32)).replace(day=1)

    # 周度日常采购。
    day = start
    while day <= end:
        if day.weekday() == 5 and chance(0.85):
            add(day, "16:30", "支出", "日用", "支付宝", cents=rng.randrange(5000, 18001),
                note="超市采购", scene="超市", city="北京")
        if day.weekday() == 6 and chance(0.45):
            add(day, "15:30", "支出", "购物", "微信支付", cents=rng.randrange(5000, 15001),
                note="便利店采购", scene="便利店", city="北京")
        day += timedelta(days=1)

    # 少量生活事件与不计入收支的垫付款，覆盖可选字段。
    events = [
        ("2026-05-16", "10:00", "支出", "医疗", "支付宝", "", 8600, "感冒购药", False, "药店", "", "", "北京"),
        ("2026-05-20", "20:00", "收入", "红包", "微信支付", "", 20000, "生日红包", False, "", "", "", ""),
        ("2026-06-01", "11:00", "支出", "差旅", "", "", 0, "", False, "", "", "", ""),
        ("2026-06-18", "12:20", "支出", "线上购物", "信用卡", "", 52900, "618 买电饭煲", False, "网购", "", "", "北京"),
        ("2026-07-12", "08:10", "支出", "交通", "支付宝", "", 12800, "去杭州的高铁票", False, "旅行", "", "", "杭州"),
        ("2026-07-12", "15:00", "支出", "居住", "信用卡", "", 68000, "杭州住宿一晚", False, "酒店", "", "", "杭州"),
        ("2026-07-13", "19:00", "支出", "晚餐", "支付宝", "", 8800, "西湖边晚餐", False, "堂食", "晚餐", "2", "杭州"),
        ("2026-08-08", "12:00", "支出", "线上购物", "信用卡", "", 66000, "帮同事代购，稍后报销", True, "网购", "", "", ""),
        ("2026-09-15", "09:00", "支出", "体检", "招商银行卡", "", 48000, "年度体检", False, "医院", "", "", "北京"),
        ("2026-10-02", "10:00", "支出", "交通", "支付宝", "", 12900, "去成都的机票", False, "旅行", "", "", "成都"),
        ("2026-10-02", "20:00", "支出", "晚餐", "微信支付", "", 12600, "成都火锅", False, "堂食", "晚餐", "2", "成都"),
        ("2026-10-03", "14:00", "支出", "娱乐", "微信支付", "", 6000, "景区门票", False, "旅行", "", "", "成都"),
        ("2026-10-20", "09:00", "收入", "基金", "支付宝", "", 32650, "基金分红", False, "", "", "", ""),
        ("2026-11-11", "00:30", "支出", "线上购物", "信用卡", "", 152000, "双十一囤货", False, "网购", "", "", "北京"),
        ("2026-11-27", "19:30", "支出", "礼物", "微信支付", "", 19800, "朋友生日礼物", False, "礼品店", "", "", "北京"),
        ("2026-12-05", "11:00", "支出", "运动", "支付宝", "", 39900, "跑步鞋", False, "商场", "", "", "北京"),
    ]
    for d, tm, kind, category, account, target, cents, note, excluded, scene, meal, party, city in events:
        if category == "差旅" and cents == 0:
            continue
        add(date.fromisoformat(d), tm, kind, category, account, target, cents, note, excluded, scene, meal, party, city)

    # 另外几笔专门覆盖「不计入收支」。
    add(date(2026, 6, 3), "09:20", "支出", "交通", "信用卡", cents=23500,
        note="公司差旅垫付", excluded=True, scene="交通", city="北京")
    add(date(2026, 9, 9), "16:00", "支出", "购物", "支付宝", cents=28500,
        note="团队活动代购", excluded=True, scene="商场", city="北京")

    # 加一两笔带引号/逗号的备注，验证 CSV 转义。
    add(date(2026, 5, 21), "19:30", "支出", "晚餐", "微信支付", cents=6600,
        note='朋友说"下次再来"', scene="堂食", meal="晚餐", party="2", city="北京")
    add(date(2026, 8, 18), "12:15", "支出", "午餐", "支付宝", cents=2650,
        note="牛肉面,加蛋", scene="堂食", meal="午餐", party="1", city="北京")

    rows.sort(key=lambda r: (r["日期"], r["类型"], r["分类"], r["备注"], r["金额(元)"]))

    out_dir = Path(args.out)
    out_dir.mkdir(parents=True, exist_ok=True)
    csv_path = out_dir / f"账单数据_{start.strftime('%Y%m%d')}_{end.strftime('%Y%m%d')}.csv"
    summary_path = out_dir / f"账单数据_{start.strftime('%Y%m%d')}_{end.strftime('%Y%m%d')}_summary.json"

    with csv_path.open("w", encoding="utf-8-sig", newline="") as fh:
        writer = csv.DictWriter(fh, fieldnames=COLUMNS, quoting=csv.QUOTE_MINIMAL)
        writer.writeheader()
        writer.writerows(rows)

    def cents(row: dict[str, str]) -> int:
        return round(float(row["金额(元)"]) * 100)

    kinds = Counter(r["类型"] for r in rows)
    expenses = sum(cents(r) for r in rows if r["类型"] == "支出" and r["不计入收支"] == "否")
    incomes = sum(cents(r) for r in rows if r["类型"] == "收入" and r["不计入收支"] == "否")
    summary = {
        "target_device_account": "testtest",
        "date_start": start.isoformat(),
        "date_end": end.isoformat(),
        "rows": len(rows),
        "expense_rows": kinds["支出"],
        "income_rows": kinds["收入"],
        "transfer_rows": kinds["转账"],
        "excluded_rows": sum(r["不计入收支"] == "是" for r in rows),
        "income_yuan": f"{incomes / 100:.2f}",
        "expense_yuan": f"{expenses / 100:.2f}",
        "net_yuan": f"{(incomes - expenses) / 100:.2f}",
        "accounts": sorted({r["账户"] for r in rows} | {r["目标账户"] for r in rows if r["目标账户"]}),
        "categories": sorted({r["分类"] for r in rows if r["分类"]}),
        "sha256": hashlib.sha256(csv_path.read_bytes()).hexdigest(),
        "csv_path": str(csv_path),
    }
    summary_path.write_text(json.dumps(summary, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(summary, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
