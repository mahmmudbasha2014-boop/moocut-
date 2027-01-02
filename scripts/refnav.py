#!/usr/bin/env python3
"""اقرا uiautomator dump وطلّع مركز عنصر بالنص أو الوصف، أو اعرض كل العناصر.
الاستخدام: refnav.py ui.xml --list   |   refnav.py ui.xml "Start fresh"
بيطبع 'x y' للعنصر اللي فيه النص، أو 'MISSING' لو ملقاهوش."""
import re, sys

def nodes(path):
    x = open(path, encoding='utf-8').read()
    out = []
    for tag in re.findall(r'<node[^>]*>', x):
        t = re.search(r'text="([^"]*)"', tag)
        d = re.search(r'content-desc="([^"]*)"', tag)
        b = re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', tag)
        if not b:
            continue
        x1, y1, x2, y2 = map(int, b.groups())
        out.append(((t.group(1) if t else '') or '', (d.group(1) if d else '') or '',
                    (x1 + x2) // 2, (y1 + y2) // 2))
    return out

def main():
    path, want = sys.argv[1], sys.argv[2]
    ns = nodes(path)
    if want == '--list':
        for t, d, x, y in ns:
            if t or d:
                print(f'{t!r} | {d!r} | {x},{y}')
        return
    w = want.lower()
    for t, d, x, y in ns:                      # المطابقة التامة الأول: «Start fresh» مش «Start fresh, or bring...»
        if t.lower() == w or d.lower() == w:
            print(f'{x} {y}')
            return
    for t, d, x, y in ns:
        if w in t.lower() or w in d.lower():
            print(f'{x} {y}')
            return
    print('MISSING')

main()
