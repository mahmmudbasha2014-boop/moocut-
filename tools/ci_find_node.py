#!/usr/bin/env python3
"""Find a UI node in a uiautomator dump and print the center of its bounds.

Usage: ci_find_node.py ui.xml TEXT [index] [ymin_frac] [ymax_frac]
Prints "x y text" (one line) or NONE.
"""
import sys
import xml.etree.ElementTree as ET

path = sys.argv[1]
want = sys.argv[2]
idx = int(sys.argv[3]) if len(sys.argv) > 3 else 0
ymin = float(sys.argv[4]) if len(sys.argv) > 4 else 0.0
ymax = float(sys.argv[5]) if len(sys.argv) > 5 else 1.0

root = ET.parse(path).getroot()
screen = root.find('node')
height = 1
if screen is not None and screen.get('bounds'):
    try:
        height = int(screen.get('bounds').split('][')[-1].strip(']').split(',')[1])
    except Exception:
        height = 1

hits = []
for n in root.iter('node'):
    txt = (n.get('text') or '').strip()
    desc = (n.get('content-desc') or '').strip()
    if want not in txt and want not in desc:
        continue
    b = n.get('bounds') or ''
    if '][' not in b:
        continue
    try:
        a, c = b.split('][')
        x1, y1 = [int(v) for v in a.strip('[').split(',')]
        x2, y2 = [int(v) for v in c.strip(']').split(',')]
    except Exception:
        continue
    cy = (y1 + y2) // 2
    frac = cy / height if height else 0
    if not (ymin <= frac <= ymax):
        continue
    hits.append(((x1 + x2) // 2, cy, txt or desc, n.get('clickable')))

if idx < len(hits):
    x, y, t, _ = hits[idx]
    print(x, y, t)
else:
    print('NONE')
